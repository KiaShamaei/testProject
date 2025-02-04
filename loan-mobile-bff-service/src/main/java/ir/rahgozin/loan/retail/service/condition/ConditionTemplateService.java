package ir.rahgozin.loan.retail.service.condition;

import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import ir.rahgozin.loan.retail.model.dto.LoanGuaranteeDTO;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.retail.service.condition.dto.CustomerProductDetailDTO;

import java.util.List;
import java.util.Optional;

public interface ConditionTemplateService {

    ConditionTemplate.State getTemplateState(Optional<GetLoanApplicationDto> getLoanApplicationDto, ProductStatusDto productStatusDto,
                                             Optional<CreditEngineResponseDto> optionalCreditState, CustomerProductDetailDTO customerProductDetailDTO);

    List<ConditionTemplate> getTemplateByJourneyId(Long journeyId);

    ConditionTemplate.State getGuaranteeTemplateState(List<GuarantorDTO> guarantors, String cif, LoanGuaranteeDTO guaranteeInfo);
}
