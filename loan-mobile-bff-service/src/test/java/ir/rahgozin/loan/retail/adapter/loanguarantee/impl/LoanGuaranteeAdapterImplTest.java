package ir.rahgozin.loan.retail.adapter.loanguarantee.impl;

import ir.rahgozin.loan.retail.adapter.loanguarantee.LoanGuaranteeAdapter;
import ir.rahgozin.loan.retail.base.BaseUnitTest;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtilImpl;
import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import ir.rahgozin.loan.retail.model.dto.LoanGuaranteeRequestDTO;
import ir.rahgozin.loan.retail.model.mapper.GuarantorMapperImpl;
import ir.rahgozin.loan.retail.utils.mockhandler.GuaranteeMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.ImageAssetFactoryMockHandler;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import solutions.saman.bluebank.LoanGuarantee;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@FieldDefaults(level = AccessLevel.PRIVATE)
@SpringJUnitConfig({
        LoanGuaranteeAdapterImpl.class,
        ProtoMapperUtilImpl.class,
        GuarantorMapperImpl.class,
})
class LoanGuaranteeAdapterImplTest extends BaseUnitTest {
    @Autowired
    LoanGuaranteeAdapter loanGuaranteeAdapter;
    @MockBean
    ImageAssetFactory imageAssetFactory;
    @MockBean
    GlobalAppInfo globalAppInfo;

    @BeforeEach
    void setUp() {
        when(imageAssetFactory.createImagePath(anyString(), anyString()))
                .thenReturn(ImageAssetFactoryMockHandler.mockImageAsset());
        when(globalAppInfo.getGuaranteeImagePath())
                .thenReturn("/Guarantee");
    }

    @Test
    void givenLoanGuaranteeRequest_whileGuarantorStatusIsWaitingForApprove_thenValidateAdaptedLoanGuarantee() {
        LoanGuaranteeRequestDTO loanGuaranteeRequestDTO = GuaranteeMockHandler.mockLoanGuaranteeRequestList(GuarantorDTO.GuarantorStatus.WAITING_FOR_APPROVE).get(0);

        LoanGuarantee adaptedLoanGuarantee = loanGuaranteeAdapter.adaptLoanGuaranteeRequest(loanGuaranteeRequestDTO);

        assertEquals(loanGuaranteeRequestDTO.getGuaranteeId(), adaptedLoanGuarantee.getGuaranteeId());
        assertEquals(loanGuaranteeRequestDTO.getLoanAmount().toString(), adaptedLoanGuarantee.getLoanAmount().getValue().getRawValue());
    }
}