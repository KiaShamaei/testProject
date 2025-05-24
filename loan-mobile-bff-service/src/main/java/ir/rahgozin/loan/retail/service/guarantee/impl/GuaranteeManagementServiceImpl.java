package ir.rahgozin.loan.retail.service.guarantee.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.common.utils.AssertUtils;
import ir.rahgozin.loan.retail.adapter.condition.ConditionTemplateAdapter;
import ir.rahgozin.loan.retail.adapter.condition.model.LoanConditionSectionAdapterDTO;
import ir.rahgozin.loan.retail.client.loanorigination.LoanOriginationFeignHandler;
import ir.rahgozin.loan.retail.infrastructure.exception.MobileExceptionErrorCodeEnum;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ByteStringUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.retail.model.dto.LoanGuaranteeDTO;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionSection;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplateSection;
import ir.rahgozin.loan.retail.service.condition.ConditionSectionBundle;
import ir.rahgozin.loan.retail.service.condition.ConditionTemplateSectionService;
import ir.rahgozin.loan.retail.service.condition.factory.ConditionSectionTypeFactory;
import ir.rahgozin.loan.retail.service.condition.strategy.AdaptedResult;
import ir.rahgozin.loan.retail.service.condition.strategy.ConditionSectionStrategy;
import ir.rahgozin.loan.retail.service.guarantee.GuaranteeManagementService;
import ir.rahgozin.loan.retail.service.guarantee.GuaranteeTemplateService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import solutions.saman.bluebank.LoanConditionSection;
import solutions.saman.bluebank.LoanConditionTemplateFooter;
import solutions.saman.bluebank.LoanConditionTemplateHeader;
import solutions.saman.bluebank.services.LoanGetGuaranteeTemplateRequest;
import solutions.saman.bluebank.services.LoanGetGuaranteeTemplateResponse;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

@Log4j2
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GuaranteeManagementServiceImpl implements GuaranteeManagementService {
    final ConditionSectionStrategy conditionSectionStrategy;
    final ConditionSectionTypeFactory conditionSectionTypeFactory;
    final ProtoMapperUtil protoMapperUtil;
    final LoanOriginationFeignHandler loanOriginationFeignHandler;
    final GuaranteeTemplateService guaranteeTemplateService;
    final ConditionTemplateSectionService conditionTemplateSectionService;
    final ConditionTemplateAdapter conditionTemplateAdapter;

    @Override
    public LoanGetGuaranteeTemplateResponse getGuaranteeTemplate(String requestId, LoanGetGuaranteeTemplateRequest request) {
        String cif = SecurityUtils.getCif();
        String guaranteeId = request.getLoanGuaranteeTemplateQuery().getGuaranteeId();
        Long sectionChildId = request.getLoanGuaranteeTemplateQuery().getGuaranteeSectionId().isBlank() ? null :
            Long.valueOf(request.getLoanGuaranteeTemplateQuery().getGuaranteeSectionId());

        log.info("Get guarantee template by guarantee id: {}", guaranteeId);
        LoanGuaranteeDTO loanGuaranteeDTO = Optional.ofNullable(loanOriginationFeignHandler.getLoanGuaranteeByGuaranteeId(guaranteeId))
            .orElseThrow(() -> new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_ENTITY_NOT_FOUND));

        List<ConditionTemplate> guaranteeTemplates = guaranteeTemplateService.getTemplateByJourneyId(null);
        log.info("getting template state of guarantee id: {} and guarantors: {}", loanGuaranteeDTO.getGuaranteeId(), loanGuaranteeDTO.getGuarantorDetail());

        AssertUtils.notNull(loanGuaranteeDTO.getLoanApplicationInfo(), "The.Application.Info.must.be.received");
        ConditionTemplate.State templateState = guaranteeTemplateService.getGuaranteeTemplateState(loanGuaranteeDTO.getGuarantorDetail().getGuarantors(),
            cif, loanGuaranteeDTO);
        log.info("template state recognized as state: {}", templateState);

        ConditionTemplate guaranteeTemplate = getGuaranteeTemplate(guaranteeTemplates, templateState, sectionChildId, loanGuaranteeDTO);
        log.info("Guarantee template is opted, template id {}, code {}", guaranteeTemplate.getId(), guaranteeTemplate.getCode());

        List<ConditionSection> guaranteeSections = getGuaranteeSectionsOfTemplate(guaranteeTemplate);
        log.info("Sections of template id: {}, section ids {}", guaranteeTemplate.getId(), guaranteeSections.stream().map(ConditionSection::getId).toList());

        if (Objects.nonNull(sectionChildId) && guaranteeSections.stream().noneMatch(conditionSection -> conditionSection.getId().equals(sectionChildId))) {
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_SECTION_FOR_TEMPLATE_NOT_FOUND);
        }

        if (Objects.nonNull(sectionChildId)) {
            guaranteeSections = guaranteeSections.stream().filter(conditionSection -> conditionSection.getId().equals(sectionChildId)).toList();
            log.info("filter guarantee child section ids {}", guaranteeSections.stream().map(ConditionSection::getId).toList());
        }

        log.info("Start deserializing and adapting guarantee sections");
        List<AdaptedResult<Object>> adaptedResults = guaranteeSections.stream()
            .map(guaranteeSection -> {
                Map<ConditionSectionBundle, Object> bundle = generateConditionSectionBundle(loanGuaranteeDTO, guaranteeTemplate, guaranteeSection);
                Object dto = conditionSectionTypeFactory.createDTO(guaranteeSection, bundle);
                LoanConditionSectionAdapterDTO loanGuaranteeSectionAdapterDTO = buildAdapterDto(guaranteeSection, dto, bundle);
                return new AdaptedResult<>(conditionSectionStrategy.adapt(loanGuaranteeSectionAdapterDTO));
            })
            .filter(adaptedResult -> adaptedResult.getResult() != null)
            .toList();
        log.info("Deserializing and adapting guarantee sections finished");

        List<LoanConditionSection> loanConditionSections = new ArrayList<>();
        AtomicReference<LoanConditionTemplateFooter> conditionTemplateFooter = new AtomicReference<>(LoanConditionTemplateFooter.newBuilder().build());
        setSectionAndFooter(adaptedResults, loanConditionSections, conditionTemplateFooter);

        LoanConditionTemplateHeader loanConditionTemplateHeader = conditionTemplateAdapter.adaptConditionTemplateHeader(guaranteeTemplate.getTitle(), guaranteeTemplate.getDescription());
        log.info("The header of guarantee template has been set...");

        return conditionTemplateAdapter.adaptGetGuaranteeTemplateResponse(loanConditionSections, conditionTemplateFooter.get(),
            loanConditionTemplateHeader, protoMapperUtil.buildResponseContext(ByteStringUtil.map((requestId))));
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

    private Map<ConditionSectionBundle, Object> generateConditionSectionBundle(LoanGuaranteeDTO loanGuaranteeDTO, ConditionTemplate guaranteeTemplate, ConditionSection guaranteeSection) {
        Map<ConditionSectionBundle, Object> bundle = new EnumMap<>(ConditionSectionBundle.class);
        bundle.put(ConditionSectionBundle.TEMPLATE_STATE, guaranteeTemplate.getState());
        bundle.put(ConditionSectionBundle.CONDITION_SECTION, guaranteeSection);
        bundle.put(ConditionSectionBundle.LOAN_GUARANTEE, loanGuaranteeDTO);
        return bundle;
    }


    private ConditionTemplate getGuaranteeTemplate(List<ConditionTemplate> templates, ConditionTemplate.State templateState, Long sectionChildId,
                                                   LoanGuaranteeDTO loanGuaranteeDTO) {
        List<ConditionTemplate> filteredTemplate = templates.stream()
            .filter(template -> template.getState().equals(templateState))
            .filter(conditionTemplate -> sectionChildId == null ? conditionTemplate.getType().equals(ConditionTemplate.Type.MAIN) :
                conditionTemplate.getType().equals(ConditionTemplate.Type.BOTTOM_SHEET))
            .toList();

        if (filteredTemplate.size() != 1) {
            log.info("Either no template was found or more than one of the found for the guarantee id {}", loanGuaranteeDTO.getGuaranteeId());
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_NOT_FOUND_ONE_SPECIFIC_TEMPLATE_FOR_PRODUCT);
        }

        ConditionTemplate template = filteredTemplate.stream().findFirst().get();
        if (!template.getSupportedStatesInGuaranteePage().contains(template.getState())) {
            log.info("Template with state {} and id {} for guarantee id {} does not support guarantee", template.getState(), template.getCode(), loanGuaranteeDTO.getGuaranteeId());
            throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_CONDITION_TEMPLATE_STATE_IS_NOT_SUPPORTED);
        }
        log.info("Template of guarantee id {} is {}", loanGuaranteeDTO.getGuaranteeId(), template.getCode());
        return template;
    }

    private List<ConditionSection> getGuaranteeSectionsOfTemplate(ConditionTemplate template) {
        List<ConditionTemplateSection> conditionTemplateSections = conditionTemplateSectionService.getTemplateSections(template);
        conditionTemplateSections.sort(Comparator.comparing(ConditionTemplateSection::getPriority));
        return conditionTemplateSections.stream().filter(section -> section.getVisible() == Boolean.TRUE)
            .map(ConditionTemplateSection::getConditionSection).toList();
    }

    private void setSectionAndFooter(List<AdaptedResult<Object>> adaptedResults, List<LoanConditionSection> loanConditionSections, AtomicReference<LoanConditionTemplateFooter> loanConditionTemplateFooter) {
        adaptedResults.forEach(adaptedResult -> {
            if (adaptedResult.getResult() instanceof LoanConditionSection loanConditionSection) {
                loanConditionSections.add(loanConditionSection);
                log.info("The guarantee section of the template has been set...");
            } else if (adaptedResult.getResult() instanceof LoanConditionTemplateFooter conditionTemplateFooter) {
                loanConditionTemplateFooter.set(conditionTemplateFooter);
                log.info("The guarantee footer of the template has been set...");
            }
        });
    }
}
