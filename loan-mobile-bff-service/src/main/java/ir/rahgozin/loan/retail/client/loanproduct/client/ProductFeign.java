package ir.rahgozin.loan.retail.client.loanproduct.client;

import ir.rahgozin.loan.retail.client.loanproduct.model.ProductBulkDecisionMakerRequest;
import ir.rahgozin.loan.retail.client.loanproduct.model.ProductBulkDecisionMakerResponse;
import ir.rahgozin.loan.retail.infrastructure.config.SelFeignConfiguration;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(value = "loanProductClient", url = "${address.loanProduct}", configuration = SelFeignConfiguration.class)
public interface ProductFeign {

    @PostMapping("api/v1/products/bulk-decision")
    ProductBulkDecisionMakerResponse getBulkDecision(@RequestBody ProductBulkDecisionMakerRequest request);
}
