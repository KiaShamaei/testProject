package ir.rahgozin.loan.retail.model.command;

import ir.rahgozin.loan.common.dto.TenorDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.Map;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PUBLIC)
public class CreateLoanApplicationCommand {
    String cif;
    String creditProductCode;
    BigDecimal loanAmount;
    Integer numberOfRepayments;
    String fundingAccount;
    BigDecimal customerContributionAmount;
    Map<LoanApplicationNoteKey, Object> note;
    TenorDto repaymentTenor;
    TenorDto moratoriumTenor;
    TenorDto loanTermTenor;


    public enum LoanApplicationNoteKey {
        MULTIPLEX_TEMPLATE_ID,
        VENDOR_IBAN,
        SELLER_IBAN,
        PRODUCT_CODE,
        PRODUCT_NAME,
        REPAYMENT_TENOR_CODE,
        REPAYMENT_TENOR_VALUE,
        EXTERNAL_REFERENCES;
    }

}
