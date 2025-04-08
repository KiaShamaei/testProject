package ir.rahgozin.loan.retail.service.condition.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import ir.rahgozin.loan.retail.model.dto.LoanGuaranteeDTO;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.ActionStatusEnum;
import ir.rahgozin.loan.retail.model.enumuration.CreditEngineReason;
import ir.rahgozin.loan.retail.repository.condition.TemplateGuaranteeJourneyRepository;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplateGuaranteeJourney;
import ir.rahgozin.loan.retail.service.condition.ConditionTemplateService;
import ir.rahgozin.loan.retail.service.condition.dto.CustomerProductDetailDTO;
import ir.rahgozin.loan.retail.service.condition.mapper.ConditionTemplateMapper;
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
    TemplateGuaranteeJourneyRepository templateGuaranteeJourneyRepository;

    @Override
    public ConditionTemplate.State getTemplateState(Optional<GetLoanApplicationDto> getLoanApplicationDto, ProductStatusDto productStatusDto,
                                                    Optional<CreditEngineResponseDto> optionalCreditState, CustomerProductDetailDTO customerProductDetailDTO) {
        String cif = SecurityUtils.getCif();
        return getLoanApplicationDto.map(this::getTemplateStateBasedOnLoanApplication)
            .orElseGet(() -> {
                if (!customerProductDetailDTO.isCreditEngineInquiryRequired()) {
                    log.info("getting template state without inquiry from credit engine for product {} and cif {}", productStatusDto.getCode(), cif);
                    return getTemplateStateWithoutCreditState(customerProductDetailDTO);
                }
                if (customerProductDetailDTO.isExternalInquiryFailed()) {
                    log.info("External inquiry failed template state detected for product code: {} and cif: {}", productStatusDto.getCode(), cif);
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

                log.info("No suitable condition state was found for product {} and cif {}, credit state={}", productStatusDto.getCode(), cif, creditState);
                throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_PRODUCT_EMPTY_STATE);
            });
    }

    @Override
    public List<ConditionTemplate> getTemplateByJourneyId(Long journeyId) {
        return templateGuaranteeJourneyRepository.findByJourneyId(journeyId)
            .stream().map(ConditionTemplateGuaranteeJourney::getTemplate)
            .toList();
    }

    @Override
    public ConditionTemplate.State getGuaranteeTemplateState(List<GuarantorDTO> guarantors, String cif, LoanGuaranteeDTO loanGuaranteeDTO) {
        var currentGuarantor = guarantors.stream()
            .filter(guarantor -> cif.equals(guarantor.getCif()))
            .findFirst()
            .orElseThrow(() -> new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_ENTITY_NOT_FOUND));

        var otherGuarantor = guarantors.stream()
            .filter(guarantor -> !Objects.equals(cif, guarantor.getCif()))
            .findFirst()
            .orElseThrow(() -> new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_ENTITY_NOT_FOUND));

        if (isCurrentGuarantorApprovedWithDifferentStatus(guarantors, currentGuarantor)) {
            return GUARANTEE_WAITING_FOR_OTHER_APPROVE;
        }

        var loanStatus = loanGuaranteeDTO.getLoanApplicationInfo().getStatus();
        if (loanStatus == LoanGuaranteeDTO.LoanApplicationStatusEnum.WAITING_FOR_INQUIRY) {
            log.info("Waiting for Inquiry Template Selection");
            return GUARANTEE_WAITING_FOR_INQUIRY;
        } else if (loanStatus == LoanGuaranteeDTO.LoanApplicationStatusEnum.INQUIRY_EXPIRED) {
            log.info("Inquiry expired Template Selection");
            return GUARANTEE_INQUIRY_EXPIRED;
        }

        if (loanStatus == LoanGuaranteeDTO.LoanApplicationStatusEnum.INQUIRY_REJECTED) {
            log.info("Inquiry Rejected Template Selection");
            return getRejectionTemplateState(loanGuaranteeDTO, currentGuarantor, otherGuarantor);
        }
        var guaranteeWaitingForSignGuarantor = determineSignStatus(loanGuaranteeDTO, currentGuarantor);
        if (guaranteeWaitingForSignGuarantor != null) return guaranteeWaitingForSignGuarantor;
        return conditionTemplateMapper.toTemplateState(currentGuarantor.getStatus());
    }

    private static ConditionTemplate.State determineSignStatus(LoanGuaranteeDTO loanGuaranteeDTO, GuarantorDTO currentGuarantor) {
        if (loanGuaranteeDTO.getLoanApplicationInfo().getStatus().equals(LoanGuaranteeDTO.LoanApplicationStatusEnum.WAITING_FOR_SIGN)) {
            if (loanGuaranteeDTO.getBorrower().getSigned()) {
                if (currentGuarantor.getStatus().equals(GuarantorDTO.GuarantorStatus.WAITING_FOR_SIGN)) {
                    return GUARANTEE_WAITING_FOR_SIGN_GUARANTOR;
                }
            } else {
                return GUARANTEE_WAITING_FOR_SIGN_GUARANTOR_AND_CUSTOMER;
            }
        }
        return null;
    }

    private boolean isCurrentGuarantorApprovedWithDifferentStatus(List<GuarantorDTO> guarantors, GuarantorDTO currentGuarantor) {
        var haveDifferentStatus = guarantors.stream()
            .anyMatch(guarantor -> !currentGuarantor.getStatus().equals(guarantor.getStatus()));
        return GuarantorDTO.GuarantorStatus.APPROVED.equals(currentGuarantor.getStatus()) && haveDifferentStatus;
    }

    private ConditionTemplate.State getRejectionTemplateState(LoanGuaranteeDTO loanGuaranteeDTO,
                                                              GuarantorDTO currentGuarantor, GuarantorDTO otherGuarantor) {
        var customerRejected = isCustomerRejected(loanGuaranteeDTO);
        var otherGuarantorRejected = isGuarantorRejected(otherGuarantor);
        var currentGuarantorRejected = isGuarantorRejected(currentGuarantor);

        log.info("Choosing the Inquiry Reject Template CurrentGuarantor {}, OtherGuarantor{}, Customer{} ",
            currentGuarantorRejected, otherGuarantorRejected, customerRejected);
        // I have to do implement this way, because The Loan Service of Guarantor inquiry is totally wrong
        // and I mentioned instead of field's name for business checking, they should have had enum values of inquiry types
        if (!currentGuarantorRejected) {
            if (otherGuarantorRejected) {
                return customerRejected
                    ? GUARANTEE_INQUIRY_REJECTED_OTHER_GUARANTOR_AND_CUSTOMER
                    : GUARANTEE_INQUIRY_REJECTED_OTHER_GUARANTOR;
            }
            if (customerRejected) {
                return GUARANTEE_INQUIRY_REJECTED_CUSTOMER;
            }
        } else {
            var isBlackListRejected = isBlackListRejectedGuarantor(currentGuarantor);
            if (customerRejected) {
                return isBlackListRejected
                    ? GUARANTEE_INQUIRY_REJECTED_GUARANTOR_BLACK_LIST_AND_CUSTOMER
                    : GUARANTEE_INQUIRY_REJECTED_GUARANTOR_AND_CUSTOMER;
            } else {
                return isBlackListRejected
                    ? GUARANTEE_INQUIRY_REJECTED_GUARANTOR_BLACK_LIST
                    : GUARANTEE_INQUIRY_REJECTED_GUARANTOR;
            }
        }
        return null;
    }

    private boolean isCustomerRejected(LoanGuaranteeDTO loanGuaranteeDTO) {
        var inquiryDetail = loanGuaranteeDTO.getBorrower().getInquiryDetail();
        return inquiryDetail != null && (
            Objects.equals(inquiryDetail.getSamat(), ActionStatusEnum.FAILED) ||
                Objects.equals(inquiryDetail.getScore(), ActionStatusEnum.FAILED) ||
                Objects.equals(inquiryDetail.getBlackList(), ActionStatusEnum.FAILED) ||
                Objects.equals(inquiryDetail.getBouncedCheque(), ActionStatusEnum.FAILED));
    }

    private boolean isGuarantorRejected(GuarantorDTO guarantor) {
        var inquiryDetail = guarantor.getInquiryDetail();
        return inquiryDetail != null && (
            Objects.equals(inquiryDetail.getSamat(), ActionStatusEnum.FAILED) ||
                Objects.equals(inquiryDetail.getScore(), ActionStatusEnum.FAILED) ||
                Objects.equals(inquiryDetail.getBlackList(), ActionStatusEnum.FAILED) ||
                Objects.equals(inquiryDetail.getBouncedCheque(), ActionStatusEnum.FAILED));
    }

    private boolean isBlackListRejectedGuarantor(GuarantorDTO guarantor) {
        var inquiryDetail = guarantor.getInquiryDetail();
        return inquiryDetail != null && Objects.equals(inquiryDetail.getBlackList(), ActionStatusEnum.FAILED);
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
            .anyMatch(guarantor -> guarantor.getStatus() == GuarantorDTO.GuarantorStatus.INQUIRY_REJECTED);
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
            case INQUIRY_EXPIRED -> INQUIRY_EXPIRED_CUSTOMER_OR_GUARANTORS;
            case INQUIRY_REJECTED -> {
                if (borrowerInquiryPassed == Boolean.FALSE && hasRejectedGuarantor == Boolean.FALSE) {
                    yield INQUIRY_REJECTED_CUSTOMER;
                } else if (borrowerInquiryPassed == Boolean.FALSE && hasRejectedGuarantor == Boolean.TRUE) {
                    yield INQUIRY_REJECTED_CUSTOMER_AND_GUARANTORS;
                } else {
                    yield INQUIRY_REJECTED_GUARANTORS;
                }
            }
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
