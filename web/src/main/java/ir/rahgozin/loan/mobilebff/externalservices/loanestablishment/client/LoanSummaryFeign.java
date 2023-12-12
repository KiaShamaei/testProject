package ir.rahgozin.loan.mobilebff.externalservices.loanestablishment.client;

import ir.rahgozin.loan.loaninterface.establishment.model.dto.LoanSummaryDto;
import ir.rahgozin.loan.loaninterface.establishment.model.dto.LoanSummaryOverviewDto;
import ir.rahgozin.loan.mobilebff.infrastructure.config.SelFeignConfiguration;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(value = "loanSummaryClient", url = "${address.loanSummary}", configuration = SelFeignConfiguration.class)
public interface LoanSummaryFeign {

    @GetMapping("api/v1/loan-summaries")
    List<LoanSummaryDto> filter(@RequestParam(value = "loanAccountNumber", required = false) String loanAccountNumber,
                                @RequestParam(value = "loanApplicationReference", required = false) String loanApplicationReference,
                                @RequestParam(value = "cif", required = false) String cif,
                                @RequestParam(value = "productCode", required = false) List<String> productCodes
    );

    @GetMapping("api/v1/loan-summaries?q=inProgress")
    List<LoanSummaryDto> getInProgress(@RequestParam("cif") String cif);

    @GetMapping("api/v1/loan-summaries?q=archived")
    List<LoanSummaryDto> getArchived(@RequestParam("cif") String cif);

    @GetMapping("api/v1/loan-summaries/overview")
    LoanSummaryOverviewDto getLoanSummaryOverview(@RequestParam("cif") String cif);

}
