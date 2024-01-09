package ir.rahgozin.loan.mobilebff.adapter.loansummary.impl;

import com.blubank.commons.types.util.NumberUtil;
import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.loaninterface.establishment.model.dto.InstallmentSummaryDto;
import ir.rahgozin.loan.loaninterface.establishment.model.dto.LoanSummaryOverviewDto;
import ir.rahgozin.loan.loaninterface.establishment.port.LoanEstablishmentService;
import ir.rahgozin.loan.mobilebff.adapter.loansummary.LoanSummaryAdapter;
import ir.rahgozin.loan.mobilebff.adapter.loansummary.dto.LoanSummaryDto;
import ir.rahgozin.loan.mobilebff.adapter.loansummary.mapper.LoanSummaryMapper;
import ir.rahgozin.loan.mobilebff.model.enumuration.MessageKey;
import ir.rahgozin.loan.mobilebff.utils.GlobalAppInfo;
import ir.rahgozin.loan.mobilebff.utils.ImageAssetFactory;
import ir.rahgozin.loan.mobilebff.utils.MessageUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import solutions.saman.bluebank.LoanAlert;
import solutions.saman.bluebank.LoanAlertLevel;
import solutions.saman.bluebank.LoanSummary;
import solutions.saman.presentation.ImageAsset;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Log4j2
@RequiredArgsConstructor
@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoanSummaryAdapterImpl implements LoanSummaryAdapter {
    final LoanSummaryMapper loanSummaryMapper;
    final LoanEstablishmentService loanEstablishmentService;
    final ImageAssetFactory imageAssetFactory;
    final GlobalAppInfo globalAppInfo;

    @Override
    public Optional<LoanSummary> adaptLoanSummary() {
        String cif = SecurityUtils.getCif();
        LoanSummaryOverviewDto loanSummaryOverviewDto = loanEstablishmentService.getLoanSummaryOverviewByCif(cif);
        if (Objects.nonNull(loanSummaryOverviewDto) && loanSummaryOverviewDto.getInProgressLoansCount() > 0) {
            LoanSummaryDto loanSummaryDto = generateLoanSummaryDto(loanSummaryOverviewDto);
            LoanSummary.Builder loanSummaryBuilder = LoanSummary.newBuilder();
            loanSummaryBuilder
                .setSubtitle(loanSummaryDto.getSubtitle())
                .setTitle(loanSummaryDto.getTitle())
                .addAllIcons(loanSummaryDto.getProductIcons());

            if (Objects.nonNull(loanSummaryDto.getAlertLevel()) && Objects.nonNull(loanSummaryDto.getAlertMessage())) {
                loanSummaryBuilder.setAlert(LoanAlert.newBuilder().setLevel(loanSummaryDto.getAlertLevel())
                    .setMessage(loanSummaryDto.getAlertMessage()).build()).build();
            }
            return Optional.of(loanSummaryBuilder.build());
        }
        return Optional.empty();
    }

    private LoanSummaryDto generateLoanSummaryDto(LoanSummaryOverviewDto loanSummaryOverviewDto) {
        LoanSummaryDto loanSummaryDto = new LoanSummaryDto();
        loanSummaryDto.setTitle(String.format(MessageUtil.getMessage(MessageKey.LOAN_SUMMARY_TITLE),
            NumberUtil.getFarsiNumber(String.valueOf(loanSummaryOverviewDto.getInProgressLoansCount()))));
        loanSummaryDto.setProductIcons(getProductIcons(loanSummaryOverviewDto.getCreditProductCodes()));

        InstallmentSummaryDto installmentSummaryDto = loanSummaryOverviewDto.getInstallmentSummaryDto();
        LoanAlertLevel loanSummaryAlertLevel = null;
        String loanSummaryAlertMessage = null;
        String subtitle;

        if (installmentSummaryDto.getArrearsDays() == 0 && installmentSummaryDto.getRemainingDays() == 0) {
            subtitle = MessageUtil.getMessage(MessageKey.LOAN_SUMMARY_SUBTITLE_FOR_TODAY);
        } else if (installmentSummaryDto.getArrearsDays() > 0) {
            subtitle = String.format(MessageUtil.getMessage(MessageKey.LOAN_SUMMARY_SUBTITLE_FOR_ARREARS),
                NumberUtil.getFarsiNumber(String.valueOf(installmentSummaryDto.getArrearsDays())));
            loanSummaryAlertMessage = NumberUtil.getFarsiNumber(String.valueOf(installmentSummaryDto.getArrearsDays()))
                .concat(MessageUtil.getMessage(MessageKey.LOAN_SUMMARY_ALERT_MESSAGE));
            loanSummaryAlertLevel = installmentSummaryDto.isHasGracePeriod() ? LoanAlertLevel.LOAN_ALERT_LEVEL_WARNING
                : LoanAlertLevel.LOAN_ALERT_LEVEL_DANGER;
        } else {
            subtitle = String.format(MessageUtil.getMessage(MessageKey.LOAN_SUMMARY_SUBTITLE_FOR_REMAINING_DAYS),
                NumberUtil.getFarsiNumber(String.valueOf(installmentSummaryDto.getRemainingDays())));
        }

        loanSummaryMapper.initializeLoanSummaryDto(loanSummaryDto, subtitle, loanSummaryAlertMessage, loanSummaryAlertLevel);
        return loanSummaryDto;
    }

    //    TODO: consider a configuration for limitation number
    private List<ImageAsset> getProductIcons(List<String> creditProductCodes) {
        return creditProductCodes.stream().limit(4)
            .map(creditProductCode -> imageAssetFactory.createImagePath(globalAppInfo
                .getWhiteListProductImagePath().concat(creditProductCode), creditProductCode)).collect(Collectors.toList());
    }
}
