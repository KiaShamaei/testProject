package ir.rahgozin.loan.mobilebff.service.banneralert.impl;

import com.blubank.commons.types.types.BDecimalValue;
import ir.rahgozin.common.dateutils.CurrentDateUtils;
import ir.rahgozin.loan.loaninterface.establishment.model.dto.PrimaryLoanSummaryDto;
import ir.rahgozin.loan.mobilebff.model.BannerAlert;
import ir.rahgozin.loan.mobilebff.model.enumuration.MessageKey;
import ir.rahgozin.loan.mobilebff.service.banneralert.BannerAlertService;
import ir.rahgozin.loan.mobilebff.utils.mapping.StringMapperUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;

@Service
@Log4j2
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BannerAlertServiceImpl implements BannerAlertService {

    final StringMapperUtil stringMapperUtil;

    @Override
    public Optional<BannerAlert> generateBannerAlert(PrimaryLoanSummaryDto primaryLoanSummaryDto) {
        BannerAlert.BannerAlertBuilder bannerAlertBuilder = BannerAlert.builder();
        if (primaryLoanSummaryDto.getArrearsDays() == 0) {
            if (showSuccessBanner(primaryLoanSummaryDto)) {
                return Optional.of(bannerAlertBuilder.message(MessageKey.LOAN_ALERT_SUCCESS)
                    .addParams(stringMapperUtil.generatePersianOrdinalNumber(primaryLoanSummaryDto.getSettlementFullyGrantMonth()))
                    .success());
            } else if (showInfoBanner(primaryLoanSummaryDto.getNextRepaymentDate())) {
                return Optional.of(bannerAlertBuilder.message(MessageKey.LOAN_ALERT_INFO)
                    .addParams(stringMapperUtil.generatePersianOrdinalNumber(primaryLoanSummaryDto.getNextRepaymentNumber()))
                    .addParams(StringMapperUtil.formatToLongFormattedDate(primaryLoanSummaryDto.getNextRepaymentDate()))
                    .info());
            }
        } else {
            if (showWarningBanner(primaryLoanSummaryDto.isInGracePeriod())) {
                return Optional.of(bannerAlertBuilder.message(MessageKey.OVERDUE_INSTALLMENT_ALERT_MESSAGE)
                    .addParams(new BDecimalValue(String.valueOf(primaryLoanSummaryDto.getArrearsDays()), LocaleContextHolder.getLocale()).getLocalizedDescription())
                    .warning());
            } else if (showDangerBanner(primaryLoanSummaryDto.isInGracePeriod())) {
                return Optional.of(bannerAlertBuilder.message(MessageKey.OVERDUE_INSTALLMENT_ALERT_MESSAGE)
                    .addParams(new BDecimalValue(String.valueOf(primaryLoanSummaryDto.getArrearsDays()), LocaleContextHolder.getLocale()).getLocalizedDescription())
                    .danger());
            }
        }
        return Optional.empty();
    }

    private boolean showSuccessBanner(PrimaryLoanSummaryDto primaryLoanSummaryDto) {
        return CurrentDateUtils.getCurrentLocalDate().isBefore(primaryLoanSummaryDto.getNextRepaymentDate().minusDays(3))
            && (primaryLoanSummaryDto.getSettlementFullyGrantMonth() != 0)
            && (primaryLoanSummaryDto.getNextRepaymentNumber() <= primaryLoanSummaryDto.getSettlementFullyGrantMonth());
    }

    private boolean showInfoBanner(LocalDate nextRepaymentDueDate) {
        return CurrentDateUtils.getCurrentLocalDate().isAfter(nextRepaymentDueDate.minusDays(4))
            && (CurrentDateUtils.getCurrentLocalDate().isBefore(nextRepaymentDueDate)
            || CurrentDateUtils.getCurrentLocalDate().isEqual(nextRepaymentDueDate));
    }

    private boolean showWarningBanner(boolean isInGracePeriod) {
        return isInGracePeriod;
    }

    private boolean showDangerBanner(boolean isInGracePeriod) {
        return !isInGracePeriod;
    }
}
