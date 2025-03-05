package ir.rahgozin.loan.retail.service.condition.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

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
                        return ConditionTemplate.State.EXTERNAL_INQUIRY_FAILED;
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
    public ConditionTemplate.State getGuaranteeTemplateState(List<GuarantorDTO> guarantors, String cif) {
        GuarantorDTO currentGuarantor = guarantors.stream().filter(guarantor -> cif.equals(guarantor.getCif())).findFirst().get();
        boolean haveDifferentStatus = guarantors.stream().anyMatch(guarantor -> !currentGuarantor.getStatus().equals(guarantor.getStatus()));
        if (GuarantorDTO.GuarantorStatus.APPROVED.equals(currentGuarantor.getStatus()) && haveDifferentStatus) {
            return GUARANTEE_WAITING_FOR_OTHER_APPROVE;
        }
        //todo check and handle other states after the inquiry's flow grooming
        ConditionTemplate.State state = conditionTemplateMapper.toTemplateState(currentGuarantor.getStatus());
        return state;
    }

    private ConditionTemplate.State getTemplateStateBasedOnLoanApplication(GetLoanApplicationDto loanApplicationDto) {
        //if (Objects.isNull(loanApplicationDto.getGuarantorsCount())) {
            return conditionTemplateMapper.toTemplateState(loanApplicationDto.getLoanApplicationStatus());
        //}

      /*  List<GuarantorDTO> guarantorDTOS = Optional.ofNullable(loanApplicationDto.getGuarantors())
                .orElse(new ArrayList<>());
        boolean hasNotApprovedGuarantor = guarantorDTOS.stream().anyMatch(guarantorDTO -> guarantorDTO.getStatus().equals(GuarantorDTO.GuarantorStatus.NOT_APPROVED));
        switch (loanApplicationDto.getLoanApplicationStatus()) {
            case WAITING_FOR_ADD_GUARANTOR -> {
                if (hasNotApprovedGuarantor) {
                    return NOT_APPROVED_AND_ROLLED_BACK_TO_WAITING_FOR_ADD_GUARANTOR;
                }
                return WAITING_FOR_ADD_GUARANTOR;
            }
            case WAITING_FOR_APPROVE_GUARANTOR -> {
                return WAITING_FOR_GUARANTOR_APPROVE;
            }
            case WAITING_FOR_INQUIRY -> {
                return WAITING_FOR_INQUIRY;
            }
            //todo check and handle other states after the inquiry's flow grooming
            default -> {
                log.info("appropriate template state for guarantor based product not found, product code: {}, application status: {}", loanApplicationDto.getCreditProductCode(), loanApplicationDto.getLoanApplicationStatus());
                throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_PRODUCT_EMPTY_STATE);
            }
        }*/
    }

    private ConditionTemplate.State getTemplateStateWithoutCreditState(CustomerProductDetailDTO customerProductDetailDTO) {
        if (customerProductDetailDTO.isWhiteList()) {
            return ConditionTemplate.State.WHITE_LIST_FIRST_STEP;
        }
        return Optional.of(customerProductDetailDTO.isGrayList())
                .filter(Boolean.TRUE::equals)
                .map(ignored -> ConditionTemplate.State.GRAY_LIST_FIRST_STEP)
                .orElseThrow(() -> new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_PRODUCT_EMPTY_STATE));
    }

    private ConditionTemplate.State getTemplateStateForCompleteStatus(CreditEngineReason creditEngineReason, CreditEngineResponseDto creditState) {
        ConditionTemplate.State state;
        if (creditEngineReason.equals(CreditEngineReason.VIP) || creditState.getAllocationCount() >= 1) {
            state = ConditionTemplate.State.WHITE_LIST_NEXT_STEP;
        } else {
            state = ConditionTemplate.State.WHITE_LIST_FIRST_STEP;
        }
        log.info("complete condition template state is {}", state);
        return state;
    }

    private ConditionTemplate.State getTemplateStateForGrayList(CreditEngineResponseDto creditState, CreditEngineReason creditEngineReason) {
        ConditionTemplate.State state;
        if (creditState.getAllocationCount() < 1 && !creditEngineReason.equals(CreditEngineReason.VIP)) {
            state = ConditionTemplate.State.GRAY_LIST_FIRST_STEP;
        } else {
            state = ConditionTemplate.State.GRAY_LIST_NEXT_STEP;
        }
        log.info("in progress condition template state is {}", state);
        return state;
    }

    private ConditionTemplate.State getTemplateStateForBlockStatus(CreditEngineReason creditEngineReason) {
        ConditionTemplate.State state;
        if (CreditEngineReason.BAD_USER.equals(creditEngineReason) || CreditEngineReason.BLACK_LIST.equals(creditEngineReason)) {
            state = ConditionTemplate.State.BLOCK_USER;
        } else {
            state = ConditionTemplate.State.BLOCK_LOAN;
        }
        log.info("block condition template state is {}", state);
        return state;
    }
}
