package ir.rahgozin.loan.retail.service.guarantee.rejection;

import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import ir.rahgozin.loan.retail.model.dto.LoanGuaranteeDTO;
import ir.rahgozin.loan.retail.model.enumuration.ActionStatusEnum;

import java.util.List;
import java.util.Objects;

public class GuarantorRejectionUtil {

    private GuarantorRejectionUtil() {
    }

    public static boolean isCurrentGuarantorApprovedWithDifferentStatus(List<GuarantorDTO> guarantors, GuarantorDTO currentGuarantor) {
        var haveDifferentStatus = guarantors.stream()
                .anyMatch(guarantor -> !currentGuarantor.getStatus().equals(guarantor.getStatus()));
        return GuarantorDTO.GuarantorStatus.APPROVED.equals(currentGuarantor.getStatus()) && haveDifferentStatus;
    }

    public static boolean hasPlaceholder(GuarantorDTO guarantor) {
        return (ActionStatusEnum.FAILED.equals(guarantor.getInquiryDetail().getBouncedCheque()) ||
                ActionStatusEnum.FAILED.equals(guarantor.getInquiryDetail().getSamat()));
    }

    public static boolean isGuarantorRejected(GuarantorDTO guarantor) {
        var inquiryDetail = guarantor.getInquiryDetail();
        return inquiryDetail != null && (
                Objects.equals(inquiryDetail.getSamat(), ActionStatusEnum.FAILED) ||
                Objects.equals(inquiryDetail.getScore(), ActionStatusEnum.FAILED) ||
                Objects.equals(inquiryDetail.getBlackList(), ActionStatusEnum.FAILED) ||
                Objects.equals(inquiryDetail.getBouncedCheque(), ActionStatusEnum.FAILED));
    }

    public static boolean isCustomerRejected(LoanGuaranteeDTO loanGuaranteeDTO) {
        var inquiryDetail = loanGuaranteeDTO.getBorrower().getInquiryDetail();
        return inquiryDetail != null && (
                Objects.equals(inquiryDetail.getSamat(), ActionStatusEnum.FAILED) ||
                Objects.equals(inquiryDetail.getScore(), ActionStatusEnum.FAILED) ||
                Objects.equals(inquiryDetail.getBlackList(), ActionStatusEnum.FAILED) ||
                Objects.equals(inquiryDetail.getBouncedCheque(), ActionStatusEnum.FAILED));
    }

    public static boolean isBlackListRejectedGuarantor(GuarantorDTO guarantor) {
        var inquiryDetail = guarantor.getInquiryDetail();
        return inquiryDetail != null && Objects.equals(inquiryDetail.getBlackList(), ActionStatusEnum.FAILED);
    }
}
