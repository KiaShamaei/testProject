package ir.rahgozin.loan.retail.service.loanapplicationinquiry.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.retail.adapter.loanapplication.LoanApplicationAdapter;
import ir.rahgozin.loan.retail.client.loanorigination.LoanOriginationFeignHandler;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.service.loanapplicationinquiry.LoanApplicationInquiryService;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import solutions.saman.bluebank.services.LoanApplicationListArchiveRequest;
import solutions.saman.bluebank.services.LoanApplicationListArchiveResponse;

import java.util.Comparator;
import java.util.List;

@Service
@Log4j2
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LoanApplicationInquiryServiceImpl implements LoanApplicationInquiryService {
    final LoanApplicationAdapter loanApplicationAdapter;
    final LoanOriginationFeignHandler loanOriginationFeignHandler;
    final ProtoMapperUtil protoMapperUtil;

    @Override
    public LoanApplicationListArchiveResponse archiveLoanApplicationInquiry(LoanApplicationListArchiveRequest request) {
        String cif = SecurityUtils.getCif();
        List<GetLoanApplicationDto> archivedLoanApplicationList = loanOriginationFeignHandler.getArchivedLoanApplicationsByCif(cif)
                .stream().filter(getLoanApplicationDto -> getLoanApplicationDto.getLoanApplicationStatus().equals(GetLoanApplicationDto.Status.APPLICATION_CANCELED)
                        || getLoanApplicationDto.getLoanApplicationStatus().equals(GetLoanApplicationDto.Status.APPLICATION_EXPIRED))
                .sorted(Comparator.comparing(GetLoanApplicationDto::getLoanApplicationDate).reversed()).toList();
        LoanApplicationListArchiveResponse.Builder responseBuilder = LoanApplicationListArchiveResponse.newBuilder();
        if (!archivedLoanApplicationList.isEmpty()) {
            archivedLoanApplicationList.forEach(loanApplicationDto -> responseBuilder.addLoans(loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, null)));
        }
        return responseBuilder.setContext(protoMapperUtil.buildResponseContext(request.getContext().getRequestId())).build();
    }
}
