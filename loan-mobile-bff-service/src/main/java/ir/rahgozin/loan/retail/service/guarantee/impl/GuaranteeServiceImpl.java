package ir.rahgozin.loan.retail.service.guarantee.impl;

import com.blubank.commons.types.util.NumberUtil;
import ir.rahgozin.common.dateutils.DateUtils;
import ir.rahgozin.common.dateutils.PersianDateUtils;
import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.common.enums.LoanStatusEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.adapter.loanguarantee.LoanGuaranteeAdapter;
import ir.rahgozin.loan.retail.client.account.AccountFeignHandler;
import ir.rahgozin.loan.retail.client.account.model.GetAccountInfoDto;
import ir.rahgozin.loan.retail.client.loanorigination.LoanOriginationFeignHandler;
import ir.rahgozin.loan.retail.infrastructure.exception.MobileExceptionErrorCodeEnum;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.retail.model.dto.GuaranteeDetailsDTO;
import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import ir.rahgozin.loan.retail.model.dto.LoanDetailResponseDto;
import ir.rahgozin.loan.retail.model.dto.LoanGuaranteeDTO;
import ir.rahgozin.loan.retail.model.enumuration.HintKey;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import ir.rahgozin.loan.retail.service.guarantee.GuaranteeService;
import ir.rahgozin.loan.retail.service.hint.HintManagementService;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import solutions.saman.bluebank.LoanApplicationGuaranteeDetails;
import solutions.saman.bluebank.LoanConditionDetailsRow;
import solutions.saman.bluebank.LoanConditionDetailsRowStyle;
import solutions.saman.bluebank.LoanGuarantee;
import solutions.saman.bluebank.services.*;

import java.time.LocalDate;
import java.util.ArrayList;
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
    HintManagementService hintManagementService;
    HintMapper hintMapper;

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
    public LoanGetApplicationGuaranteeDetailsResponse getDetails(String requestId, LoanGetApplicationGuaranteeDetailsRequest request) {
        var guaranteeId = request.getGuaranteeId();
        log.info("Getting the guarantee details of {}", guaranteeId);

        log.info("Retrieve guarantee details");
        var detailsDto = loanOriginationFeignHandler.getLoanGuaranteeDetails(requestId, guaranteeId);
        log.info("adapt details of guarantee by info: {}", detailsDto);

        log.info("Retrieve account info");
        var accountInfo = Optional.ofNullable(accountFeignHandler.getAccountInfo(detailsDto.getBorrowerCif()))
                .orElseThrow(() -> {
                    log.error("accountInfo is null after calling account getAccountInfo service");
                    return new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_ACCOUNT_IS_NOT_AVAILABLE);
                });

        log.info("Build detail rows");
        var detailRows = buildDetailsRows(requestId, detailsDto, accountInfo , detailsDto.getLoanApplicationReference());

        var detailsBuilder = LoanApplicationGuaranteeDetails.newBuilder();
        List<HintKey> hintKeys = determineHintKeysToShowInPage(detailsDto);

        if (!hintKeys.isEmpty()) {
            List<Hint> hints = hintManagementService.getHintsByKeysInAndPagesIn(hintKeys, List.of(Hint.Page.GUARANTEE_DETAILS_PAGE));
            hints.forEach(hint -> detailsBuilder.addHints(hintMapper.mapLoanHint(hint)));
        }

        log.info("Setting rows in LoanDetailAdapter");
        detailRows.forEach(detailsBuilder::addDetailsRows);
        detailsBuilder.setTitle(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_DETAILS_GUARANTEE_TITLE));
        return LoanGetApplicationGuaranteeDetailsResponse.newBuilder()
            .setContext(protoMapperUtil.buildResponseContext(request.getContext().getRequestId()))
            .setDetails(detailsBuilder)
            .build();
    }

    private List<HintKey> determineHintKeysToShowInPage(GuaranteeDetailsDTO detailsDto) {
        List<HintKey> hintKeys = new ArrayList<>();
        if (GuaranteeDetailsDTO.LoanApplicationStatusEnum.APPLICATION_CANCELED.equals(detailsDto.getLoanApplicationStatus())) {
            hintKeys.add(HintKey.LOAN_REQUEST_CANCELED_BY_BORROWER);
        } else if (GuaranteeDetailsDTO.GuarantorStatus.CANCELED.equals(detailsDto.getGuarantorStatus()) ||
                   GuaranteeDetailsDTO.GuarantorStatus.NOT_APPROVED.equals(detailsDto.getGuarantorStatus())) {
            hintKeys.add(HintKey.GUARANTEE_REQUEST_REJECTED_BY_YOU);
        } else if (GuaranteeDetailsDTO.GuarantorStatus.REMOVED.equals(detailsDto.getGuarantorStatus())) {
            hintKeys.add(HintKey.GUARANTEE_REQUEST_CANCELED_BY_BORROWER);
        } else if (GuaranteeDetailsDTO.GuarantorStatus.DE_LINKED.equals(detailsDto.getGuarantorStatus())) {
            hintKeys.add(HintKey.LOAN_GUARANTEED_WAS_SETTLED);
        }
        return hintKeys;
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

    public List<LoanConditionDetailsRow.Builder> buildDetailsRows(String requestId, GuaranteeDetailsDTO detailsDto, GetAccountInfoDto accountInfo , String loanApplicationReference) {
        boolean isSettled = GuaranteeDetailsDTO.GuarantorStatus.DE_LINKED.equals(detailsDto.getGuarantorStatus());
        boolean isCanceled = GuaranteeDetailsDTO.GuarantorStatus.CANCELED.equals(detailsDto.getGuarantorStatus());

        MessageKey loanAmountMessageKey = MessageKey.LOAN_APPLICATION_DETAILS_GUARANTEE_LOAN_AMOUNT;
        MessageKey fullNameMessageKey = MessageKey.LOAN_APPLICATION_DETAILS_GUARANTEE_BORROWER_FULL_NAME;
        MessageKey dateMessageKey = isSettled
                ? MessageKey.LOAN_APPLICATION_DETAILS_GUARANTEE_SETTLED_DATE
                : isCanceled
                ? MessageKey.LOAN_APPLICATION_DETAILS_GUARANTEE_REJECTED_DATE
                : MessageKey.LOAN_APPLICATION_DETAILS_GUARANTEE_CANCEL_DATE;

        LocalDate actionDate = isSettled
                ? fetchSettlementDate(requestId, loanApplicationReference)
                : detailsDto.getActionDate();

        String persianDate = toPersianDate(actionDate);
        String loanAmount = NumberUtil.convert(detailsDto.getLoanPrincipalAmount(), LocaleContextHolder.getLocale())
                .concat(MessageUtil.getMessage(MessageKey.IRAN_CURRENCY_WITH_SPACE));
        String borrowerName = accountInfo.getFullName().trim();

        return List.of(
                buildRow(loanAmountMessageKey, LoanConditionDetailsRowStyle.LOAN_CONDITION_DETAILS_ROW_STYLE_BOLD, loanAmount),
                buildRow(fullNameMessageKey, LoanConditionDetailsRowStyle.LOAN_CONDITION_DETAILS_ROW_STYLE_UNSPECIFIED, borrowerName),
                buildRow(dateMessageKey, LoanConditionDetailsRowStyle.LOAN_CONDITION_DETAILS_ROW_STYLE_UNSPECIFIED, persianDate)
        );
    }

    private LocalDate fetchSettlementDate(String requestId, String loanApplicationReference) {
        LocalDate settlementDate = null;
        LoanDetailResponseDto loanDetails = loanOriginationFeignHandler.getLoanDetail(requestId, loanApplicationReference);
        if (loanDetails != null && loanDetails.getLoanStatus().equals(LoanStatusEnum.SETTLED)) {
            settlementDate = loanDetails.getSettlementDate();
            log.info("loanApplicationReference={}, SettledDate={}", loanApplicationReference, settlementDate);
        }
        return settlementDate;
    }

    private String toPersianDate(LocalDate date) {
        return PersianDateUtils.getPersianDateByPattern(
                DateUtils.toDate(date),
                "yyyy/MM/dd",
                PersianDateUtils.PERSIAN_LOCALE);
    }

}
