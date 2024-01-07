package ir.rahgozin.loan.mobilebff.service.creditstate.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.loaninterface.externalservice.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.loaninterface.externalservice.creditengine.port.CreditEnginePort;
import ir.rahgozin.loan.mobilebff.exception.MobileExceptionErrorCodeEnum;
import ir.rahgozin.loan.mobilebff.service.creditstate.ProductCreditStateManagementService;
import ir.rahgozin.loan.mobilebff.adapter.creditstate.ProductCreditStateAdapter;
import ir.rahgozin.loan.mobilebff.utils.mapping.ProtoMapperUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import solutions.saman.bluebank.LoanProductCreditState;
import solutions.saman.bluebank.services.GetLoanProductCreditStateRequest;
import solutions.saman.bluebank.services.GetLoanProductCreditStateResponse;

@Log4j2
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Service
public class ProductCreditStateManagementServiceImpl implements ProductCreditStateManagementService {
    final CreditEnginePort conditionCreditStatePort;
    final ProductCreditStateAdapter adapter;
    final ProtoMapperUtil protoMapperUtil;

    @Override
    public GetLoanProductCreditStateResponse getConditionCreditState(GetLoanProductCreditStateRequest request) {
        String cif = SecurityUtils.getCif();
        CreditEngineResponseDto responseDto;
        try {
            responseDto = conditionCreditStatePort.getConditionCreditState(cif, request.getLoanProductCreditStateQuery().getProductId());
        } catch (Exception e) {
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_CREDIT_ENGINE_NOT_AVAILABLE);
        }
        GetLoanProductCreditStateResponse.Builder responseBuilder = GetLoanProductCreditStateResponse.newBuilder();
        if (isInformPage(responseDto)) {
            responseBuilder.setLoanProductCreditState(LoanProductCreditState.newBuilder().setInform(adapter.buildLoanProductCreditStateInform(responseDto)));
        } else {
            responseBuilder.setLoanProductCreditState(LoanProductCreditState.newBuilder().setAchievement(adapter.buildLoanProductCreditStateAchievement(responseDto, request.getLoanProductCreditStateQuery().getProductId())));
        }
        return responseBuilder.setContext(protoMapperUtil.buildResponseContext(request.getContext().getRequestId())).build();
    }

    private boolean isInformPage(CreditEngineResponseDto responseDto) {
        return responseDto.getState().getStatus().equals(CreditEngineResponseDto.CreditStateScoreStatus.BLOCK)
                || responseDto.getState().getStatus().equals(CreditEngineResponseDto.CreditStateScoreStatus.WAITING)
                || (responseDto.getState().getStatus().equals(CreditEngineResponseDto.CreditStateScoreStatus.COMPLETED) &&
                (responseDto.getState().getReason().equals("vip") ||  responseDto.getState().getReason().equals("settlement_loan_by_good_customer")));
    }
}
