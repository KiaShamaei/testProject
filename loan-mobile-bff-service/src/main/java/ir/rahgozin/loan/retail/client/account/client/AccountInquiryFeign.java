package ir.rahgozin.loan.retail.client.account.client;

import ir.rahgozin.loan.retail.client.account.model.AccountInquiryDTO;
import ir.rahgozin.loan.retail.client.account.model.InquiryKeyType;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "accountInquiryClient", url = "${address.accountInquiry}")
public interface AccountInquiryFeign {

    @GetMapping("/api/v1/inquiries")
    AccountInquiryDTO inquiry(@RequestParam("keyType") InquiryKeyType keyType,
                              @RequestParam("keyValue") String keyValue,
                              @RequestParam("components") String components);

}
