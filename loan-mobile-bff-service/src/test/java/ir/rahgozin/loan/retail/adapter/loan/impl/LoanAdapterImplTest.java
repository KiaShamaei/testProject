package ir.rahgozin.loan.retail.adapter.loan.impl;

import com.blubank.commons.types.types.BDateTime;
import ir.rahgozin.common.dateutils.CurrentDateUtils;
import ir.rahgozin.loan.retail.adapter.creditstate.impl.ProductCreditStateAdapterImpl;
import ir.rahgozin.loan.retail.adapter.creditstate.mapper.ProductCreditStateMapperImpl;
import ir.rahgozin.loan.retail.adapter.loan.LoanAdapter;
import ir.rahgozin.loan.retail.adapter.loan.mapper.LoanMapperImpl;
import ir.rahgozin.loan.retail.base.BaseUnitTest;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtilImpl;
import ir.rahgozin.loan.retail.model.dto.LoanSummaryDto;
import ir.rahgozin.loan.retail.model.enumuration.LoanLayoutType;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.repository.hint.HintProfileRepository;
import ir.rahgozin.loan.retail.repository.hint.HintRepository;
import ir.rahgozin.loan.retail.service.banneralert.BannerAlertService;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.retail.service.hint.impl.HintProfileServiceImpl;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapper;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapperImpl;
import ir.rahgozin.loan.retail.service.product.ProductService;
import ir.rahgozin.loan.retail.utils.mockhandler.*;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import solutions.saman.bluebank.Loan;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@FieldDefaults(level = AccessLevel.PRIVATE)
@SpringJUnitConfig({ProductCreditStateAdapterImpl.class,
        ProtoMapperUtilImpl.class,
        ImageAssetFactoryMockHandler.class,
        CreditEngineMockHandler.class,
        ProductCreditStateMapperImpl.class,
        ProductMockHandler.class,
        HintMockHandler.class,
        LoanAdapterImpl.class,
        LoanMapperImpl.class,
        BannerAlertMockHandler.class,
        LoanSummaryMockHandler.class,
        LoanSummaryMockHandler.class,
        BFFConfigurationMockHandler.class,
        HintMapperImpl.class,
        HintProfileServiceImpl.class,
})
class LoanAdapterImplTest extends BaseUnitTest {
    @Autowired
    LoanAdapter loanAdapter;
    @Autowired
    ImageAssetFactoryMockHandler imageAssetFactoryMockHandler;
    @Autowired
    LoanSummaryMockHandler loanSummaryMockHandler;
    @Autowired
    ProtoMapperUtil protoMapperUtil;
    @Autowired
    HintMapper hintMapper;
    @MockBean
    ImageAssetFactory imageAssetFactory;
    @MockBean
    GlobalAppInfo globalAppInfo;
    @MockBean
    ProductService productService;
    @MockBean
    BFFConfigurationService bffConfigurationService;
    @MockBean
    BannerAlertService bannerAlertService;
    @MockBean
    HintProfileRepository hintProfileRepository;
    @MockBean
    HintRepository hintRepository;

    @BeforeEach
    void setUp() {
        when(imageAssetFactory.createImagePath(anyString(), anyString()))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        when(globalAppInfo.getWhiteListProductImagePath())
                .thenReturn("products/white-list/");
        when(globalAppInfo.getGrayListProductImagePath())
                .thenReturn("products/gray-list/");
        when(globalAppInfo.getCreditStateImagePath())
                .thenReturn("credit-state/image/");
    }

    @Test
    void givenLoanSummaryDto_whenLoanIsEstablishedAndHasPartialPaidIsFalse_thenVerifyTheAdaptedEstablishedLoan() {
        LoanSummaryDto loanSummaryDto = loanSummaryMockHandler.mockLoanSummaryDto(LoanSummaryDto.Status.ESTABLISHED);
        Loan loan = loanAdapter.buildEstablishedLoan(loanSummaryDto, LoanLayoutType.REGULAR, false);

        String expectedStatus = String.format(MessageUtil.getMessage(MessageKey.LOAN_SUMMARY_SUBTITLE_FOR_REMAINING_DAYS),
                BDateTime.fromProto(protoMapperUtil.mapDateTime(loanSummaryDto.getPrimaryLoanSummaryDto().getNextRepaymentDate()),
                        LocaleContextHolder.getLocale()).getDateFormatted().getRelativeFullFormatted());

        assertEquals(loanSummaryDto.getLoanAccountNumber(), loan.getAccountId().getRawValue());
        assertEquals(expectedStatus, loan.getStatus().getLocalizedDescription());
        assertEquals(loanSummaryDto.getLoanAccountNumber(), loan.getAccountId().getRawValue());
        assertEquals(loanSummaryDto.getTotalAmount().subtract(loanSummaryDto.getTotalPaidAmount()).toString(), loan.getAmounts().getOutstandingBalance().getValue().getRawValue());
        assertEquals(loanSummaryDto.getTotalPrincipalAmount().toString(), loan.getAmounts().getPrincipalAmount().getValue().getRawValue());
        assertEquals(loanSummaryDto.getTotalAmount().subtract(loanSummaryDto.getTotalPenaltyAmount()).toString(), loan.getAmounts().getMaturityAmount().getValue().getRawValue());
        assertEquals(loanSummaryDto.getTotalPaidAmount().toString(), loan.getAmounts().getRepaidAmount().getValue().getRawValue());
        assertFalse(loan.getDownloadableContract());
    }

    @Test
    void givenLoanSummaryDto_whenLoanIsEstablishedAndHasPartialPaidIsTrue_thenVerifyTheAdaptedEstablishedLoan() {
        LoanSummaryDto loanSummaryDto = loanSummaryMockHandler.mockLoanSummaryDto(LoanSummaryDto.Status.ESTABLISHED);
        loanSummaryDto.setHasPartialPaid(true);
        loanSummaryDto.setTotalLegalCostAmount(BigDecimal.valueOf(4));
        loanSummaryDto.setTotalUnPaidLegalCostAmount(BigDecimal.valueOf(3));
        LocalDate nextRepaymentDate = CurrentDateUtils.getCurrentLocalDate().plusDays(6);
        loanSummaryDto.getPrimaryLoanSummaryDto().setNextRepaymentDate(nextRepaymentDate);
        loanSummaryDto.setNextRepaymentDate(nextRepaymentDate);
        Loan loan = loanAdapter.buildEstablishedLoan(loanSummaryDto, LoanLayoutType.REGULAR, true);

        String expectedStatus = String.format(MessageUtil.getMessage(MessageKey.LOAN_SUMMARY_SUBTITLE_FOR_REMAINING_DAYS),
                BDateTime.fromProto(protoMapperUtil.mapDateTime(loanSummaryDto.getPrimaryLoanSummaryDto().getNextRepaymentDate()),
                        LocaleContextHolder.getLocale()).getDateFormatted().getRelativeFullFormatted());

        assertEquals(loanSummaryDto.getLoanAccountNumber(), loan.getAccountId().getRawValue());
        assertEquals(expectedStatus, loan.getStatus().getLocalizedDescription());
        assertEquals(loanSummaryDto.getLoanAccountNumber(), loan.getAccountId().getRawValue());
        assertEquals(loanSummaryDto.getTotalAmount().subtract(loanSummaryDto.getTotalPaidAmount()).toString(), loan.getAmounts().getOutstandingBalance().getValue().getRawValue());
        assertEquals(loanSummaryDto.getTotalPrincipalAmount().toString(), loan.getAmounts().getPrincipalAmount().getValue().getRawValue());
        assertEquals(loanSummaryDto.getTotalAmount().subtract(loanSummaryDto.getTotalPenaltyAmount()).toString(), loan.getAmounts().getMaturityAmount().getValue().getRawValue());
        assertEquals(loanSummaryDto.getTotalPaidAmount().toString(), loan.getAmounts().getRepaidAmount().getValue().getRawValue());
        assertEquals(loanSummaryDto.getTotalLegalCostAmount().toString(), loan.getExtraAmounts(0).getTotalAmount().getValue().getRawValue());
        assertEquals(loanSummaryDto.getTotalUnPaidLegalCostAmount().toString(), loan.getExtraAmounts(0).getTotalRemainingAmount().getValue().getRawValue());
        assertTrue(loan.getDownloadableContract());
    }

    @Test
    void givenLoanSummaryDto_whenLoanIsSettled_thenVerifyTheAdaptedArchivedLoan() {
        LoanSummaryDto loanSummaryDto = loanSummaryMockHandler.mockLoanSummaryDto(LoanSummaryDto.Status.SETTLED);
        loanSummaryDto.setTotalLegalCostAmount(BigDecimal.valueOf(4));
        loanSummaryDto.setTotalUnPaidLegalCostAmount(BigDecimal.valueOf(3));
        Loan loan = loanAdapter.buildArchivedLoan(loanSummaryDto, LoanLayoutType.REGULAR, false);

        assertEquals(loanSummaryDto.getLoanAccountNumber(), loan.getAccountId().getRawValue());
        assertEquals(MessageUtil.getMessage(MessageKey.LOAN_APPLICATION_SETTLED_STATUS), loan.getStatus().getLocalizedDescription());
        assertEquals(loanSummaryDto.getLoanAccountNumber(), loan.getAccountId().getRawValue());
        assertEquals(loanSummaryDto.getTotalAmount().subtract(loanSummaryDto.getTotalPaidAmount()).toString(), loan.getAmounts().getOutstandingBalance().getValue().getRawValue());
        assertEquals(loanSummaryDto.getTotalPrincipalAmount().toString(), loan.getAmounts().getPrincipalAmount().getValue().getRawValue());
        assertEquals(loanSummaryDto.getTotalAmount().subtract(loanSummaryDto.getTotalPenaltyAmount()).toString(), loan.getAmounts().getMaturityAmount().getValue().getRawValue());
        assertEquals(loanSummaryDto.getTotalPaidAmount().toString(), loan.getAmounts().getRepaidAmount().getValue().getRawValue());
        assertEquals(loanSummaryDto.getTotalLegalCostAmount().toString(), loan.getExtraAmounts(0).getTotalAmount().getValue().getRawValue());
        assertEquals(loanSummaryDto.getTotalUnPaidLegalCostAmount().toString(), loan.getExtraAmounts(0).getTotalRemainingAmount().getValue().getRawValue());
        assertFalse(loan.getDownloadableContract());
    }
}