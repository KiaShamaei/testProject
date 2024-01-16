package ir.rahgozin.loan.mobilebff.service.loaninquiry.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.loaninterface.config.model.enumuration.LoanLayoutType;
import ir.rahgozin.loan.loaninterface.establishment.model.dto.LoanSummaryDto;
import ir.rahgozin.loan.loaninterface.establishment.port.LoanEstablishmentService;
import ir.rahgozin.loan.mobilebff.entity.Product;
import ir.rahgozin.loan.mobilebff.service.loaninquiry.LoanInquiryService;
import ir.rahgozin.loan.mobilebff.adapter.loan.LoanAdapter;
import ir.rahgozin.loan.mobilebff.service.product.ProductService;
import ir.rahgozin.loan.mobilebff.utils.mapping.ProtoMapperUtil;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import solutions.saman.bluebank.services.LoanListActiveRequest;
import solutions.saman.bluebank.services.LoanListActiveResponse;
import solutions.saman.bluebank.services.LoanListArchiveRequest;
import solutions.saman.bluebank.services.LoanListArchiveResponse;

import java.util.*;

@Service
@Log4j2
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LoanInquiryServiceImpl implements LoanInquiryService {
    LoanEstablishmentService loanEstablishmentService;
    ProductService productService;
    LoanAdapter loanAdapter;
    ProtoMapperUtil protoMapperUtil;

    @Override
    public LoanListActiveResponse activeLoanInquiry(LoanListActiveRequest request) {
        String cif = SecurityUtils.getCif();
        List<String> visibleProductCodes = productService.getVisibleInListProductCodes().stream().map(Product::getCode).toList();

        List<LoanSummaryDto> loanSummaryDtoList = loanEstablishmentService.getInProgressLoanSummaryByCif(cif).stream()
                .filter(summaryDto -> hasSelfRepaymentParticipate(summaryDto) || visibleProductCodes.contains(summaryDto.getCreditProductCode()))
                .toList();
        LoanListActiveResponse.Builder responseBuilder = LoanListActiveResponse.newBuilder();
        if (!loanSummaryDtoList.isEmpty()) {
            loanSummaryDtoList.forEach(loanSummaryDto -> responseBuilder.addLoans(loanAdapter.buildEstablishedLoan(loanSummaryDto, getLayoutType(loanSummaryDto))));
        }
        return responseBuilder.setContext(protoMapperUtil.buildResponseContext(request.getContext().getRequestId())).build();
    }

    @Override
    public LoanListArchiveResponse archivedLoanInquiry(LoanListArchiveRequest request) {
        String cif = SecurityUtils.getCif();
        List<LoanSummaryDto> archivedLoanSummaryList = loanEstablishmentService.getArchivedLoanSummaryByCif(cif).stream()
                .filter(loanSummaryDto -> Objects.nonNull(loanSummaryDto.getDisburseDate())).toList();
        LoanListArchiveResponse.Builder responseBuilder = LoanListArchiveResponse.newBuilder();
        if (!archivedLoanSummaryList.isEmpty()) {
            List<LoanSummaryDto> sortedArchivedLoanSummaryList = archivedLoanSummaryList.stream().filter(loanSummaryDto -> loanSummaryDto.getStatus()
                    .equals(LoanSummaryDto.Status.SETTLED)).sorted(Comparator.comparing(LoanSummaryDto::getDisburseDate)
                    .reversed()).toList();
            sortedArchivedLoanSummaryList.forEach(loanSummaryDto -> responseBuilder.addLoans(loanAdapter.buildArchivedLoan(loanSummaryDto, getLayoutType(loanSummaryDto))));
        }
        return responseBuilder.setContext(protoMapperUtil.buildResponseContext(request.getContext().getRequestId())).build();
    }

    private LoanLayoutType getLayoutType(LoanSummaryDto summaryDto) {
        return (isNullRepaymentParticipate(summaryDto))
                ? productService.getByCode(summaryDto.getCreditProductCode()).getInstallmentLayoutType()
                : hasSelfRepaymentParticipate(summaryDto)
                ? LoanLayoutType.REGULAR : LoanLayoutType.DELEGATED;
    }

    private boolean isNullRepaymentParticipate(LoanSummaryDto summaryDto) {
        return Objects.isNull(summaryDto.getRepaymentParticipates()) || summaryDto.getRepaymentParticipates().isEmpty();
    }

    private boolean hasSelfRepaymentParticipate(LoanSummaryDto summaryDto) {
        return summaryDto.getRepaymentParticipates().contains(LoanSummaryDto.RepaymentParticipate.SELF);
    }
}
