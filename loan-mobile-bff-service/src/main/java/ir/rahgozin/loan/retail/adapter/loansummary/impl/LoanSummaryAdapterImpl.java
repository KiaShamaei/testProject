package ir.rahgozin.loan.retail.adapter.loansummary.impl;

import com.blubank.commons.types.types.BDateTime;
import com.blubank.commons.types.util.NumberUtil;
import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.retail.adapter.loansummary.LoanSummaryAdapter;
import ir.rahgozin.loan.retail.adapter.loansummary.mapper.LoanSummaryMapper;
import ir.rahgozin.loan.retail.client.loanestablishment.LoanEstablishmentFeignHandler;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.retail.model.dto.ActionButton;
import ir.rahgozin.loan.retail.model.dto.LoanSummaryOverviewDto;
import ir.rahgozin.loan.retail.model.dto.PrimaryLoanSummaryDto;
import ir.rahgozin.loan.retail.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.repository.product.entity.Product;
import ir.rahgozin.loan.retail.service.banneralert.BannerAlertService;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.retail.service.loansummary.LoanSummaryService;
import ir.rahgozin.loan.retail.service.product.ProductService;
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
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Log4j2
@RequiredArgsConstructor
@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoanSummaryAdapterImpl implements LoanSummaryAdapter {
    final LoanSummaryMapper loanSummaryMapper;
    final LoanEstablishmentFeignHandler loanEstablishmentFeignHandler;
    final ImageAssetFactory imageAssetFactory;
    final GlobalAppInfo globalAppInfo;
    final BannerAlertService bannerAlertService;
    final ProtoMapperUtil protoMapperUtil;
    final BFFConfigurationService bffConfigurationService;
    final LoanSummaryService loanSummaryService;
    final ProductService productService;


    @Override
    public Optional<LoanSummary> adaptLoanSummary() {
        boolean canAccessLoanSummaryOverviewData = bffConfigurationService.
            getGeneralConfig(BFFConfigurationEnum.CAN_ACCESS_LOAN_SUMMARY_OVERVIEW_DATA).getBooleanValue();

        if (canAccessLoanSummaryOverviewData) {
            return adaptAccessibleLoanSummary();
        } else {
            return adaptNotAccessibleLoanSummary();
        }
    }

    private Optional<LoanSummary> adaptAccessibleLoanSummary() {
        String cif = SecurityUtils.getCif();
        LoanSummaryOverviewDto loanSummaryOverviewDto = loanEstablishmentFeignHandler.getLoanSummaryOverviewByCif(cif);

        if (Objects.nonNull(loanSummaryOverviewDto) && Objects.nonNull(loanSummaryOverviewDto.getPrimaryLoanSummaryDto()) &&
                loanSummaryOverviewDto.getInProgressLoansCount() > 0) {
            return generateLoanSummary(loanSummaryOverviewDto);
        } else {
            return Optional.empty();
        }
    }

    private Optional<LoanSummary> adaptNotAccessibleLoanSummary() {
        Optional<ActionButton> actionButton = loanSummaryService.generateLoanSummaryActionButton(false, 1,
            Optional.empty());
        return actionButton.map(button ->
            LoanSummary.newBuilder().setActionButton(loanSummaryMapper.toActionButton(button)).build());
    }

    private Optional<LoanSummary> generateLoanSummary(LoanSummaryOverviewDto loanSummaryOverviewDto) {
        List<String> visibleProductCodes = productService.getVisibleInListProductCodes()
                .stream().map(Product::getCode).toList();
        Map<Boolean, List<String>> partitionedProductCodes = loanSummaryOverviewDto.getCreditProductCodes().stream()
                .collect(Collectors.partitioningBy(visibleProductCodes::contains));

        List<String> visibleLoanProductCodes = partitionedProductCodes.get(true);
        int invisibleProductCodesCount = partitionedProductCodes.get(false).size();

        if (!visibleLoanProductCodes.isEmpty()) {
            int inProgressLoansCount = (int) loanSummaryOverviewDto.getInProgressLoansCount();

            if (invisibleProductCodesCount > 0) {
                inProgressLoansCount -= invisibleProductCodesCount;
            }

            Optional<ActionButton> actionButton = loanSummaryService.generateLoanSummaryActionButton(true,
                    inProgressLoansCount, Optional.of(loanSummaryOverviewDto.getPrimaryLoanSummaryDto().getLoanAccountNumber()));
            LoanSummary.Builder loanSummaryBuilder = LoanSummary.newBuilder();
            loanSummaryBuilder.setTitle(String.format(MessageUtil.getMessage(MessageKey.LOAN_SUMMARY_TITLE),
                            NumberUtil.getFarsiNumber(String.valueOf(inProgressLoansCount))))
                    .addAllIcons(getProductIcons(visibleLoanProductCodes))
                    .setLoansCount(inProgressLoansCount)
                    .setActionButton(loanSummaryMapper.toActionButton(actionButton.get()));

            setLoanSummaryAlertAndSubtitle(loanSummaryOverviewDto, loanSummaryBuilder);
            return Optional.of(loanSummaryBuilder.build());
        } else {
            return Optional.empty();
        }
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
