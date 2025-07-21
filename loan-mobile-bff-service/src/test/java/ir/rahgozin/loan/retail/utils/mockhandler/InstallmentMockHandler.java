package ir.rahgozin.loan.retail.utils.mockhandler;

import ir.rahgozin.loan.retail.model.dto.*;
import ir.rahgozin.loan.retail.repository.product.entity.Product;
import org.springframework.context.annotation.Profile;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

@Profile("test")
public class InstallmentMockHandler {

    public static InstallmentRepaymentDetailsDto mockInstallmentRepaymentDetailsDto() {

        InstallmentRepaymentDetailsDto installmentRepaymentDetailsDto = new InstallmentRepaymentDetailsDto();
        installmentRepaymentDetailsDto.setInstallmentAmount(new BigDecimal("300000"));
        installmentRepaymentDetailsDto.setInstallmentNumber(5);
        installmentRepaymentDetailsDto.setBorrowerPaidAmount(new BigDecimal("100000"));
        installmentRepaymentDetailsDto.setInstallmentUnpaidAmount(new BigDecimal("40000"));
        installmentRepaymentDetailsDto.setLoanAccountNumber("545455454");
        installmentRepaymentDetailsDto.setInstallmentUnpaidAmount(new BigDecimal("4000"));

        List<InstallmentRepaymentDetailsDto.GuarantorRepaymentDetails> guarantorRepaymentsList = new ArrayList<>();

        InstallmentRepaymentDetailsDto.GuarantorRepaymentDetails guarantorRepaymentDetails0 = new InstallmentRepaymentDetailsDto.GuarantorRepaymentDetails();
        guarantorRepaymentDetails0.setCif("300008484");
        guarantorRepaymentDetails0.setPaidAmount(new BigDecimal("40000"));
        guarantorRepaymentsList.add(guarantorRepaymentDetails0);

        InstallmentRepaymentDetailsDto.GuarantorRepaymentDetails guarantorRepaymentDetails1 = new InstallmentRepaymentDetailsDto.GuarantorRepaymentDetails();
        guarantorRepaymentDetails1.setCif("300008484");
        guarantorRepaymentDetails1.setPaidAmount(new BigDecimal("20000"));

        guarantorRepaymentsList.add(guarantorRepaymentDetails1);

        installmentRepaymentDetailsDto.setGuarantorRepayments(guarantorRepaymentsList);
        return installmentRepaymentDetailsDto;
    }

    public static GetInstallmentsDto mockGetInstallmentsDto(Product product) {

        GetInstallmentsDto getInstallmentsDto = new GetInstallmentsDto();
        getInstallmentsDto.setLoanAccountNumber("4564687");
        getInstallmentsDto.setCustomerSavedInterest(BigDecimal.valueOf(10000));
        getInstallmentsDto.setSettlementAmount(new BigDecimal("40000"));
        getInstallmentsDto.setTotalUnpaidLegalCostAmount(new BigDecimal("900000"));
        getInstallmentsDto.setCalculationDateTime(ZonedDateTime.now());
        getInstallmentsDto.setSettlementFullyGrantMonth(5);
        getInstallmentsDto.setCreditProductCode(product.getCode());
        getInstallmentsDto.setRepaymentParticipates(List.of(GetInstallmentsDto.RepaymentParticipate.SELF));
        List<InstallmentDto> repayments = new ArrayList<>();

        InstallmentDto repaymentDto = new InstallmentDto();

        repaymentDto.setRepaymentAmount(new BigDecimal("400000"));
        repaymentDto.setArrears(5L);
        repaymentDto.setRepaymentNumber(5);
        repaymentDto.setExtraPenaltyAmount(new BigDecimal("0"));
        repaymentDto.setUnpaidExtraPenaltyAmount(new BigDecimal("0"));
        repaymentDto.setUnpaidRepaymentAmount(new BigDecimal("0"));
        repaymentDto.setUnpaidPenaltyAmount(new BigDecimal("0"));
        repaymentDto.setPenaltyAmount(new BigDecimal("0"));
        repaymentDto.setGuarantorPaid(true);
        repaymentDto.setStatus(InstallmentDto.Status.PAID);
        repaymentDto.setDueDate(LocalDate.now());
        repaymentDto.setGracedPenaltyAmount(new BigDecimal("0"));
        repaymentDto.setGracedPenaltyAmount(new BigDecimal("0"));
        repaymentDto.setGracedExtraPenaltyAmount(new BigDecimal("0"));

        repayments.add(repaymentDto);

        getInstallmentsDto.setRepayments(repayments);
        return getInstallmentsDto;
    }
}
