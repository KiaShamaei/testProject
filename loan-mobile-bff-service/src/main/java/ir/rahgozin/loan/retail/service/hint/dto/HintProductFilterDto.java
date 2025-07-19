package ir.rahgozin.loan.retail.service.hint.dto;

import lombok.*;

@ToString
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class HintProductFilterDto {
    String productCode;

    boolean isGrayList;

    boolean isWhiteList;
}
