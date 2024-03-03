package ir.rahgozin.loan.mobilebff.service.condition.impl;

import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.mobilebff.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.mobilebff.repository.condition.entity.ConditionTemplateSection;
import ir.rahgozin.loan.mobilebff.repository.condition.ConditionTemplateSectionRepository;
import ir.rahgozin.loan.mobilebff.service.condition.ConditionTemplateSectionService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Log4j2
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Service
public class ConditionTemplateSectionServiceImpl implements ConditionTemplateSectionService {
    final ConditionTemplateSectionRepository repository;

    @Override
    public List<ConditionTemplateSection> getTemplateSections(ConditionTemplate template) {
        List<ConditionTemplateSection> templateSectionList = repository.findByConditionTemplate(template);
        return Optional.of(templateSectionList)
            .filter(list -> !list.isEmpty())
            .orElseThrow(() -> new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_SECTION_FOR_TEMPLATE_NOT_FOUND));
    }
}