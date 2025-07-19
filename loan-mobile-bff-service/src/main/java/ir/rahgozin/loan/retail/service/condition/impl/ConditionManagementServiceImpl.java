package ir.rahgozin.loan.retail.service.condition.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.common.exception.LogUtils;
import ir.rahgozin.loan.retail.adapter.condition.ConditionTemplateAdapter;
import ir.rahgozin.loan.retail.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.retail.client.creditengine.CreditEngineFeignHandler;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.retail.client.loanonboarding.ProductOnboardingFeignHandler;
import ir.rahgozin.loan.retail.client.loanorigination.LoanOriginationFeignHandler;
import ir.rahgozin.loan.retail.client.party.PartyFeignHandler;
import ir.rahgozin.loan.retail.client.party.model.CustomerInfoDTO;
import ir.rahgozin.loan.retail.infrastructure.exception.MobileExceptionErrorCodeEnum;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ByteStringUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionSection;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplateSection;
import ir.rahgozin.loan.retail.repository.product.entity.Product;
import ir.rahgozin.loan.retail.service.condition.ConditionManagementService;
import ir.rahgozin.loan.retail.service.condition.ConditionSectionBundle;
import ir.rahgozin.loan.retail.service.condition.ConditionTemplateSectionService;
import ir.rahgozin.loan.retail.service.condition.ConditionTemplateService;
import ir.rahgozin.loan.retail.service.condition.dto.CustomerProductDetailDTO;
import ir.rahgozin.loan.retail.service.condition.dto.GetConditionTemplateCommand;
import ir.rahgozin.loan.retail.service.condition.factory.ConditionSectionTypeFactory;
import ir.rahgozin.loan.retail.service.condition.strategy.AdaptedResult;
import ir.rahgozin.loan.retail.service.condition.strategy.ConditionSectionStrategy;
import ir.rahgozin.loan.retail.service.product.ProductService;
import ir.rahgozin.loan.retail.service.product.ProductStatusService;
import ir.rahgozin.loan.retail.service.productgraylist.ProductGrayListManagementService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import solutions.saman.bluebank.LoanConditionSection;
import solutions.saman.bluebank.LoanConditionTemplateFooter;
import solutions.saman.bluebank.LoanConditionTemplateHeader;
import solutions.saman.bluebank.services.LoanGetConditionTemplateResponse;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;


@Log4j2
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Service
public class ConditionManagementServiceImpl implements ConditionManagementService {

    final ProductService productService;
    final ConditionTemplateSectionService conditionTemplateSectionService;
    final ConditionTemplateAdapter conditionTemplateAdapter;
    final LoanOriginationFeignHandler loanOriginationFeignHandler;
    final ProductGrayListManagementService productGrayListManagementService;
    final ProductOnboardingFeignHandler productOnboardingFeignHandler;
    final ProductStatusService productStatusService;
    final ConditionSectionStrategy conditionSectionStrategy;
    final ConditionSectionTypeFactory conditionSectionTypeFactory;
    final ProtoMapperUtil protoMapperUtil;
    final CreditEngineFeignHandler creditEngineFeignHandler;
    final PartyFeignHandler partyFeignHandler;
    final ConditionTemplateService conditionTemplateService;

    @Override
    public LoanGetConditionTemplateResponse getConditionTemplate(GetConditionTemplateCommand request) {

        String cif = SecurityUtils.getCif();
        Optional<GetLoanApplicationDto> getLoanApplicationDto = getLoanApplicationDTO(request, cif);

        Product product = productService.getByCode(getLoanApplicationDto.isPresent() ? getLoanApplicationDto.get().getCreditProductCode() : request.getProductCode());
        log.info("The product that the template of it has been fetched is {}", product.getCode());

        Set<ConditionTemplate> templates = product.getConditionTemplates();
        log.info("For the Product Code {} there are these templates {}", product.getCode(), templates.stream().map(ConditionTemplate::getCode).toList());

        Optional<ProductStatusDto> productStatusDto = getLoanApplicationDto.isPresent() ?
            Optional.empty() : Optional.of(getEligableProductStatusDto(product.getCode(), cif));
        log.info("Status of Product Code {} is present: {}", product.getCode(), productStatusDto.isPresent());

        Optional<CreditEngineResponseDto> creditState;
        boolean isExternalInquiryFailed = false;

        if (getLoanApplicationDto.isEmpty() && product.isCreditEngineInquiryRequired()) {
            creditState = performCreditEngineInquiry(cif, product.getCode());
            isExternalInquiryFailed = creditState.isEmpty();
        } else {
            creditState = Optional.empty();
        }

        Map<String, CustomerInfoDTO> guarantorsInfo = getGuarantorsInfo(getLoanApplicationDto);
        CustomerProductDetailDTO customerProductDetailDTO = setCustomerProductDetailDTO(productStatusDto,
            product, cif, isExternalInquiryFailed, guarantorsInfo);

        ConditionTemplate.State templateState = conditionTemplateService.getTemplateState(getLoanApplicationDto,
            creditState, customerProductDetailDTO);
        log.info("The state of the template has been determined {}", templateState.name());

        Long sectionChildId = request.getConditionSectionChildId().isBlank() ? null : Long.valueOf(request.getConditionSectionChildId());
        log.info("The section child id is {}", sectionChildId);

        ConditionTemplate template = getConditionTemplate(product, templates, templateState, sectionChildId);
        log.info("Template is opted, template id {}, code {}", template.getId(), template.getCode());

        List<ConditionSection> conditionSections = getConditionSectionsOfTemplate(template);
        log.info("Sections of template id: {}, section ids {}", template.getId(), conditionSections.stream().map(ConditionSection::getId).toList());

        if (Objects.nonNull(sectionChildId) && conditionSections.stream().noneMatch(conditionSection -> conditionSection.getId().equals(sectionChildId))) {
            log.error("The section child id {} is not present", sectionChildId);
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_SECTION_FOR_TEMPLATE_NOT_FOUND);
        }

        if (Objects.nonNull(sectionChildId)) {
            conditionSections = conditionSections.stream().filter(conditionSection -> conditionSection.getId().equals(sectionChildId)).toList();
            log.info("filter child section ids {}", conditionSections.stream().map(ConditionSection::getId).toList());
        }

        log.info("Start deserializing and adapting sections");
        List<AdaptedResult<?>> adaptedResults = conditionSections.stream()
            .map(conditionSection -> {
                Map<ConditionSectionBundle, Object> bundle = generateConditionSectionBundle(productStatusDto, template,
                    getLoanApplicationDto, creditState, conditionSection, customerProductDetailDTO);
                Object dto = conditionSectionTypeFactory.createDTO(conditionSection, bundle);
                LoanConditionSectionAdapterDTO loanConditionSectionAdapterDTO = buildAdapterDto(conditionSection, dto, bundle);
                return new AdaptedResult<>(conditionSectionStrategy.adapt(loanConditionSectionAdapterDTO));
            })
            .filter(adaptedResult -> adaptedResult.getResult() != null)
            .collect(Collectors.toList());
        log.info("Deserializing Json value into DTO is completed");

        List<LoanConditionSection> loanConditionSections = new ArrayList<>();
        AtomicReference<LoanConditionTemplateFooter> conditionTemplateFooter = new AtomicReference<>(LoanConditionTemplateFooter.newBuilder().build());
        setSectionAndFooter(adaptedResults, loanConditionSections, conditionTemplateFooter);

        var productName = getLoanApplicationDto.isPresent() ? getLoanApplicationDto.get().getCreditProductName() : productStatusDto.get().getName();
        LoanConditionTemplateHeader loanConditionTemplateHeader = setConditionTemplateHeader(productName, template);
        log.info("The header of template has been set...");

        return conditionTemplateAdapter.adaptLoanGetConditionTemplateResponse(loanConditionSections, conditionTemplateFooter.get(),
            loanConditionTemplateHeader, protoMapperUtil.buildResponseContext(ByteStringUtil.map((request.getRequestId()))));
    }

    private CustomerProductDetailDTO setCustomerProductDetailDTO(Optional<ProductStatusDto> productStatusDto, Product product, String cif, boolean isExternalInquiryFailed, Map<String, CustomerInfoDTO> guarantorsInfo) {
        CustomerProductDetailDTO.CustomerProductDetailDTOBuilder builder = CustomerProductDetailDTO.builder();
        if (productStatusDto.isEmpty()) {
            builder.isWhiteList(true)
                   .isGrayList(false);
        } else {
            builder.isWhiteList(productStatusService.isWhiteList(productStatusDto.get()))
                   .isGrayList(productGrayListManagementService.isGrayList(product, productStatusDto.get(), cif));
        }
        return builder
            .productCode(product.getCode())
            .isCreditEngineInquiryRequired(product.isCreditEngineInquiryRequired())
            .isExternalInquiryFailed(isExternalInquiryFailed)
            .cancelLoanDisabled(!product.getCancelable())
            .borrowerInfo(CollectionUtils.isEmpty(guarantorsInfo) ? null : getBorrowerInfo(cif))
            .guarantorsInfo(guarantorsInfo)
            .build();
    }

    private Map<String, CustomerInfoDTO> getGuarantorsInfo(Optional<GetLoanApplicationDto> getLoanApplicationDto) {
        log.info("set guarantors info");
        if (getLoanApplicationDto.isEmpty()
            || Objects.isNull(getLoanApplicationDto.get().getGuarantorDetail())
            || GetLoanApplicationDto.JourneyType.THIRD_PARTY.equals(getLoanApplicationDto.get().getGuarantorDetail().getJourneyType())) {
            return Collections.emptyMap();
        }
        Map<String, CustomerInfoDTO> customerInfoMap = new HashMap<>();
        getLoanApplicationDto.flatMap(loanApplicationDto -> Optional.ofNullable(loanApplicationDto.getGuarantorDetail().getGuarantors()))
            .ifPresent(guarantors -> guarantors.forEach(guarantor ->
                customerInfoMap.put(guarantor.getCif(), partyFeignHandler.getCustomerInfo(guarantor.getCif()))));
        if (!customerInfoMap.isEmpty()) {
            log.info("{} guarantors info fetched for application: {}", customerInfoMap.size(), getLoanApplicationDto.get().getLoanApplicationReference());
        }
        return customerInfoMap;
    }

    private CustomerInfoDTO getBorrowerInfo(String borrowerCif) {

        return Optional.ofNullable(partyFeignHandler.getCustomerInfo(borrowerCif))
            .orElseThrow(() -> new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_ENTITY_NOT_FOUND));
    }

    private void setSectionAndFooter(List<AdaptedResult<?>> adaptedResults, List<LoanConditionSection> loanConditionSections, AtomicReference<LoanConditionTemplateFooter> loanConditionTemplateFooter) {
        adaptedResults.forEach(adaptedResult -> {
            if (adaptedResult.getResult() instanceof LoanConditionSection) {
                loanConditionSections.add((LoanConditionSection) adaptedResult.getResult());
                log.info("The section of the template has been set...");
            } else if (adaptedResult.getResult() instanceof LoanConditionTemplateFooter) {
                loanConditionTemplateFooter.set((LoanConditionTemplateFooter) adaptedResult.getResult());
                log.info("The footer of the template has been set...");
            }
        });
    }

    private LoanConditionSectionAdapterDTO buildAdapterDto(ConditionSection conditionSection, Object dto, Map<ConditionSectionBundle, Object> bundle) {
        return LoanConditionSectionAdapterDTO.builder()
            .sectionChileId(Optional.ofNullable(conditionSection.getConditionSectionChild())
                .map(child -> String.valueOf(child.getId()))
                .orElse(""))
            .sectionId(String.valueOf(conditionSection.getId()))
            .object(dto)
            .bundle(bundle)
            .build();
    }

    private Map<ConditionSectionBundle, Object> generateConditionSectionBundle(Optional<ProductStatusDto> productStatusDto,
                                                                               ConditionTemplate template, Optional<GetLoanApplicationDto> loanApplicationDto,
                                                                               Optional<CreditEngineResponseDto> creditState, ConditionSection conditionSection, CustomerProductDetailDTO customerProductDetailDTO) {
        Map<ConditionSectionBundle, Object> bundle = new EnumMap<>(ConditionSectionBundle.class);
        bundle.put(ConditionSectionBundle.TEMPLATE_STATE, template.getState());
        bundle.put(ConditionSectionBundle.CONDITION_SECTION, conditionSection);
        bundle.put(ConditionSectionBundle.CUSTOMER_PRODUCT_DETAILS, customerProductDetailDTO);
        creditState.ifPresent(creditEngineResponseDto -> bundle.put(ConditionSectionBundle.CREDIT_STATE, creditEngineResponseDto));
        productStatusDto.ifPresent(productStatusDto1 -> bundle.put(ConditionSectionBundle.PRODUCT, productStatusDto1));
        loanApplicationDto.ifPresent(dto -> bundle.put(ConditionSectionBundle.LOAN_APPLICATION, dto));
        return bundle;
    }

    private ProductStatusDto getEligableProductStatusDto(String productCode, String cif) {
        return productOnboardingFeignHandler.getEligibleProductStatus(cif, List.of(productCode)).stream()
            .findFirst()
            .orElseThrow(() -> new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_ENTITY_NOT_FOUND));
    }

    private List<ConditionSection> getConditionSectionsOfTemplate(ConditionTemplate template) {
        List<ConditionTemplateSection> conditionTemplateSections = conditionTemplateSectionService.getTemplateSections(template);
        conditionTemplateSections.sort(Comparator.comparing(ConditionTemplateSection::getPriority));
        List<ConditionSection> conditionSections = conditionTemplateSections.stream().filter(section -> section.getVisible() == Boolean.TRUE)
            .map(conditionTemplateSection -> {
                ConditionSection conditionSection = conditionTemplateSection.getConditionSection();
                conditionSection.setVisibleInFrontEnd(conditionTemplateSection.getVisibleInFrontEnd());
                return conditionSection;
            }).toList();
        log.info("Template of Product Code is fetched and sorted by priority of sections...");
        return conditionSections;
    }

    private ConditionTemplate getConditionTemplate(Product product, Set<ConditionTemplate> templates, ConditionTemplate.State templateState, Long sectionChildId) {
        List<ConditionTemplate> filteredTemplate = templates.stream()
            .filter(template -> template.getState().equals(templateState))
            .filter(conditionTemplate -> sectionChildId == null ? conditionTemplate.getType().equals(ConditionTemplate.Type.MAIN) :
                conditionTemplate.getType().equals(ConditionTemplate.Type.BOTTOM_SHEET))
            .toList();

        if (filteredTemplate.size() != 1) {
            log.info("Either no template was found or more than one of the found for the Product {}", product.getCode());
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_NOT_FOUND_ONE_SPECIFIC_TEMPLATE_FOR_PRODUCT);
        }

        ConditionTemplate template = filteredTemplate.stream().findFirst().get();
        if (!template.getSupportedStatesInConditionPage().contains(template.getState())) {
            log.info("Template with state {} and id {} for product Code {} does not have a conditional state", template.getState(), template.getCode(), product.getCode());
            throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_CONDITION_TEMPLATE_STATE_IS_NOT_SUPPORTED);
        }
        log.info("Template of Product Code {} is {}", product.getCode(), template.getCode());
        return template;
    }

    private Optional<GetLoanApplicationDto> getLoanApplicationDTO(GetConditionTemplateCommand request, String cif) {
        if (request.getLoanApplicationReference().isBlank()) {
            return Optional.empty();
        }
        Optional<GetLoanApplicationDto> loanApplication = Optional.ofNullable(Optional.of(request.getLoanApplicationReference())
            .map(loanOriginationFeignHandler::getLoanApplicationByReference)
            .filter(getLoanApplicationDto -> Boolean.TRUE == ConditionTemplate.isValidStateByName(getLoanApplicationDto.getLoanApplicationStatus().name()))
            .orElseThrow(() -> new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_APPLICATION_NOT_FOUND)
            ));
        loanApplication.ifPresent(getLoanApplicationDto -> {
            if (!getLoanApplicationDto.getCif().equals(cif)) {
                throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_NOT_AUTHORIZED);
            }
        });
        return loanApplication;
    }

    private LoanConditionTemplateHeader setConditionTemplateHeader(String productName, ConditionTemplate template) {
        return switch (template.getType()) {
            case MAIN -> conditionTemplateAdapter.adaptConditionTemplateHeader(productName);
            case BOTTOM_SHEET -> conditionTemplateAdapter.adaptConditionTemplateHeader(template.getTitle(), template.getDescription());
        };
    }

    private Optional<CreditEngineResponseDto> performCreditEngineInquiry(String cif, String productCode) {
        try {
            log.info("Attempting credit engine inquiry for product code: {} and cif: {}", productCode, cif);
            return Optional.ofNullable(creditEngineFeignHandler.getConditionCreditState(cif, productCode));
        } catch (Exception e) {
            log.error("Credit engine inquiry failed: {}", LogUtils.getErrorPattern(e));
            return Optional.empty();
        }
    }
}