package ir.rahgozin.loan.retail.utils.mockhandler;

import ir.rahgozin.common.dateutils.CurrentDateUtils;
import ir.rahgozin.loan.retail.model.dto.ActionButton;
import ir.rahgozin.loan.retail.model.dto.LoanSummaryDto;
import ir.rahgozin.loan.retail.model.dto.PrimaryLoanSummaryDto;
import ir.rahgozin.loan.retail.model.enumuration.AutoRepaymentChangeLevel;
import ir.rahgozin.loan.retail.model.enumuration.AutomaticRepaymentStatus;
import ir.rahgozin.loan.retail.model.enumuration.DisburseTypeEnum;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Profile("test")
public class LoanSummaryMockHandler {

    public static ActionButton mockActionButton() {
        ActionButton button = new ActionButton();
        button.setSize(ActionButton.LoanActionButtonSize.MEDIUM);
        button.setStyle(ActionButton.LoanActionButtonStyle.TEXT);
        button.setTitle("inProgressLoans");
        button.setDisabled(false);
        button.setAbsoluteAddress(UUID.randomUUID().toString());
        return button;
    }

    public LoanSummaryDto mockLoanSummaryDto(LoanSummaryDto.Status status) {
        LoanSummaryDto loanSummaryDto = new LoanSummaryDto();
        loanSummaryDto.setStatus(status);
        loanSummaryDto.setCreditProductCode("123");
        loanSummaryDto.setDisburseType(DisburseTypeEnum.SAVING_ACCOUNT);
        loanSummaryDto.setLoanAccountNumber("611821525000152992");
        loanSummaryDto.setLoanApplicationReference("LN_test");
        loanSummaryDto.setTotalPaidAmount(BigDecimal.ONE);
        loanSummaryDto.setTotalUnpaidAmount(BigDecimal.TEN);

        loanSummaryDto.setTotalPenaltyAmount(BigDecimal.TEN);

        loanSummaryDto.setTotalPrincipalAmount(BigDecimal.valueOf(7L));
        loanSummaryDto.setHasPartialPaid(false);
        loanSummaryDto.setNumberOfInstallments(12);
        loanSummaryDto.setNumberOfPaidInstallments(0);
        loanSummaryDto.setTotalOverdueAmount(BigDecimal.valueOf(0L));
        loanSummaryDto.setCurrentUnpaidRepaymentAmount(BigDecimal.valueOf(0L));
        loanSummaryDto.setAutomaticRepaymentStatus(AutomaticRepaymentStatus.AUTOMATIC);
        loanSummaryDto.setAutoRepaymentChangeLevel(AutoRepaymentChangeLevel.SELF);
        loanSummaryDto.setDisburseDate(LocalDate.now());
        loanSummaryDto.setNextRepaymentDate(LocalDate.now());
        loanSummaryDto.setLoanIban("IR140561611821525000145121");
        loanSummaryDto.setPrimaryLoanSummaryDto(mockPrimaryLoanSummaryDto());
        return loanSummaryDto;
    }

    public static List<LoanSummaryDto> mockLoanSummaries() {
        List<LoanSummaryDto> loanSummaries = new ArrayList<>();
        LoanSummaryDto loanSummaryDto = new LoanSummaryDto();
        loanSummaryDto.setLoanAccountNumber("611812341234122322");
        loanSummaryDto.setLoanIban("IR140561611821525000145121");
        loanSummaryDto.setLoanApplicationReference("10");
        loanSummaryDto.setStatus(LoanSummaryDto.Status.ESTABLISHED);
        loanSummaryDto.setHasPartialPaid(false);
        loanSummaryDto.setInterestRate(new BigDecimal("0"));
        loanSummaryDto.setCommissionRate(new BigDecimal("0"));
        loanSummaryDto.setNumberOfInstallments(6);
        loanSummaryDto.setDisburseDate(CurrentDateUtils.getCurrentLocalDate().minusDays(2));
        loanSummaryDto.setAutomaticRepaymentStatus(AutomaticRepaymentStatus.MANUAL);
        loanSummaryDto.setRepaymentFundingAccountNumber("3251512513");
        loanSummaryDto.setFirstInstallmentDate(CurrentDateUtils.getCurrentLocalDate().minusDays(2));
        loanSummaryDto.setLastInstallmentDate(CurrentDateUtils.getCurrentLocalDate().minusDays(2).plusMonths(5));
        loanSummaryDto.setNextRepaymentDate(CurrentDateUtils.getCurrentLocalDate());
        loanSummaryDto.setNextRepaymentNumber(2);
        loanSummaryDto.setCurrentUnpaidRepaymentAmount(new BigDecimal("3000000"));
        loanSummaryDto.setNumberOfPaidInstallments(0);
        loanSummaryDto.setNumberOfUnpaidInstallments(0);
        loanSummaryDto.setNumberOfOverdueInstallments(1);
        loanSummaryDto.setTotalOverdueAmount(new BigDecimal("0"));
        loanSummaryDto.setTotalUnpaidAmount(new BigDecimal("15000000"));
        loanSummaryDto.setTotalPaidAmount(new BigDecimal("3000000"));
        loanSummaryDto.setTotalPrincipalAmount(new BigDecimal("15000000"));
        loanSummaryDto.setTotalPaidPrincipalAmount(new BigDecimal("3000000"));
        loanSummaryDto.setTotalUnpaidPrincipalAmount(new BigDecimal("12000000"));
        loanSummaryDto.setTotalInterestAmount(new BigDecimal("0"));
        loanSummaryDto.setTotalPaidInterestAmount(new BigDecimal("0"));
        loanSummaryDto.setTotalUnpaidInterestAmount(new BigDecimal("0"));
        loanSummaryDto.setTotalCommissionAmount(new BigDecimal("0"));
        loanSummaryDto.setTotalPaidCommissionAmount(new BigDecimal("0"));
        loanSummaryDto.setTotalUnpaidCommissionAmount(new BigDecimal("0"));
        loanSummaryDto.setTotalPenaltyAmount(new BigDecimal("1000"));
        loanSummaryDto.setTotalPaidPenaltyAmount(new BigDecimal("0"));
        loanSummaryDto.setTotalUnpaidPenaltyAmount(new BigDecimal("0"));
        loanSummaryDto.setTotalGrantedPenaltyAmount(new BigDecimal("0"));
        loanSummaryDto.setTotalGracedPenaltyAmount(new BigDecimal("0"));
        loanSummaryDto.setTotalUnpaidMainPenaltyAmount(new BigDecimal("0"));
        loanSummaryDto.setTotalUnpaidExtraPenaltyAmount(new BigDecimal("0"));
        loanSummaryDto.setTotalUnpaidOverduePrincipalAmount(new BigDecimal("0"));
        loanSummaryDto.setTotalUnpaidOverdueInterestAmount(new BigDecimal("0"));
        loanSummaryDto.setTotalUnpaidOverdueCommissionAmount(new BigDecimal("0"));
        loanSummaryDto.setTotalUnpaidDelinquentPrincipalAmount(new BigDecimal("0"));
        loanSummaryDto.setTotalUnpaidDelinquentInterestAmount(new BigDecimal("0"));
        loanSummaryDto.setTotalUnpaidDelinquentCommissionAmount(new BigDecimal("0"));
        loanSummaryDto.setTotalUnpaidDoubtFulPrincipalAmount(new BigDecimal("0"));
        loanSummaryDto.setTotalUnpaidDoubtFulInterestAmount(new BigDecimal("0"));
        loanSummaryDto.setTotalUnpaidDoubtFulCommissionAmount(new BigDecimal("0"));
        loanSummaryDto.setStage(LoanSummaryDto.Stage.CURRENT);
        loanSummaryDto.setPenaltyRate(new BigDecimal("0"));
        loanSummaryDto.setAutoRepaymentChangeLevel(AutoRepaymentChangeLevel.SELF);
        loanSummaryDto.setAutoRepaymentProfileGracePeriod(0);
        loanSummaryDto.setDisburseType(DisburseTypeEnum.GL_ACCOUNT);
        loanSummaryDto.setRepaymentParticipates(List.of(LoanSummaryDto.RepaymentParticipate.ORGANIZATION, LoanSummaryDto.RepaymentParticipate.SELF,
                LoanSummaryDto.RepaymentParticipate.PANEL));
        loanSummaryDto.setCreditProductCode("10");
        PrimaryLoanSummaryDto primaryLoanSummaryDto = new PrimaryLoanSummaryDto();
        primaryLoanSummaryDto.setGracePeriod(6);
        primaryLoanSummaryDto.setRemainingDays(160L);
        primaryLoanSummaryDto.setArrearsDays(0L);
        primaryLoanSummaryDto.setNextRepaymentDate(CurrentDateUtils.getCurrentLocalDate());
        primaryLoanSummaryDto.setNextRepaymentNumber(0);
        primaryLoanSummaryDto.setInGracePeriod(false);
        primaryLoanSummaryDto.setSettlementFullyGrantMonth(0);
        primaryLoanSummaryDto.setLoanApplicationReference("10");
        primaryLoanSummaryDto.setLoanAccountNumber("611812341234122322");
        primaryLoanSummaryDto.setRepaymentParticipates(List.of(PrimaryLoanSummaryDto.RepaymentParticipate.ORGANIZATION, PrimaryLoanSummaryDto.RepaymentParticipate.SELF,
                PrimaryLoanSummaryDto.RepaymentParticipate.PANEL));

        loanSummaryDto.setPrimaryLoanSummaryDto(primaryLoanSummaryDto);

        loanSummaries.add(loanSummaryDto);
        return loanSummaries;
    }

    public PrimaryLoanSummaryDto mockPrimaryLoanSummaryDto() {
        PrimaryLoanSummaryDto primaryLoanSummaryDto = new PrimaryLoanSummaryDto();
        primaryLoanSummaryDto.setGracePeriod(5);
        primaryLoanSummaryDto.setRemainingDays(1L);
        primaryLoanSummaryDto.setArrearsDays(0L);
        primaryLoanSummaryDto.setNextRepaymentDate(CurrentDateUtils.getCurrentLocalDate());
        primaryLoanSummaryDto.setNextRepaymentNumber(2);
        primaryLoanSummaryDto.setInGracePeriod(false);
        primaryLoanSummaryDto.setSettlementFullyGrantMonth(7);
        primaryLoanSummaryDto.setLoanApplicationReference("LN_test_reference");
        primaryLoanSummaryDto.setLoanAccountNumber("LN_test_loan_account_number");
        return primaryLoanSummaryDto;
    }
}
