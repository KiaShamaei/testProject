package ir.rahgozin.loan.retail.service.guarantee.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.adapter.loanguarantee.LoanGuaranteeAdapter;
import ir.rahgozin.loan.retail.client.account.AccountFeignHandler;
import ir.rahgozin.loan.retail.client.loanorigination.LoanOriginationFeignHandler;
import ir.rahgozin.loan.retail.infrastructure.exception.MobileExceptionErrorCodeEnum;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.StringMapperUtil;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationGuaranteeDetailsDTO;
import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import ir.rahgozin.loan.retail.model.dto.LoanGuaranteeDTO;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.service.guarantee.GuaranteeService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import solutions.saman.bluebank.LoanApplicationGuaranteeDetails;
import solutions.saman.bluebank.LoanConditionDetailsRow;
import solutions.saman.bluebank.LoanConditionDetailsRowStyle;
import solutions.saman.bluebank.LoanGuarantee;
import solutions.saman.bluebank.services.*;

import java.util.List;
import java.util.Optional;

@Log4j2
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GuaranteeServiceImpl implements GuaranteeService {
    ProtoMapperUtil protoMapperUtil;
    LoanOriginationFeignHandler loanOriginationFeignHandler;
    LoanGuaranteeAdapter loanGuaranteeAdapter;
    AccountFeignHandler accountFeignHandler;

    static final List<GuarantorDTO.GuarantorStatus> VALID_STATUSES_TO_ACCEPT = List.of(GuarantorDTO.GuarantorStatus.NOT_APPROVED,
        GuarantorDTO.GuarantorStatus.WAITING_FOR_APPROVE);

    static final List<GuarantorDTO.GuarantorStatus> VALID_STATUSES_TO_REJECT = List.of(GuarantorDTO.GuarantorStatus.NOT_APPROVED,
        GuarantorDTO.GuarantorStatus.APPROVED,
        GuarantorDTO.GuarantorStatus.WAITING_FOR_APPROVE,
        GuarantorDTO.GuarantorStatus.INQUIRY_ACCEPTED,
        GuarantorDTO.GuarantorStatus.INQUIRY_REJECTED,
        GuarantorDTO.GuarantorStatus.WAITING_FOR_SIGN,
        GuarantorDTO.GuarantorStatus.WAITING_FOR_CUSTOMER_SIGN);

    @Override
    public LoanApplicationAcceptGuaranteeResponse acceptGuarantee(String requestId, LoanApplicationAcceptGuaranteeRequest request) {
        String guaranteeId = request.getGuaranteeId();
        if (!StringUtils.hasText(guaranteeId)) {
            log.error("guaranteeId is empty, during accept guarantee");
        }

        log.info("get guarantee id {} from loan during accept", guaranteeId);
        LoanGuaranteeDTO loanGuarantee = loanOriginationFeignHandler.getLoanGuaranteeByGuaranteeId(guaranteeId);

        validateCurrentGuarantor(loanGuarantee, VALID_STATUSES_TO_ACCEPT);

        LoanGuaranteeDTO acceptGuaranteeResponse = loanOriginationFeignHandler.acceptGuaranteeRequest(requestId, guaranteeId);

        log.info("adapting loan guarantee acceptance to loan guarantee as protobuf");
        LoanGuarantee adaptedLoanGuarantee = loanGuaranteeAdapter.adaptLoanGuaranteeDTO(acceptGuaranteeResponse);

        return LoanApplicationAcceptGuaranteeResponse.newBuilder().setLoanGuarantee(adaptedLoanGuarantee).setContext(protoMapperUtil.buildResponseContext(request.getContext().getRequestId())).build();
    }

    @Override
    public LoanApplicationRejectGuaranteeResponse rejectGuarantee(String requestId, LoanApplicationRejectGuaranteeRequest request) {
        String guaranteeId = request.getGuaranteeId();
        if (!StringUtils.hasText(guaranteeId)) {
            log.error("guaranteeId is empty, during reject guarantee");
        }

        log.info("get guarantee id {} from loan during reject", guaranteeId);
        LoanGuaranteeDTO loanGuarantee = loanOriginationFeignHandler.getLoanGuaranteeByGuaranteeId(guaranteeId);

        validateCurrentGuarantor(loanGuarantee, VALID_STATUSES_TO_REJECT);

        LoanGuaranteeDTO rejectGuaranteeResponse = loanOriginationFeignHandler.rejectGuaranteeRequest(requestId, guaranteeId);

        log.info("adapting loan guarantee-reject to loan guarantee as protobuf");
        LoanGuarantee adaptedLoanGuarantee = loanGuaranteeAdapter.adaptLoanGuaranteeDTO(rejectGuaranteeResponse);

        return LoanApplicationRejectGuaranteeResponse.newBuilder().setLoanGuarantee(adaptedLoanGuarantee).setContext(protoMapperUtil.buildResponseContext(request.getContext().getRequestId())).build();
    }

    @Override
    public LoanGetApplicationGuaranteeDetailsResponse getDetail(String requestId, LoanGetApplicationGuaranteeDetailsRequest request) {
        var guaranteeId = request.getGuaranteeId();
        log.info("Getting the guarantee details of {}", guaranteeId);

        log.info("Retrieve guarantee details");
        var detailsDto = new GetLoanApplicationGuaranteeDetailsDTO();

        log.info("Retrieve account info");
        var accountInfo = Optional.ofNullable(accountFeignHandler.getAccountInfo(detailsDto.getBorrowerCif()))
            .orElseThrow(() -> {
                log.error("accountInfo is null after calling account getAccountInfo service");
                return new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_ACCOUNT_IS_NOT_AVAILABLE);
            });

        log.info("Build detail rows");
        var detailRows = List.of(
            buildRow(
                MessageKey.LOAN_APPLICATION_DETAILS_GUARANTEE_REJECTED_LOAN_AMOUNT,
                LoanConditionDetailsRowStyle.LOAN_CONDITION_DETAILS_ROW_STYLE_BOLD,
                detailsDto.getLoanApplicationAmount().toString()
            ),
            buildRow(
                MessageKey.LOAN_APPLICATION_DETAILS_GUARANTEE_REJECTED_BORROWER_FULL_NAME,
                LoanConditionDetailsRowStyle.LOAN_CONDITION_DETAILS_ROW_STYLE_UNSPECIFIED,
                accountInfo.getFullName().trim()
            ),
            buildRow(
                MessageKey.LOAN_APPLICATION_DETAILS_GUARANTEE_REJECTED_DATE,
                LoanConditionDetailsRowStyle.LOAN_CONDITION_DETAILS_ROW_STYLE_UNSPECIFIED,
                StringMapperUtil.formatToLongFormattedDate(detailsDto.getRejectionDate())
            )
        );

        log.info("Setting rows in LoanDetailAdapter");
        var details = LoanApplicationGuaranteeDetails.newBuilder();
        detailRows.forEach(details::addDetailsRows);
        log.info("Build final response {}", detailsDto);
        return LoanGetApplicationGuaranteeDetailsResponse.newBuilder()
            .setContext(protoMapperUtil.buildResponseContext(request.getContext().getRequestId()))
            .setDetails(details)
            .build();
    }

    private LoanConditionDetailsRow.Builder buildRow(MessageKey key, LoanConditionDetailsRowStyle style, String value) {
        return LoanConditionDetailsRow.newBuilder()
            .setTitle(MessageUtil.getMessage(key))
            .setStyle(style)
            .setValue(value);
    }

    private void validateCurrentGuarantor(LoanGuaranteeDTO loanGuarantee, List<GuarantorDTO.GuarantorStatus> expectedStatuses) {
        String customerCif = SecurityUtils.getCif();
        log.info("validate guarantor status in expected statuses: {}", expectedStatuses);

        Optional<GuarantorDTO> currentGuarantor = Optional.ofNullable(loanGuarantee.getGuarantorDetail().getGuarantors()).flatMap(guarantors -> {
            for (GuarantorDTO guarantorDTO : guarantors) {
                if (customerCif.equals(guarantorDTO.getCif())) {
                    return Optional.of(guarantorDTO);
                }
            }
            return Optional.empty();
        });

        if (currentGuarantor.isPresent()) {
            if (!expectedStatuses.contains(currentGuarantor.get().getStatus())) {
                log.error("customer status is not in expected statuses for accept guarantee: {}", currentGuarantor.get().getStatus());
                throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_USER_STATUS_IS_NOT_VALID_FOR_REQUESTED_OPERATION);
            }
        } else {
            log.info("user tries to accept/reject another guarantee: {}", loanGuarantee);
            throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_USER_STATUS_IS_NOT_VALID_FOR_REQUESTED_OPERATION);
        }
    }
}
