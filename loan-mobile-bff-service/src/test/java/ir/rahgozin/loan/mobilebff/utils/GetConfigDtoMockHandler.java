package ir.rahgozin.loan.mobilebff.utils;

import ir.rahgozin.loan.loaninterface.config.model.dto.GetConfigDto;

public class GetConfigDtoMockHandler {
    public GetConfigDto<Boolean> mockGetConfigDto() {
        return new GetConfigDto<>("DIGITAL_SIGN_REQUIRED", false);
    }
}
