package ir.rahgozin.loan.retail.service.banneralert.impl;

import java.util.List;
import java.util.Optional;

import com.blubank.commons.types.types.BDecimalValue;
import ir.rahgozin.common.dateutils.CurrentDateUtils;
import ir.rahgozin.loan.retail.base.BaseUnitTest;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.StringMapperUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.StringMapperUtilImpl;
import ir.rahgozin.loan.retail.model.BannerAlert;
import ir.rahgozin.loan.retail.model.dto.PrimaryLoanSummaryDto;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.service.banneralert.BannerAlertService;
import ir.rahgozin.loan.retail.utils.mockhandler.LoanSummaryMockHandler;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import solutions.saman.bluebank.LoanAlertLevel;

import static org.junit.jupiter.api.Assertions.*;

@FieldDefaults(level = AccessLevel.PRIVATE)
@SpringJUnitConfig({
        BannerAlertServiceImpl.class,
        StringMapperUtilImpl.class,
        LoanSummaryMockHandler.class,
})
class BannerAlertServiceImplTest extends BaseUnitTest {
    @Autowired
    BannerAlertService bannerAlertService;
    @Autowired
    LoanSummaryMockHandler loanSummaryMockHandler;
    @Autowired
    StringMapperUtil stringMapperUtil;

    @Test
    void givenPrimaryLoanSummaryDto_whenArrearsDaysIsZeroAndNextRepaymentDateIsToday_thenBannerAlertIsEqualInfo() {
        PrimaryLoanSummaryDto primaryLoanSummaryDto = loanSummaryMockHandler.mockPrimaryLoanSummaryDto();

        Optional<BannerAlert> bannerAlert = bannerAlertService.generateBannerAlert(primaryLoanSummaryDto);
        String firstParam = stringMapperUtil.generatePersianOrdinalNumber(primaryLoanSummaryDto.getNextRepaymentNumber());
        String secondParam = StringMapperUtil.formatToLongFormattedDate(primaryLoanSummaryDto.getNextRepaymentDate());
        String expectedMessage = MessageUtil.getMessage(MessageKey.LOAN_ALERT_INFO, List.of(firstParam, secondParam));
        assertTrue(bannerAlert.isPresent());
        assertEquals(LoanAlertLevel.LOAN_ALERT_LEVEL_INFO, bannerAlert.get().getLevel());
        assertEquals(expectedMessage, bannerAlert.get().getMessage());
    }

    @Test
    void givenPrimaryLoanSummaryDto_whenArrearsDaysIsZeroAndNextRepaymentDateIsFourDaysLater_thenBannerAlertIsEqualSuccess() {
        PrimaryLoanSummaryDto primaryLoanSummaryDto = loanSummaryMockHandler.mockPrimaryLoanSummaryDto();
        primaryLoanSummaryDto.setNextRepaymentDate(CurrentDateUtils.getCurrentLocalDate().plusDays(4));
        Optional<BannerAlert> bannerAlert = bannerAlertService.generateBannerAlert(primaryLoanSummaryDto);
        String param = stringMapperUtil.generatePersianOrdinalNumber(primaryLoanSummaryDto.getSettlementFullyGrantMonth());
        String expectedMessage = MessageUtil.getMessage(MessageKey.LOAN_ALERT_SUCCESS, List.of(param));
        assertTrue(bannerAlert.isPresent());
        assertEquals(LoanAlertLevel.LOAN_ALERT_LEVEL_SUCCESS, bannerAlert.get().getLevel());
        assertEquals(expectedMessage, bannerAlert.get().getMessage());
    }

    @Test
    void givenPrimaryLoanSummaryDto_whenArrearsDaysIsNotZeroAndInGracePeriod_thenBannerAlertIsEqualWarning() {
        PrimaryLoanSummaryDto primaryLoanSummaryDto = loanSummaryMockHandler.mockPrimaryLoanSummaryDto();
        primaryLoanSummaryDto.setArrearsDays(5);
        primaryLoanSummaryDto.setInGracePeriod(true);
        primaryLoanSummaryDto.setNextRepaymentDate(CurrentDateUtils.getCurrentLocalDate().minusDays(4));
        Optional<BannerAlert> bannerAlert = bannerAlertService.generateBannerAlert(primaryLoanSummaryDto);
        String arrearsDays = new BDecimalValue(String.valueOf(primaryLoanSummaryDto.getArrearsDays()), LocaleContextHolder.getLocale()).getLocalizedDescription();
        String expectedMessage = MessageUtil.getMessage(MessageKey.OVERDUE_INSTALLMENT_ALERT_MESSAGE, List.of(arrearsDays));
        assertTrue(bannerAlert.isPresent());
        assertEquals(LoanAlertLevel.LOAN_ALERT_LEVEL_WARNING, bannerAlert.get().getLevel());
        assertEquals(expectedMessage, bannerAlert.get().getMessage());
    }

    @Test
    void givenPrimaryLoanSummaryDto_whenArrearsDaysIsNotZeroAndNotInGracePeriod_thenBannerAlertIsEqualDanger() {
        PrimaryLoanSummaryDto primaryLoanSummaryDto = loanSummaryMockHandler.mockPrimaryLoanSummaryDto();
        primaryLoanSummaryDto.setArrearsDays(10);
        primaryLoanSummaryDto.setInGracePeriod(false);
        primaryLoanSummaryDto.setNextRepaymentDate(CurrentDateUtils.getCurrentLocalDate().minusDays(4));
        Optional<BannerAlert> bannerAlert = bannerAlertService.generateBannerAlert(primaryLoanSummaryDto);
        String arrearsDays = new BDecimalValue(String.valueOf(primaryLoanSummaryDto.getArrearsDays()), LocaleContextHolder.getLocale()).getLocalizedDescription();
        String expectedMessage = MessageUtil.getMessage(MessageKey.OVERDUE_INSTALLMENT_ALERT_MESSAGE, List.of(arrearsDays));
        assertTrue(bannerAlert.isPresent());
        assertEquals(LoanAlertLevel.LOAN_ALERT_LEVEL_DANGER, bannerAlert.get().getLevel());
        assertEquals(expectedMessage, bannerAlert.get().getMessage());
    }
}