package ir.rahgozin.loan.mobilebff.service.banneralert.impl;

import com.blubank.commons.types.types.BDecimalValue;
import ir.rahgozin.common.dateutils.CurrentDateUtils;
import ir.rahgozin.loan.loaninterface.establishment.model.dto.InstallmentSummaryDto;
import ir.rahgozin.loan.mobilebff.model.BannerAlert;
import ir.rahgozin.loan.mobilebff.model.enumuration.MessageKey;
import ir.rahgozin.loan.mobilebff.service.banneralert.BannerAlertService;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.mapping.StringMapperUtil;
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
    public Optional<BannerAlert> generateBannerAlert(InstallmentSummaryDto installmentSummaryDto) {
        BannerAlert.BannerAlertBuilder bannerAlertBuilder = BannerAlert.builder();
        if (installmentSummaryDto.getArrearsDays() == 0) {
            if (showSuccessBanner(installmentSummaryDto)) {
                return Optional.of(bannerAlertBuilder.message(MessageKey.LOAN_ALERT_SUCCESS)
                    .addParams(stringMapperUtil.generatePersianOrdinalNumber(installmentSummaryDto.getSettlementFullyGrantMonth()))
                    .success());
            } else if (showInfoBanner(installmentSummaryDto.getNextRepaymentDate())) {
                return Optional.of(bannerAlertBuilder.message(MessageKey.LOAN_ALERT_INFO)
                    .addParams(stringMapperUtil.generatePersianOrdinalNumber(installmentSummaryDto.getNextRepaymentNumber()))
                    .addParams(StringMapperUtil.formatToLongFormattedDate(installmentSummaryDto.getNextRepaymentDate()))
                    .info());
            }
        } else {
            if (showWarningBanner(installmentSummaryDto.isInGracePeriod())) {
                return Optional.of(bannerAlertBuilder.message(MessageKey.OVERDUE_INSTALLMENT_ALERT_MESSAGE)
                    .addParams(new BDecimalValue(String.valueOf(installmentSummaryDto.getArrearsDays()), LocaleContextHolder.getLocale()).getLocalizedDescription())
                    .warning());
            } else if (showDangerBanner(installmentSummaryDto.isInGracePeriod())) {
                return Optional.of(bannerAlertBuilder.message(MessageKey.OVERDUE_INSTALLMENT_ALERT_MESSAGE)
                    .addParams(new BDecimalValue(String.valueOf(installmentSummaryDto.getArrearsDays()), LocaleContextHolder.getLocale()).getLocalizedDescription())
                    .danger());
            }
        }
        return Optional.empty();
    }

    private boolean showSuccessBanner(InstallmentSummaryDto installmentSummaryDto) {
        return CurrentDateUtils.getCurrentLocalDate().isBefore(installmentSummaryDto.getNextRepaymentDate().minusDays(3))
            && (installmentSummaryDto.getSettlementFullyGrantMonth() != 0)
            && (installmentSummaryDto.getNextRepaymentNumber() <= installmentSummaryDto.getSettlementFullyGrantMonth());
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
