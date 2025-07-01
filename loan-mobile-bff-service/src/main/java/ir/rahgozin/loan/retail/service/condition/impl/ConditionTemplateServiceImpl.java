package ir.rahgozin.loan.retail.service.condition.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.retail.model.dto.*;
import ir.rahgozin.loan.retail.model.enumuration.CreditEngineReason;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.retail.service.condition.ConditionTemplateService;
import ir.rahgozin.loan.retail.service.condition.dto.CustomerProductDetailDTO;
import ir.rahgozin.loan.retail.service.condition.mapper.ConditionTemplateMapper;
import ir.rahgozin.loan.retail.service.guarantee.rejection.GuarantorRejectionUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.*;

import static ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate.State.*;

@Service
@Log4j2
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ConditionTemplateServiceImpl implements ConditionTemplateService {
    ConditionTemplateMapper conditionTemplateMapper;

    @Override
    public ConditionTemplate.State getTemplateState(Optional<GetLoanApplicationDto> getLoanApplicationDto,
                                                    Optional<CreditEngineResponseDto> optionalCreditState, CustomerProductDetailDTO customerProductDetailDTO) {
        String cif = SecurityUtils.getCif();
        return getLoanApplicationDto.map(this::getTemplateStateBasedOnLoanApplication)
            .orElseGet(() -> {
                if (!customerProductDetailDTO.isCreditEngineInquiryRequired()) {
                    log.info("getting template state without inquiry from credit engine for product {} and cif {}", customerProductDetailDTO.getProductCode(), cif);
                    return getTemplateStateWithoutCreditState(customerProductDetailDTO);
                }
                if (customerProductDetailDTO.isExternalInquiryFailed()) {
                    log.info("External inquiry failed template state detected for product code: {} and cif: {}", customerProductDetailDTO.getProductCode(), cif);
                    return EXTERNAL_INQUIRY_FAILED;
                }

                CreditEngineResponseDto creditState = optionalCreditState.get();
                CreditEngineReason creditEngineReason = CreditEngineReason.of(creditState.getState().getReason());

                if (customerProductDetailDTO.isWhiteList()) {
                    return getTemplateStateForCompleteStatus(creditEngineReason, creditState);
                }

                if (creditState.getState().getStatus().equals(CreditEngineResponseDto.CreditStateScoreStatus.BLOCK)) {
                    return getTemplateStateForBlockStatus(creditEngineReason);
                }

                if (customerProductDetailDTO.isGrayList()) {
                    return getTemplateStateForGrayList(creditState, creditEngineReason);
                }

                log.info("No suitable condition state was found for product {} and cif {}, credit state={}", customerProductDetailDTO.getProductCode(), cif, creditState);
                throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_PRODUCT_EMPTY_STATE);
            });
    }

    private ConditionTemplate.State getTemplateStateBasedOnLoanApplication(GetLoanApplicationDto loanApplicationDto) {
        if (Objects.isNull(loanApplicationDto.getGuarantorDetail()) ||
            GetLoanApplicationDto.JourneyType.THIRD_PARTY.equals(loanApplicationDto.getGuarantorDetail().getJourneyType())) {
            return conditionTemplateMapper.toTemplateState(loanApplicationDto.getLoanApplicationStatus());
        }
        log.info("Loan application inquiry result: {}", loanApplicationDto.getInquiryResult());

        var guarantorDTOS = Optional.ofNullable(loanApplicationDto.getGuarantorDetail().getGuarantors()).orElse(List.of());
        var hasNotApprovedGuarantor = guarantorDTOS.stream()
            .anyMatch(guarantor -> guarantor.getStatus() == GuarantorDTO.GuarantorStatus.NOT_APPROVED);

        var hasRejectedGuarantor = guarantorDTOS.stream()
            .anyMatch(guarantor -> (guarantor.getStatus() == GuarantorDTO.GuarantorStatus.INQUIRY_REJECTED && GuarantorRejectionUtil.isGuarantorRejected(guarantor)));
        var borrowerInquiryPassed = loanApplicationDto.getInquiriesResult()
            .values()
            .stream()
            .allMatch(Boolean::booleanValue);
        log.info("Inquiry Statuses of Customer {} and Guarantors {} to having rejected", borrowerInquiryPassed, hasRejectedGuarantor);

        var borrowerSigned = loanApplicationDto.getGuarantorDetail().isBorrowerSigned();
        return switch (loanApplicationDto.getLoanApplicationStatus()) {
            case WAITING_FOR_ADD_GUARANTOR -> hasNotApprovedGuarantor
                ? NOT_APPROVED_AND_ROLLED_BACK_TO_WAITING_FOR_ADD_GUARANTOR
                : WAITING_FOR_ADD_GUARANTOR;
            case WAITING_FOR_GUARANTOR_APPROVE -> WAITING_FOR_GUARANTOR_APPROVE;
            case WAITING_FOR_SIGN -> borrowerSigned
                ? WAITING_FOR_SIGN_GUARANTORS
                : WAITING_FOR_SIGN;
            case WAITING_FOR_INQUIRY -> WAITING_FOR_INQUIRY;
            case INQUIRY_EXPIRED -> INQUIRY_EXPIRED;
            case INQUIRY_REJECTED -> {
                if (!borrowerInquiryPassed && !hasRejectedGuarantor) {
                    yield INQUIRY_REJECTED;
                } else if (!borrowerInquiryPassed) {
                    yield INQUIRY_REJECTED_CUSTOMER_AND_GUARANTORS;
                } else {
                    yield INQUIRY_REJECTED_GUARANTORS;
                }
            }
            case WAITING_FOR_ESTABLISH -> WAITING_FOR_ESTABLISH;
            default -> {
                log.info("Appropriate template state for guarantor based product not found, product code: {}, application status: {}", loanApplicationDto.getCreditProductCode(), loanApplicationDto.getLoanApplicationStatus());
                throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_PRODUCT_EMPTY_STATE);
            }
        };
    }

    private ConditionTemplate.State getTemplateStateWithoutCreditState(CustomerProductDetailDTO customerProductDetailDTO) {
        if (customerProductDetailDTO.isWhiteList()) {
            return WHITE_LIST_FIRST_STEP;
        }
        return Optional.of(customerProductDetailDTO.isGrayList())
            .filter(Boolean.TRUE::equals)
            .map(ignored -> GRAY_LIST_FIRST_STEP)
            .orElseThrow(() -> new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_PRODUCT_EMPTY_STATE));
    }

    public ConditionTemplate.State getTemplateStateForCompleteStatus(CreditEngineReason creditEngineReason, CreditEngineResponseDto creditState) {
        var state = (Objects.equals(creditEngineReason, CreditEngineReason.VIP) || creditState.getAllocationCount() >= 1)
            ? WHITE_LIST_NEXT_STEP
            : WHITE_LIST_FIRST_STEP;

        log.info("Complete condition template state is {}", state);
        return state;
    }

    public ConditionTemplate.State getTemplateStateForGrayList(CreditEngineResponseDto creditState, CreditEngineReason creditEngineReason) {
        var state = (creditState.getAllocationCount() < 1 && !Objects.equals(creditEngineReason, CreditEngineReason.VIP))
            ? GRAY_LIST_FIRST_STEP
            : GRAY_LIST_NEXT_STEP;

        log.info("In-progress condition template state is {}", state);
        return state;
    }

    public ConditionTemplate.State getTemplateStateForBlockStatus(CreditEngineReason creditEngineReason) {
        var state = switch (creditEngineReason) {
            case BAD_USER, BLACK_LIST -> BLOCK_USER;
            default -> BLOCK_LOAN;
        };

        log.info("Block condition template state is {}", state);
        return state;
    }
}
