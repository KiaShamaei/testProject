package ir.rahgozin.loan.retail.utils.mockhandler;

import ir.rahgozin.loan.retail.client.config.model.GetConfigDto;

public class GetConfigDtoMockHandler {
    public GetConfigDto<Boolean> mockGetConfigDto() {
        return new GetConfigDto<>("DIGITAL_SIGN_REQUIRED", false);
    }

    public GetConfigDto<Long> mockInquiryCoolDownCuration() {
        return new GetConfigDto<>("INQUIRY_COOL_DOWN_DURATION_MINUTE", 5760L);//4 days
    }
}
