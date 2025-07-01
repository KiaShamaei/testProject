package ir.rahgozin.loan.retail.service.condition.dto;

import ir.rahgozin.loan.retail.client.party.model.CustomerInfoDTO;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
public class CustomerProductDetailDTO {
    String productCode;
    boolean isGrayList;
    boolean isWhiteList;
    boolean isCreditEngineInquiryRequired;
    boolean cancelLoanDisabled;
    boolean isExternalInquiryFailed;
    CustomerInfoDTO borrowerInfo;
    Map<String, CustomerInfoDTO> guarantorsInfo = new HashMap<>(); //cif is key
}
