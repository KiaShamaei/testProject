package ir.rahgozin.loan.mobilebff.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import ir.rahgozin.loan.mobilebff.model.enumuration.AutoRepaymentChangeLevel;
import ir.rahgozin.loan.mobilebff.model.enumuration.AutomaticRepaymentStatus;
import ir.rahgozin.loan.mobilebff.model.enumuration.DisburseTypeEnum;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoanSummaryDto {

    String loanAccountNumber;
    String loanIban;
    String loanApplicationReference;
    Status status;
    Boolean hasPartialPaid;
    BigDecimal interestRate;
    BigDecimal commissionRate;
    Integer numberOfInstallments;
    LocalDate disburseDate;
    AutomaticRepaymentStatus automaticRepaymentStatus;
    String cif;
    String repaymentFundingAccountNumber;
    LocalDate firstInstallmentDate;
    LocalDate lastInstallmentDate;
    LocalDate nextRepaymentDate;
    Integer nextRepaymentNumber;
    BigDecimal currentUnpaidRepaymentAmount;
    Integer numberOfPaidInstallments;
    Integer numberOfUnpaidInstallments;
    Integer numberOfOverdueInstallments;
    BigDecimal totalOverdueAmount;
    BigDecimal totalUnpaidAmount;
    BigDecimal totalPaidAmount;
    BigDecimal totalPrincipalAmount;
    BigDecimal totalPaidPrincipalAmount;
    BigDecimal totalUnpaidPrincipalAmount;
    BigDecimal totalInterestAmount;
    BigDecimal totalPaidInterestAmount;
    BigDecimal totalUnpaidInterestAmount;
    BigDecimal totalCommissionAmount;
    BigDecimal totalPaidCommissionAmount;
    BigDecimal totalUnpaidCommissionAmount;
    BigDecimal totalPenaltyAmount;
    BigDecimal totalPaidPenaltyAmount;
    BigDecimal totalUnpaidPenaltyAmount;
    BigDecimal totalGrantedPenaltyAmount;
    BigDecimal totalGracedPenaltyAmount;
    BigDecimal totalUnpaidMainPenaltyAmount;
    BigDecimal totalUnpaidExtraPenaltyAmount;
    BigDecimal totalUnpaidOverduePrincipalAmount;
    BigDecimal totalUnpaidOverdueInterestAmount;
    BigDecimal totalUnpaidOverdueCommissionAmount;
    BigDecimal totalUnpaidDelinquentPrincipalAmount;
    BigDecimal totalUnpaidDelinquentInterestAmount;
    BigDecimal totalUnpaidDelinquentCommissionAmount;
    BigDecimal totalUnpaidDoubtFulPrincipalAmount;
    BigDecimal totalUnpaidDoubtFulInterestAmount;
    BigDecimal totalUnpaidDoubtFulCommissionAmount;
    Stage stage;
    BigDecimal penaltyRate;
    String samatProfileCode;
    String autoRepaymentProfileCode;
    AutoRepaymentChangeLevel autoRepaymentChangeLevel;
    Integer autoRepaymentProfileGracePeriod;
    DisburseTypeEnum disburseType;
    String disburseAccount;
    String creditProductCode;
    String creditProductName;
    List<RepaymentParticipate> repaymentParticipates;
    BigDecimal totalLegalCostAmount;
    BigDecimal totalPaidLegalCostAmount;
    BigDecimal totalUnPaidLegalCostAmount;
    Integer penaltyProfileGracePeriod;
    InstallmentSummaryDto installmentSummaryDto;

    @JsonIgnore
    public BigDecimal getTotalAmount() {
        return totalPaidAmount.add(totalUnpaidAmount);
    }

    public enum Status {
        ESTABLISHED, SETTLED, CANCELED,
    }

    public enum RepaymentParticipate {
        SYSTEM,PANEL,ORGANIZATION,SELF
    }

    public enum Stage {
        CURRENT, OVERDUE, DELINQUENT, DOUBTFUL
    }
}
