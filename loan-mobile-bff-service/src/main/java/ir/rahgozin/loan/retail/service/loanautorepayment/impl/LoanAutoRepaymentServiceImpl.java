package ir.rahgozin.loan.retail.service.loanautorepayment.impl;

import ir.rahgozin.loan.retail.client.loanestablishment.LoanAutoRepaymentFeignHandler;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ByteStringUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.retail.model.command.AutoRepaymentChangeStatusCommand;
import ir.rahgozin.loan.retail.service.loanautorepayment.LoanAutoRepaymentService;
import ir.rahgozin.loan.retail.service.loanautorepayment.mapper.LoanAutoRepaymentServiceMapper;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import solutions.saman.bluebank.services.LoanAutoRepaymentStatusUpdateRequest;
import solutions.saman.bluebank.services.LoanAutoRepaymentStatusUpdateResponse;

@Service
@Log4j2
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LoanAutoRepaymentServiceImpl implements LoanAutoRepaymentService {
    LoanAutoRepaymentFeignHandler loanAutoRepaymentFeignHandler;
    ProtoMapperUtil protoMapperUtil;
    LoanAutoRepaymentServiceMapper mapper;

    @Override
    public LoanAutoRepaymentStatusUpdateResponse updateAutoRepaymentStatus(LoanAutoRepaymentStatusUpdateRequest request) {
        AutoRepaymentChangeStatusCommand command = new AutoRepaymentChangeStatusCommand();
        command.setAutomaticRepaymentStatus(mapper.toAutomaticRepaymentStatus(request.getAutoRepaymentStatus()));
        loanAutoRepaymentFeignHandler.updateAutoRepaymentStatus(ByteStringUtil.map(request.getContext().getRequestId()),request.getAccountId().getRawValue(), command);
        LoanAutoRepaymentStatusUpdateResponse.Builder responseBuilder = LoanAutoRepaymentStatusUpdateResponse.newBuilder();
        return responseBuilder.setContext(protoMapperUtil.buildResponseContext(request.getContext().getRequestId())).build();
    }
}
