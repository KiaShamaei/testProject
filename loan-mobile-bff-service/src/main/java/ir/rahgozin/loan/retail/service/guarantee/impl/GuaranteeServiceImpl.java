package ir.rahgozin.loan.retail.service.guarantee.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.adapter.loanguarantee.LoanGuaranteeAdapter;
import ir.rahgozin.loan.retail.client.loanorigination.LoanOriginationFeignHandler;
import ir.rahgozin.loan.retail.infrastructure.exception.MobileExceptionErrorCodeEnum;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import ir.rahgozin.loan.retail.model.dto.LoanGuaranteeDTO;
import ir.rahgozin.loan.retail.service.guarantee.GuaranteeService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import solutions.saman.bluebank.LoanGuarantee;
import solutions.saman.bluebank.services.LoanApplicationAcceptGuaranteeRequest;
import solutions.saman.bluebank.services.LoanApplicationAcceptGuaranteeResponse;
import solutions.saman.bluebank.services.LoanApplicationRejectGuaranteeRequest;
import solutions.saman.bluebank.services.LoanApplicationRejectGuaranteeResponse;

import java.util.List;
import java.util.Optional;

@Log4j2
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GuaranteeServiceImpl implements GuaranteeService {
    final ProtoMapperUtil protoMapperUtil;
    final LoanOriginationFeignHandler loanOriginationFeignHandler;
    final LoanGuaranteeAdapter loanGuaranteeAdapter;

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
