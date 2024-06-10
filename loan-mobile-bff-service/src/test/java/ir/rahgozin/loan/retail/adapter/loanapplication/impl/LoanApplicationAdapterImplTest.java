package ir.rahgozin.loan.retail.adapter.loanapplication.impl;

import ir.rahgozin.common.dateutils.CurrentDateUtils;
import ir.rahgozin.loan.retail.adapter.loanapplication.mapper.LoanApplicationMapperImpl;
import ir.rahgozin.loan.retail.adapter.loanapplication.model.ReInquiryAvailabilityDto;
import ir.rahgozin.loan.retail.base.BaseUnitTest;
import ir.rahgozin.loan.retail.client.account.AccountFeignHandler;
import ir.rahgozin.loan.retail.client.config.ConfigFeignHandler;
import ir.rahgozin.loan.retail.client.loanestablishment.LoanEstablishmentFeignHandler;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.ProtoMathUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtilImpl;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.StringMapperUtilImpl;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.retail.service.product.ProductService;
import ir.rahgozin.loan.retail.utils.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;


@SpringJUnitConfig({
        LoanApplicationMockHandler.class,
        LoanApplicationAdapterImpl.class,
        ProtoMapperUtilImpl.class,
        BFFConfigurationMockHandler.class,
        GetConfigDtoMockHandler.class,
        ImageAssetFactoryMockHandler.class,
        ProductMockHandler.class,
        LoanApplicationMapperImpl.class,
        ProtoMathUtil.class,
        StringMapperUtilImpl.class
})
class LoanApplicationAdapterImplTest extends BaseUnitTest {

    @Autowired
    private LoanApplicationMockHandler loanApplicationMockHandler;
    @Autowired
    private LoanApplicationAdapterImpl loanApplicationAdapter;
    @MockBean
    private AccountFeignHandler accountFeignHandler;
    @MockBean
    private LoanEstablishmentFeignHandler loanEstablishmentFeignHandler;
    @MockBean
    private ConfigFeignHandler configFeignHandler;
    @Autowired
    private GetConfigDtoMockHandler getConfigDtoMockHandler;
    @MockBean
    private GlobalAppInfo globalAppInfo;
    @MockBean
    private BFFConfigurationService bffConfigurationService;
    @MockBean
    private ImageAssetFactory imageAssetFactory;
    @MockBean
    private ProductService productService;
    @Autowired
    private ProtoMathUtil protoMathUtil;

    @BeforeEach
    void setUp() {
        Mockito.when(configFeignHandler.getInquiryCoolDownCuration())
                .thenReturn(getConfigDtoMockHandler.mockInquiryCoolDownCuration());

    }

    @Test
    void givenGetLoanApplicationDto_whenLastInquiryDatePlusCoolDownIsAfterCurrentDate_thenReturnIsNotAvailable() {
        GetLoanApplicationDto loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto().get(0);
        ReInquiryAvailabilityDto inquiryAvailableForYesterday = loanApplicationAdapter.isInquiryAvailable(loanApplicationDto);

        loanApplicationDto.setLastInquiryDate(CurrentDateUtils.getCurrentZonedDateTime().minusMinutes(120));
        ReInquiryAvailabilityDto inquiryAvailableForTwoHoursAgo = loanApplicationAdapter.isInquiryAvailable(loanApplicationDto);

        loanApplicationDto.setLastInquiryDate(CurrentDateUtils.getCurrentZonedDateTime().minusDays(2));
        ReInquiryAvailabilityDto inquiryAvailableForTwoDaysAgo = loanApplicationAdapter.isInquiryAvailable(loanApplicationDto);

        Assertions.assertFalse(inquiryAvailableForYesterday.isAvailable());
        Assertions.assertFalse(inquiryAvailableForTwoHoursAgo.isAvailable());
        Assertions.assertFalse(inquiryAvailableForTwoDaysAgo.isAvailable());
    }

    @Test
    void givenGetLoanApplicationDto_whenLastInquiryDatePlusCoolDownIsBeforeCurrentDate_thenReturnIsAvailable() {
        GetLoanApplicationDto loanApplicationDto = loanApplicationMockHandler.mockGetLoanApplicationDto().get(1);
        ReInquiryAvailabilityDto inquiryAvailableForOneMonthAgo = loanApplicationAdapter.isInquiryAvailable(loanApplicationDto);

        loanApplicationDto.setLastInquiryDate(CurrentDateUtils.getCurrentZonedDateTime().minusDays(4).minusMinutes(30));
        ReInquiryAvailabilityDto inquiryAvailableForMoreThanFourDaysAgo = loanApplicationAdapter.isInquiryAvailable(loanApplicationDto);

        Assertions.assertTrue(inquiryAvailableForOneMonthAgo.isAvailable());
        Assertions.assertTrue(inquiryAvailableForMoreThanFourDaysAgo.isAvailable());
    }
}