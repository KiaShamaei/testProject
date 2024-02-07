package ir.rahgozin.loan.mobilebff.utils;

import ir.rahgozin.loan.mobilebff.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.mobilebff.utils.mapping.ProtoMapperUtilImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import solutions.saman.bluebank.LoanProduct;

import java.math.BigDecimal;

@Profile("test")
@RequiredArgsConstructor
public class LoanProductMockHandler {
    final ProtoMapperUtilImpl protoMapperUtil;

    public LoanProductMockHandler() {
        protoMapperUtil = new ProtoMapperUtilImpl();
    }
    public LoanProduct mockLoanProduct() {
        LoanProduct.Builder loanProduct = LoanProduct.newBuilder();
        loanProduct.setId("1");
        loanProduct.setMaximumInstallments(12);
        loanProduct.setName("test");
        loanProduct.setInterestRate( protoMapperUtil.mapPercent(BigDecimal.valueOf(12.5)));
        loanProduct.setMaximumAmount( protoMapperUtil.mapAmount(BigDecimal.valueOf(500_000)));
        return loanProduct.build();
    }
}
