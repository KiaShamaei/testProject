package ir.rahgozin.loan.mobilebff.controller.loan.rpc;

import ir.rahgozin.loan.mobilebff.service.loaninquiry.LoanInquiryService;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import solutions.saman.bluebank.services.LoanListActiveRequest;
import solutions.saman.bluebank.services.LoanListActiveResponse;

@AllArgsConstructor
@Log4j2
@RestController
@RequestMapping("loan/list")
public class LoanV2Controller {
    private LoanInquiryService loanInquiryService;

    @PostMapping("active")
    public LoanListActiveResponse getAllActiveList(@RequestBody LoanListActiveRequest request) {
        return loanInquiryService.activeLoanInquiry(request);
    }
}
