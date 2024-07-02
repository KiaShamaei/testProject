package ir.rahgozin.loan.retail.service.loansummary.impl;

import ir.rahgozin.loan.retail.base.BaseUnitTest;
import ir.rahgozin.loan.retail.infrastructure.constants.GlobalSystemConstant;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.model.dto.ActionButton;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.service.loansummary.mapper.LoanSummaryServiceMapperImpl;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;


@FieldDefaults(level = AccessLevel.PRIVATE)
@SpringJUnitConfig({
        LoanSummaryServiceImpl.class,
        LoanSummaryServiceMapperImpl.class
})
class LoanSummaryServiceImplTest extends BaseUnitTest {
    @Autowired
    LoanSummaryServiceImpl loanSummaryService;

    @Test
    void givenCanAccessibleAndProgressLoans_whenCanAccessibleIsTrueAndZeroInProgressLoans_thenReturnEmptyActionButton() {

        Optional<ActionButton> actionButton = loanSummaryService.generateLoanSummaryActionButton(
                true, 0, Optional.of("TEST_LOAN_ACCOUNT_NO"));

        assertFalse(actionButton.isPresent());
    }

    @Test
    void givenCanAccessibleAndProgressLoans_whenCanAccessibleIsTrueAndOneInProgressLoans_thenReturnNotEmptyActionButton() {

        Optional<ActionButton> actionButton = loanSummaryService.generateLoanSummaryActionButton(
                true, 1, Optional.of("TEST_LOAN_ACCOUNT_NO"));

        assertTrue(actionButton.isPresent());
    }

    @Test
    void givenCanAccessibleAndProgressLoans_whenCanAccessibleIsTrueAndOneInProgressLoans_thenReturnTheCorrectAbsolutUriAndTitle() {

        Optional<String> loanAccountNumber = Optional.of("TEST_LOAN_ACCOUNT_NO");
        Optional<ActionButton> actionButton = loanSummaryService.generateLoanSummaryActionButton(
                true, 1, loanAccountNumber);

        String baseActionUri = GlobalSystemConstant.BASE_ACTION_URI;
        String loanDetailActionUri = baseActionUri.concat(GlobalSystemConstant.LOAN_DETAIL_ACTION_URI);
        String singleLoanActionButtonTitle = MessageUtil.getMessage(MessageKey.LOAN_SUMMARY_ACTION_BUTTON_TITLE_FOR_SINGLE_LOAN);

        assertTrue(actionButton.isPresent());
        assertEquals(actionButton.get().getAbsoluteAddress(), String.format(loanDetailActionUri, loanAccountNumber.orElseThrow()));
        assertEquals(actionButton.get().getTitle(), singleLoanActionButtonTitle);
    }

    @ParameterizedTest
    @CsvSource({
            "1, false",
            "2, false",
            "2, true",
    })
    void givenCanAccessibleAndProgressLoans_whenCanAccessibleAndInProgressLoansAreDifferent_thenReturnTheCorrectAbsolutUriAndTitle(int inProgressLoanCount, boolean canAccess) {

        Optional<String> loanAccountNumber = Optional.of("TEST_LOAN_ACCOUNT_NO");
        Optional<ActionButton> actionButton = loanSummaryService.generateLoanSummaryActionButton(
                canAccess, inProgressLoanCount, loanAccountNumber);

        String baseActionUri = GlobalSystemConstant.BASE_ACTION_URI;
        String loanEstablishedActionUri = baseActionUri.concat(GlobalSystemConstant.LOAN_ESTABLISHED_ACTION_URI);
        String multipleLoanActionButtonTitle = MessageUtil.getMessage(MessageKey.LOAN_SUMMARY_ACTION_BUTTON_TITLE_FOR_MULTIPLE_LOAN);

        assertTrue(actionButton.isPresent());
        assertEquals(actionButton.get().getAbsoluteAddress(), loanEstablishedActionUri);
        assertEquals(actionButton.get().getTitle(), multipleLoanActionButtonTitle);
    }

    @Test
    void givenCanAccessibleAndProgressLoans_whenCanAccessibleIsTrueAndOneInProgressLoans_thenReturnTheWrongAbsolutUriAndTitle() {

        Optional<String> loanAccountNumber = Optional.of("TEST_LOAN_ACCOUNT_NO");
        Optional<ActionButton> actionButton = loanSummaryService.generateLoanSummaryActionButton(
                true, 1, loanAccountNumber);

        String baseActionUri = GlobalSystemConstant.BASE_ACTION_URI;
        String loanEstablishedActionUri = baseActionUri.concat(GlobalSystemConstant.LOAN_ESTABLISHED_ACTION_URI);
        String multipleLoanActionButtonTitle = MessageUtil.getMessage(MessageKey.LOAN_SUMMARY_ACTION_BUTTON_TITLE_FOR_MULTIPLE_LOAN);

        assertTrue(actionButton.isPresent());
        assertNotEquals(actionButton.get().getAbsoluteAddress(), loanEstablishedActionUri);
        assertNotEquals(actionButton.get().getTitle(), multipleLoanActionButtonTitle);
    }
}
