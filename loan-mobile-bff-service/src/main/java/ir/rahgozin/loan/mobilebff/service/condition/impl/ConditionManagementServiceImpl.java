package ir.rahgozin.loan.mobilebff.service.condition.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.loaninterface.loanorigination.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.loaninterface.loanorigination.port.LoanOriginationService;
import ir.rahgozin.loan.loaninterface.onboarding.dto.ProductStatusDto;
import ir.rahgozin.loan.loaninterface.onboarding.port.ProductOnboardingPort;
import ir.rahgozin.loan.mobilebff.adapter.condition.ConditionTemplateAdapter;
import ir.rahgozin.loan.mobilebff.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.mobilebff.entity.Product;
import ir.rahgozin.loan.mobilebff.entity.condition.ConditionSection;
import ir.rahgozin.loan.mobilebff.entity.condition.ConditionTemplate;
import ir.rahgozin.loan.mobilebff.entity.condition.ConditionTemplateSection;
import ir.rahgozin.loan.mobilebff.service.condition.ConditionManagementService;
import ir.rahgozin.loan.mobilebff.service.condition.ConditionSectionBundle;
import ir.rahgozin.loan.mobilebff.service.condition.ConditionTemplateSectionService;
import ir.rahgozin.loan.mobilebff.service.condition.factory.ConditionSectionTypeFactory;
import ir.rahgozin.loan.mobilebff.service.condition.mapper.ConditionTemplateMapper;
import ir.rahgozin.loan.mobilebff.service.condition.strategy.AdaptedResult;
import ir.rahgozin.loan.mobilebff.service.condition.strategy.ConditionSectionStrategy;
import ir.rahgozin.loan.mobilebff.service.product.ProductService;
import ir.rahgozin.loan.mobilebff.service.product.ProductStatusService;
import ir.rahgozin.loan.mobilebff.service.productgraylist.ProductGrayListManagementService;
import ir.rahgozin.loan.mobilebff.utils.mapping.ByteStringUtil;
import ir.rahgozin.loan.mobilebff.utils.mapping.ProtoMapperUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import solutions.saman.bluebank.LoanConditionSection;
import solutions.saman.bluebank.LoanConditionTemplateFooter;
import solutions.saman.bluebank.LoanConditionTemplateHeader;
import solutions.saman.bluebank.services.LoanGetConditionTemplateRequest;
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
    final LoanOriginationService loanOriginationService;
    final ConditionTemplateMapper conditionTemplateMapper;
    final ProductGrayListManagementService productGrayListManagementService;
    final ProductOnboardingPort productOnboardingPort;
    final ProductStatusService productStatusService;
    final ConditionSectionStrategy conditionSectionStrategy;
    final ConditionSectionTypeFactory conditionSectionTypeFactory;
    final ProtoMapperUtil protoMapperUtil;

    @Override
    public LoanGetConditionTemplateResponse getConditionTemplate(String requestId, LoanGetConditionTemplateRequest request) {

        String cif = SecurityUtils.getCif();
        Optional<GetLoanApplicationDto> getLoanApplicationDto = getLoanApplicationDTO(request, cif);

        Product product = productService.getByCode(getLoanApplicationDto.isPresent() ? getLoanApplicationDto.get().getCreditProductCode() : request.getLoanConditionTemplateQuery().getProductId());
        log.info("The product that the template of it has been fetched is {}", product.getCode());

        Set<ConditionTemplate> templates = product.getConditionTemplates();
        log.debug("For the Product Code {} there are these templates {}", product.getCode(), templates.stream().map(ConditionTemplate::getCode).toList());

        ProductStatusDto productStatusDto = getProductStatusDto(request, cif);
        log.info("Status of Product Code {} is {}", productStatusDto.getCode(), productStatusDto.getProductStatus().name());

        ConditionTemplate.State templateState = getTemplateState(getLoanApplicationDto, product, productStatusDto);
        log.info("The state of the template has been determined {}", templateState.name());

        Long sectionChildId = request.getLoanConditionTemplateQuery().getConditionSectionId().isBlank() ? null : Long.valueOf(request.getLoanConditionTemplateQuery().getConditionSectionId());

        ConditionTemplate template = getConditionTemplate(product, templates, templateState, sectionChildId);
        log.info("Template is opted, template id {}, code {}", template.getId(), template.getCode());

        List<ConditionSection> conditionSections = getConditionSectionsOfTemplate(template);
        log.info("Sections of templates, section ids {}", conditionSections.stream().map(ConditionSection::getId).toList());

        if (Objects.nonNull(sectionChildId) && conditionSections.stream().noneMatch(conditionSection -> conditionSection.getId().equals(sectionChildId))) {
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_SECTION_FOR_TEMPLATE_NOT_FOUND);
        }
        List<AdaptedResult<?>> adaptedResults = conditionSections.stream()
            .map(conditionSection -> {
                Map<ConditionSectionBundle, Object> bundle = generateConditionSectionBundle(productStatusDto, template, getLoanApplicationDto, conditionSection);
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

        LoanConditionTemplateHeader loanConditionTemplateHeader = setConditionTemplateHeader(productStatusDto, template);
        log.info("The header of template has been set...");

        return conditionTemplateAdapter.adaptLoanGetConditionTemplateResponse(loanConditionSections, conditionTemplateFooter.get(),
            loanConditionTemplateHeader, protoMapperUtil.buildResponseContext(ByteStringUtil.map((requestId))));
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

    private Map<ConditionSectionBundle, Object> generateConditionSectionBundle(ProductStatusDto productStatusDto,
                                                                               ConditionTemplate template, Optional<GetLoanApplicationDto> loanApplicationDto,
                                                                               ConditionSection conditionSection) {
        Map<ConditionSectionBundle, Object> note = new EnumMap<>(ConditionSectionBundle.class);
        note.put(ConditionSectionBundle.TEMPLATE_STATE, template.getState());
        note.put(ConditionSectionBundle.PRODUCT, productStatusDto);
        note.put(ConditionSectionBundle.CONDITION_SECTION, conditionSection);
        loanApplicationDto.ifPresent(dto -> note.put(ConditionSectionBundle.LOAN_APPLICATION, dto));
        return note;
    }

    private ProductStatusDto getProductStatusDto(LoanGetConditionTemplateRequest request, String cif) {
        return productOnboardingPort.getProductStatus(cif, List.of(request.getLoanConditionTemplateQuery().getProductId()))
            .stream()
            .findFirst()
            .orElseThrow(() -> new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_ENTITY_NOT_FOUND));
    }

    private List<ConditionSection> getConditionSectionsOfTemplate(ConditionTemplate template) {
        List<ConditionTemplateSection> conditionTemplateSections = conditionTemplateSectionService.getTemplateSections(template);
        conditionTemplateSections.sort(Comparator.comparing(ConditionTemplateSection::getPriority));
        List<ConditionSection> conditionSections = conditionTemplateSections.stream().filter(section -> section.getVisible() == Boolean.TRUE)
            .map(ConditionTemplateSection::getConditionSection).toList();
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
        log.info("Template of Product Code {} is {}", product.getCode(), template.getCode());
        return template;
    }

    private ConditionTemplate.State getTemplateState(Optional<GetLoanApplicationDto> getLoanApplicationDto, Product product, ProductStatusDto productStatusDto) {
        return getLoanApplicationDto.map(dto -> conditionTemplateMapper.toTemplateState(dto.getLoanApplicationStatus()))
            .orElseGet(() -> {
                if (productStatusService.isWhiteList(productStatusDto)) {
                    return ConditionTemplate.State.WHITE_LIST;
                }
                return Optional.of(productGrayListManagementService.isGrayList(product, productStatusDto, SecurityUtils.getCif()))
                    .filter(Boolean.TRUE::equals)
                    .map(ignored -> ConditionTemplate.State.GRAY_LIST)
                    .orElseThrow(() -> new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_PRODUCT_EMPTY_STATE));
            });
    }

    private Optional<GetLoanApplicationDto> getLoanApplicationDTO(LoanGetConditionTemplateRequest request, String cif) {
        if (request.getLoanConditionTemplateQuery().getLoanApplicationId().isBlank()) {
            return Optional.empty();
        }
        Optional<GetLoanApplicationDto> loanApplication = Optional.ofNullable(Optional.of(request.getLoanConditionTemplateQuery().getLoanApplicationId())
            .map(loanOriginationService::getLoanApplicationByReference)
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

    private LoanConditionTemplateHeader setConditionTemplateHeader(ProductStatusDto productStatusDto, ConditionTemplate template) {
        return switch (template.getType()) {
            case MAIN -> conditionTemplateAdapter.adaptConditionTemplateHeader(productStatusDto.getName());
            case BOTTOM_SHEET -> conditionTemplateAdapter.adaptConditionTemplateHeader(template.getTitle(), template.getDescription());
        };
    }
}