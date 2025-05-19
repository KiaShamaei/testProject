package ir.rahgozin.loan.retail.service.guarantor.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.adapter.loanapplication.LoanApplicationAdapter;
import ir.rahgozin.loan.retail.client.account.AccountFeignHandler;
import ir.rahgozin.loan.retail.client.account.model.AccountInquiryDTO;
import ir.rahgozin.loan.retail.client.account.model.InquiryKeyType;
import ir.rahgozin.loan.retail.client.loanorigination.LoanOriginationFeignHandler;
import ir.rahgozin.loan.retail.client.loanorigination.model.AddCustomerGuarantorCommand;
import ir.rahgozin.loan.retail.client.loanorigination.model.DeleteCustomerGuarantorCommand;
import ir.rahgozin.loan.retail.client.loanorigination.model.EditCustomerGuarantorCommand;
import ir.rahgozin.loan.retail.infrastructure.constants.GlobalSystemConstant;
import ir.rahgozin.loan.retail.infrastructure.exception.MobileExceptionErrorCodeEnum;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import ir.rahgozin.loan.retail.service.guarantor.GuarantorService;
import ir.rahgozin.loan.retail.service.guarantor.StatusConstants;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import solutions.saman.bluebank.services.*;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@Log4j2
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GuarantorServiceImpl implements GuarantorService {
    final AccountFeignHandler accountFeignHandler;
    final ProtoMapperUtil protoMapperUtil;
    final LoanOriginationFeignHandler loanOriginationFeignHandler;
    final LoanApplicationAdapter loanApplicationAdapter;

    @Override
    public LoanApplicationAddGuarantorResponse addGuarantor(String requestId, LoanApplicationAddGuarantorRequest request) {
        String loanApplicationId = request.getLoanApplicationId();
        log.info("add guarantor request, application id: {}", loanApplicationId);
        InquiryKeyType inquiryKeyType;
        String value;
        if (request.getLoanApplicationGuarantorCandidate().getAccountIdentifier().hasIban()) {
            inquiryKeyType = InquiryKeyType.IBAN;
            value = request.getLoanApplicationGuarantorCandidate().getAccountIdentifier().getIban().getRawValue();
            if (!GlobalSystemConstant.BLU_IBAN.matcher(value).matches()) {
                throw new LoanGeneralException(MobileExceptionErrorCodeEnum.IBAN_DOES_NOT_BELONG_TO_BLU);
            }
        } else if (request.getLoanApplicationGuarantorCandidate().getAccountIdentifier().hasPan()) {
            inquiryKeyType = InquiryKeyType.PAN;
            value = request.getLoanApplicationGuarantorCandidate().getAccountIdentifier().getPan().getRawValue();
            if (!GlobalSystemConstant.BLU_PAN.matcher(value).matches()) {
                throw new LoanGeneralException(MobileExceptionErrorCodeEnum.PAN_DOES_NOT_BELONG_TO_BLU);
            }
        } else {
            log.info("account identifier does not support, application id: {}", loanApplicationId);
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_BAD_REQUEST_INPUT);
        }

        log.info("Account inquiry for application id: {}, by type: {}", loanApplicationId, inquiryKeyType);
        AccountInquiryDTO accountInquiryDTO = accountFeignHandler.inquiryAccount(inquiryKeyType, value);

        log.info("fetch loan application from loan to add guarantor validations");
        GetLoanApplicationDto loanApplication = loanOriginationFeignHandler.getLoanApplicationByReference(loanApplicationId);

        log.info("validate account inquiry, application id: {}, by type: {}", loanApplicationId, inquiryKeyType);
        validateGuarantor(accountInquiryDTO, inquiryKeyType, value);

        Optional.ofNullable(loanApplication.getGuarantorDetail().getGuarantors())
            .ifPresent(guarantors -> {
                boolean guarantorExist = guarantors.stream().anyMatch(guarantorDTO -> guarantorDTO.getCif().equals(accountInquiryDTO.getParty().getCif()));
                if (guarantorExist) {
                    log.info("borrower tries add a duplicate guarantor");
                    throw new LoanGeneralException(MobileExceptionErrorCodeEnum.GUARANTOR_IS_ALREADY_ADDED);
                }
            });
        addOrUpdateGuarantor(requestId, request, loanApplication, accountInquiryDTO, loanApplicationId);
        return LoanApplicationAddGuarantorResponse.newBuilder()
            .setContext(protoMapperUtil.buildResponseContext(request.getContext().getRequestId()))
            .build();
    }

    @Override
    public LoanApplicationRegisterGuarantorResponse register(String requestId, LoanApplicationRegisterGuarantorRequest request) {
        String loanApplicationId = request.getLoanApplicationId();
        log.info("register guarantor request, application id: {}", loanApplicationId);

        log.info("fetch loan application from loan to register guarantor validations");
        GetLoanApplicationDto loanApplication = loanOriginationFeignHandler.getLoanApplicationByReference(loanApplicationId);

        List<GuarantorDTO> guarantorDTOS = Optional.ofNullable(loanApplication.getGuarantorDetail().getGuarantors())
            .orElseThrow(() -> new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_REQUIRED_GUARANTORS_NOT_INTRODUCED));

        if (guarantorDTOS.size() != loanApplication.getGuarantorDetail().getGuarantorsCount()) {
            log.info("user tries register guarantors when all required guarantors are not introduced, application id: {}, required guarantors: {}, introduced :{}",
                loanApplicationId, loanApplication.getGuarantorDetail().getGuarantorsCount(), guarantorDTOS.size());
            throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_REQUIRED_GUARANTORS_NOT_INTRODUCED);
        }

        GetLoanApplicationDto loanApplicationDto = loanOriginationFeignHandler.registerGuarantor(requestId, request.getLoanApplicationId());

        return LoanApplicationRegisterGuarantorResponse.newBuilder()
            .setLoanApplication(loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, null))
            .setContext(protoMapperUtil.buildResponseContext(request.getContext().getRequestId()))
            .build();
    }

    private void validateGuarantor(AccountInquiryDTO accountInquiryDTO, InquiryKeyType inquiryKeyType, String inquiredValue) {
        AccountInquiryDTO.Party party = Optional.ofNullable(accountInquiryDTO.getParty())
            .orElseThrow(() -> new LoanGeneralException(InquiryKeyType.IBAN.equals(inquiryKeyType) ?
                MobileExceptionErrorCodeEnum.ERROR_IBAN_NOT_FOUND : MobileExceptionErrorCodeEnum.ERROR_PAN_NOT_FOUND));
        if (Objects.isNull(party.getCif())) {
            log.info("User not found during account inquiry");
            throw new LoanGeneralException(InquiryKeyType.IBAN.equals(inquiryKeyType) ?
                MobileExceptionErrorCodeEnum.ERROR_IBAN_NOT_FOUND : MobileExceptionErrorCodeEnum.ERROR_PAN_NOT_FOUND);
        }

        if (SecurityUtils.getCif().equals(party.getCif())) {
            log.info("The borrower has entered their information as a guarantor");
            throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_BORROWER_CAN_NOT_BE_GUARANTOR);
        }

        if (InquiryKeyType.IBAN.equals(inquiryKeyType)) {
            List<AccountInquiryDTO.Saving> savings = Optional.ofNullable(accountInquiryDTO.getSavings())
                .orElseThrow(() -> new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_IBAN_NOT_FOUND));

            AccountInquiryDTO.Saving savingAccount = savings.stream().filter(saving -> inquiredValue.equals(saving.getIban())).findFirst()
                .orElseThrow(() -> new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_IBAN_NOT_FOUND));
            if (savingAccount.getStatus().getId() != StatusConstants.ACTIVATE.getCode()) {
                log.info("IBAN with status: {} can't be guarantor", savingAccount);
                throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_ACCOUNT_IS_NOT_AVAILABLE);
            }
        } else if (InquiryKeyType.PAN.equals(inquiryKeyType)) {
            List<AccountInquiryDTO.Card> cards = Optional.ofNullable(accountInquiryDTO.getCards())
                .orElseThrow(() -> new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_PAN_NOT_FOUND));
            AccountInquiryDTO.Card cardResponse = cards.stream().filter(card -> inquiredValue.equals(card.getPan())).findFirst()
                .orElseThrow(() -> new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_PAN_NOT_FOUND));
            if (!cardResponse.getStatus().equals("VALID")) {
                log.info("PAN with status: {} can't be guarantor", cardResponse);
                throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_ACCOUNT_IS_NOT_AVAILABLE);
            }
        }
    }

    private void addOrUpdateGuarantor(String requestId, LoanApplicationAddGuarantorRequest request,
                                      GetLoanApplicationDto loanApplication, AccountInquiryDTO accountInquiryDTO, String loanApplicationId) {
        var guarantorIndex = request.getLoanApplicationGuarantorCandidate().getGuarantorIndex();
        var guarantorsInfo = loanApplication.getGuarantorDetail().getGuarantors();
        var selectedGuarantor = guarantorsInfo.stream()
            .filter(guarantorDTO -> guarantorDTO.getIndex().equals(guarantorIndex))
            .findFirst();

        if (selectedGuarantor.isEmpty()) {
            addGuarantor(requestId, loanApplicationId, accountInquiryDTO);
        } else {
            updateGuarantor(requestId, loanApplicationId, accountInquiryDTO, selectedGuarantor.get());
        }
    }

    private void addGuarantor(String requestId, String loanApplicationId, AccountInquiryDTO accountInquiryDTO) {
        AddCustomerGuarantorCommand addCustomerGuarantorCommand = AddCustomerGuarantorCommand.builder()
            .cif(accountInquiryDTO.getParty().getCif())
            .build();
        loanOriginationFeignHandler.addCustomerGuarantor(requestId, loanApplicationId, addCustomerGuarantorCommand);
    }

    private void updateGuarantor(String requestId, String loanApplicationId, AccountInquiryDTO accountInquiryDTO, GuarantorDTO selectedGuarantor) {
        EditCustomerGuarantorCommand editCustomerGuarantorCommand = EditCustomerGuarantorCommand.builder()
            .newCif(accountInquiryDTO.getParty().getCif())
            .currentCif(selectedGuarantor.getCif())
            .build();
        loanOriginationFeignHandler.editCustomerGuarantor(requestId, loanApplicationId, editCustomerGuarantorCommand);
    }

    @Override
    public LoanApplicationDeleteGuarantorResponse deleteGuarantor(String requestId, LoanApplicationDeleteGuarantorRequest request) {

        String loanApplicationId = request.getLoanApplicationId();
        String guarantorCif = request.getCustomerId();

        log.info("delete guarantor, application id: {} and customer cif: {}", loanApplicationId, request.getCustomerId());

        GetLoanApplicationDto loanApplicationDto = loanOriginationFeignHandler.getLoanApplicationByReference(request.getLoanApplicationId());
        validateAccess(loanApplicationDto);

        GetLoanApplicationDto.GuarantorDetail getGuarantorDetail = Optional.ofNullable(loanApplicationDto.getGuarantorDetail())
                .orElseThrow(() -> {
                    log.error("Loan Application without getGuarantorDetail, loanApplicationReference : {}", loanApplicationId);
                    return new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_BAD_REQUEST_INPUT);
                });

        getGuarantorDetail.getGuarantors()
                .stream()
                .filter(guarantor -> request.getCustomerId().equals(guarantor.getCif()))
                .findFirst()
                .orElseThrow(() -> {
                    log.error("Failed to get guarantor with requested guarantor cif  : {} to delete for loanApplicationReference : {}", request.getCustomerId(), loanApplicationId);
                    return new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_BAD_REQUEST_INPUT);
                });

        DeleteCustomerGuarantorCommand deleteCustomerGuarantorCommand = DeleteCustomerGuarantorCommand.builder()
                .guarantorCif(guarantorCif)
                .applicationId(loanApplicationId)
                .build();
        loanOriginationFeignHandler.deleteGuarantor(requestId , deleteCustomerGuarantorCommand);

        return LoanApplicationDeleteGuarantorResponse.newBuilder()
                .setContext(protoMapperUtil.buildResponseContext(request.getContext().getRequestId()))
                .build();
    }

    private void validateAccess(GetLoanApplicationDto loanApplication) {
        if (!loanApplication.getCif().equals(SecurityUtils.getCif())) {
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_NOT_AUTHORIZED);
        }
    }
}
