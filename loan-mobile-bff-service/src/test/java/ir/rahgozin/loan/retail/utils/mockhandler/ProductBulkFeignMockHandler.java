package ir.rahgozin.loan.retail.utils.mockhandler;

import java.math.BigDecimal;

import ir.rahgozin.loan.retail.client.loanproduct.model.DecisionParam;
import ir.rahgozin.loan.retail.client.loanproduct.model.DecisionResultDto;
import ir.rahgozin.loan.retail.client.loanproduct.model.ProductBulkDecisionMakerResponse;
import org.springframework.context.annotation.Profile;

import java.util.ArrayList;
import java.util.List;

@Profile("test")
public class ProductBulkFeignMockHandler {

    public static ProductBulkDecisionMakerResponse mockBulkGetDecision(List<DecisionParam> decisionParams) {
        ProductBulkDecisionMakerResponse productBulkDecisionMakerResponse = new ProductBulkDecisionMakerResponse();
        productBulkDecisionMakerResponse.setProductCode("10");
        ArrayList<DecisionResultDto> decisionList = new ArrayList<>();

        decisionParams.forEach(decisionParam -> {
            DecisionResultDto decisionResultDto1 = DecisionResultDto.builder()
                    .loanTerm(decisionParam.getLoanTerm())
                    .principalAmount(decisionParam.getLoanPrincipalAmount())
                    .interestRate(new BigDecimal("2"))
                    .chargeAmount(new BigDecimal("3"))
                    .build();
            decisionList.add(decisionResultDto1);
        });

        productBulkDecisionMakerResponse.setDecisionList(decisionList);
        return productBulkDecisionMakerResponse;
    }
}
