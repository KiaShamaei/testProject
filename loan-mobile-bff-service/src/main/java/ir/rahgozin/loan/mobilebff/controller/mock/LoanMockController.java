package ir.rahgozin.loan.mobilebff.controller.mock;


import com.google.protobuf.ByteString;
import com.google.rpc.Status;
import ir.rahgozin.loan.mobilebff.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.mobilebff.service.BFFConfigurationService;
import ir.rahgozin.loan.mobilebff.service.SelfFacadeService;
import ir.rahgozin.loan.mobilebff.utils.ImageAssetFactory;
import ir.rahgozin.loan.mobilebff.utils.mapping.ProtoMapperUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import solutions.saman.base.ResponseContext;
import solutions.saman.bluebank.*;
import solutions.saman.bluebank.services.LoanListActiveRequest;
import solutions.saman.bluebank.services.LoanListActiveResponse;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("loan")
@RequiredArgsConstructor
public class LoanMockController {


    private final SelfFacadeService selfFacadeService;
    private final ProtoMapperUtil protoMapperUtil;
    private final ImageAssetFactory imageAssetFactory;
    private final BFFConfigurationService bffConfigurationService;

    @PostMapping("list/active")
    public LoanListActiveResponse mockLoanListActive(LoanListActiveRequest loanListActiveRequest) {
        String productBannerImagePath = bffConfigurationService.getGeneralConfig(BFFConfigurationEnum.PRODUCT_CARD_IMAGE_PATH).getStringValue();
        List<Loan> loans = selfFacadeService.getCustomerLoans().getLoansList().stream()
                .filter(loan -> !loan.getStatus().getRawValue().equals(LoanStatus.LOAN_STATUS_MATURED))
                .map(loan -> {
                    Loan.Builder builder = loan.toBuilder();
                    LoanAmounts.Builder amountBuilder = loan.getAmounts().toBuilder();
                    amountBuilder.setActualRepaymentAmount(protoMapperUtil.mapAmount(BigDecimal.valueOf(12342534)));
                    builder.setAmounts(amountBuilder.build());

                    LoanProduct.Builder productBuilder = builder.getProduct().toBuilder();
                    productBuilder.setName("test product");
                    productBuilder.setIcon(imageAssetFactory.generateLoanProductImage(productBannerImagePath, productBuilder.getId()));
                    builder.setProduct(productBuilder.build());

                    builder.setLoanAlert(LoanAlert.newBuilder().setMessage("test loan alert")
                            .setLevel(LoanAlertLevel.LOAN_ALERT_LEVEL_WARNING)
                            .build());

                    return builder.build();
                })
                .toList();

;

        return LoanListActiveResponse.newBuilder()
                .setContext(buildResponseContext(loanListActiveRequest.getContext().getRequestId()))
                .addAllLoans(loans)
                .build();
    }


    private ResponseContext buildResponseContext(ByteString requestId) {
        ResponseContext.Builder responseContextBuilder = ResponseContext.newBuilder()
                .setCorrelationId(ByteString.copyFrom(UUID.randomUUID().toString(), StandardCharsets.UTF_8));
        if (Optional.ofNullable(requestId).isPresent()) {
            responseContextBuilder.setRequestId(requestId);
        }
        responseContextBuilder.setStatus(Status.newBuilder().setCode(0).build());
        return responseContextBuilder.build();
    }

}
