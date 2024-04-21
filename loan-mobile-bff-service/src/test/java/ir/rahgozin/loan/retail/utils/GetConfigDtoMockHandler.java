package ir.rahgozin.loan.retail.utils;

import ir.rahgozin.loan.retail.client.config.model.GetConfigDto;

public class GetConfigDtoMockHandler {
    public GetConfigDto<Boolean> mockGetConfigDto() {
        return new GetConfigDto<>("DIGITAL_SIGN_REQUIRED", false);
    }
}
