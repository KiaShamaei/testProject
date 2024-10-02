package ir.rahgozin.loan.retail.service.loansummary.impl;

import ir.rahgozin.loan.retail.infrastructure.constants.GlobalSystemConstant;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.model.dto.ActionButton;
import ir.rahgozin.loan.retail.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.retail.service.loansummary.LoanSummaryService;
import ir.rahgozin.loan.retail.service.loansummary.mapper.LoanSummaryServiceMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Log4j2
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoanSummaryServiceImpl implements LoanSummaryService {
    final LoanSummaryServiceMapper loanSummaryServiceMapper;
    final BFFConfigurationService bffConfigurationService;

    @Override
    public Optional<ActionButton> generateLoanSummaryActionButton(boolean canAccessLoanSummaryOverviewData, long inProgressLoansCount,
                                                                  Optional<String> loanAccountNumber) {
        if (inProgressLoansCount <= 0) {
            return Optional.empty();
        }
        String multipleLoanActionButtonTitle = MessageUtil.getMessage(MessageKey.LOAN_SUMMARY_ACTION_BUTTON_TITLE_FOR_MULTIPLE_LOAN);
        String baseActionUri = GlobalSystemConstant.BASE_ACTION_URI;
        String loanEstablishedActionUri = baseActionUri.concat(bffConfigurationService.getGeneralConfig(BFFConfigurationEnum.LOAN_ESTABLISHED_ACTION_URI).getStringValue());
        String actionButtonUri;
        String actionButtonTitle;

        if (canAccessLoanSummaryOverviewData) {
            String loanDetailActionUri = baseActionUri.concat(bffConfigurationService.getGeneralConfig(BFFConfigurationEnum.LOAN_DETAILS_ACTION_URI).getStringValue());
            String singleLoanActionButtonTitle = MessageUtil.getMessage(MessageKey.LOAN_SUMMARY_ACTION_BUTTON_TITLE_FOR_SINGLE_LOAN);
            actionButtonUri = (inProgressLoansCount == 1) ? String.format(loanDetailActionUri, loanAccountNumber.orElseThrow()) : loanEstablishedActionUri;
            actionButtonTitle = (inProgressLoansCount == 1) ? singleLoanActionButtonTitle : multipleLoanActionButtonTitle;
        } else {
            actionButtonUri = loanEstablishedActionUri;
            actionButtonTitle = multipleLoanActionButtonTitle;
        }

        return Optional.of(loanSummaryServiceMapper.mapActionButton(new ActionButton(), actionButtonTitle, actionButtonUri));
    }
}
