package ir.rahgozin.loan.mobilebff.adapter.loansummary.impl;

import com.blubank.commons.types.types.BDateTime;
import com.blubank.commons.types.util.NumberUtil;
import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.loaninterface.establishment.model.dto.LoanSummaryOverviewDto;
import ir.rahgozin.loan.loaninterface.establishment.model.dto.PrimaryLoanSummaryDto;
import ir.rahgozin.loan.loaninterface.establishment.port.LoanEstablishmentService;
import ir.rahgozin.loan.mobilebff.adapter.loansummary.LoanSummaryAdapter;
import ir.rahgozin.loan.mobilebff.adapter.loansummary.mapper.LoanSummaryMapper;
import ir.rahgozin.loan.mobilebff.model.enumuration.MessageKey;
import ir.rahgozin.loan.mobilebff.service.banneralert.BannerAlertService;
import ir.rahgozin.loan.mobilebff.utils.GlobalAppInfo;
import ir.rahgozin.loan.mobilebff.utils.ImageAssetFactory;
import ir.rahgozin.loan.mobilebff.utils.MessageUtil;
import ir.rahgozin.loan.mobilebff.utils.mapping.ProtoMapperUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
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
    final BannerAlertService bannerAlertService;
    final ProtoMapperUtil protoMapperUtil;

    @Override
    public Optional<LoanSummary> adaptLoanSummary() {
        String cif = SecurityUtils.getCif();
        LoanSummaryOverviewDto loanSummaryOverviewDto = loanEstablishmentService.getLoanSummaryOverviewByCif(cif);
        if (Objects.nonNull(loanSummaryOverviewDto) && Objects.nonNull(loanSummaryOverviewDto.getPrimaryLoanSummaryDto()) &&
            loanSummaryOverviewDto.getInProgressLoansCount() > 0) {
            return Optional.of(generateLoanSummary(loanSummaryOverviewDto));
        }
        return Optional.empty();
    }

    private LoanSummary generateLoanSummary(LoanSummaryOverviewDto loanSummaryOverviewDto) {
        LoanSummary.Builder loanSummaryBuilder = LoanSummary.newBuilder();
        loanSummaryBuilder.setTitle(String.format(MessageUtil.getMessage(MessageKey.LOAN_SUMMARY_TITLE), NumberUtil.getFarsiNumber(String.valueOf(loanSummaryOverviewDto.getInProgressLoansCount()))))
            .addAllIcons(getProductIcons(loanSummaryOverviewDto.getCreditProductCodes()));
        setLoanSummaryAlertAndSubtitle(loanSummaryOverviewDto, loanSummaryBuilder);
        return loanSummaryBuilder.build();
    }

    private String generateLoanSummarySubtitle(PrimaryLoanSummaryDto primaryLoanSummaryDto) {
        if (primaryLoanSummaryDto.getArrearsDays() == 0) {
            return String.format(MessageUtil.getMessage(MessageKey.LOAN_SUMMARY_SUBTITLE_FOR_REMAINING_DAYS),
                BDateTime.fromProto(protoMapperUtil.mapDateTime(primaryLoanSummaryDto.getNextRepaymentDate()), LocaleContextHolder.getLocale()).getDateFormatted().getRelativeFullFormatted());
        } else {
            return String.format(MessageUtil.getMessage(MessageKey.LOAN_SUMMARY_SUBTITLE_FOR_ARREARS),
                NumberUtil.getFarsiNumber(String.valueOf(primaryLoanSummaryDto.getArrearsDays())));
        }
    }

    //    TODO: consider a configuration for limitation number
    private List<ImageAsset> getProductIcons(List<String> creditProductCodes) {
        return creditProductCodes.stream().limit(4)
            .map(creditProductCode -> imageAssetFactory.createImagePath(globalAppInfo
                .getWhiteListProductImagePath().concat(creditProductCode), creditProductCode)).collect(Collectors.toList());
    }

    private void setLoanSummaryAlertAndSubtitle(LoanSummaryOverviewDto loanSummaryOverviewDto, LoanSummary.Builder loanSummaryBuilder) {
        if (hasSelfRepaymentParticipate(loanSummaryOverviewDto.getPrimaryLoanSummaryDto().getRepaymentParticipates())) {
            bannerAlertService.generateBannerAlert(loanSummaryOverviewDto.getPrimaryLoanSummaryDto())
                .map(loanSummaryMapper::toLoanAlert)
                .ifPresent(loanSummaryBuilder::setAlert);
            loanSummaryBuilder.setSubtitle(generateLoanSummarySubtitle(loanSummaryOverviewDto.getPrimaryLoanSummaryDto()));
        }
    }

    private boolean hasSelfRepaymentParticipate(List<PrimaryLoanSummaryDto.RepaymentParticipate> repaymentParticipates) {
        return (!CollectionUtils.isEmpty(repaymentParticipates) &&
            repaymentParticipates.contains(PrimaryLoanSummaryDto.RepaymentParticipate.SELF));
    }
}
