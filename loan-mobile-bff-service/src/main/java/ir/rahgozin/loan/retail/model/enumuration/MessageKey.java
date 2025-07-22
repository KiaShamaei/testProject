package ir.rahgozin.loan.retail.model.enumuration;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum MessageKey {
    //currency
    IRAN_CURRENCY_WITH_SPACE("iran.currency.with.space"),

    // whatif
    LOAN_WHATIF_PRODUCT_LAST_REPAYMENT("loan.whatif.product.last.repayment"),
    LOAN_WHATIF_PRODUCT_MULTIPLE_REPAYMENT("loan.whatif.product.multiple.repayment"),
    LOAN_WHATIF_PRODUCT_SINGLE_REPAYMENT("loan.whatif.product.single.repayment"),
    LOAN_WHATIF_PRODUCT_DESCRIPTION("loan.whatif.product.description"),
    LOAN_WITHOUT_PLACEHOLDERS_HINTS("loan.without.placeholders.hints"),
    LOAN_WHATIF_HINT_BEFORE_INTEREST_GRANT_MONTH("loan.whatif.hint.before.interest.grant.month"),
    LOAN_WHATIF_HINT_AFTER_INTEREST_GRANT_MONTH("loan.whatif.hint.after.interest.grant.month"),
    LOAN_WHATIF_FEE_HINT("loan.whatif.fee.hint"),

    // contract
    LOAN_AUTO_REPAYMENT_CONTRACT_NUMBER_ALERT("loan.autopayment.contract.number.alert"),
    LOAN_CONTRACT_CONTENT_TYPE_ALERT("loan.contract.contenttype.alert"),
    LOAN_CONTRACT_NO_SUCH_CONTENT_TYPE("loan.contract.no.such.contenttype"),
    LOAN_GREETING_WORD("loan.greeting.word"),

    // loan application
    LOAN_APPLICATION_NOT_FOUND("loan.application.notfound"),
    LOAN_APPLICATION_CANCEL_ALERT("loan.application.cancel.alert"),
    LOAN_APPLICATION_STATUS_WAITING_FOR_INQUIRY("loan.application.status.waiting.for.inquiry"),
    LOAN_APPLICATION_INQUIRY_WAITING("loan.application.inquiry.waiting"),
    LOAN_APPLICATION_SETTLED_STATUS("loan.application.status.settled"),
    LOAN_APPLICATION_EXPIRED_ALERT("loan.application.expired.alert"),
    LOAN_APPLICATION_STATUS_APPLICATION_EXPIRED("loan.application.status.application.expired"),
    LOAN_APPLICATION_STATUS_APPLICATION_CANCELED("loan.application.status.application.canceled"),
    LOAN_APPLICATION_STATUS_WAITING_FOR_SIGN("loan.application.status.waiting.for.sign"),
    LOAN_APPLICATION_STATUS_INQUIRY_REJECTED("loan.application.status.inquiry.rejected"),
    LOAN_APPLICATION_INQUIRY_REJECTED_NO_RETRY("loan.application.inquiry.result.message.INQUIRY_REJECTED.false"),
    LOAN_APPLICATION_INQUIRY_REJECTED_RETRY("loan.application.inquiry.result.message.INQUIRY_REJECTED.true"),
    LOAN_APPLICATION_INQUIRY_EXPIRED("loan.application.inquiry.expired"),
    LOAN_APPLICATION_INQUIRY_EXPIRED_MESSAGE("loan.application.inquiry.result.message.INQUIRY_EXPIRED"),
    LOAN_APPLICATION_ESTABLISHED("loan.application.status.established"),
    LOAN_APPLICATION_STATUS_WAITING_FOR_ESTABLISH_MESSAGE("loan.application.disbursement.waiting"),
    LOAN_APPLICATION_STATUS_WAITING_FOR_ESTABLISH("loan.application.status.waiting.for.established"),
    LOAN_APPLICATION_WHAT_IS_CREDIT_SCORE_ACTION_BUTTON_TITLE("loan.application.what.is.credit.score.action.button.title"),
    LOAN_APPLICATION_STATUS_WAITING_FOR_ADD_GUARANTOR("loan.application.status.waiting.for.add.guarantor"),
    LOAN_APPLICATION_STATUS_WAITING_FOR_GUARANTOR_APPROVE("loan.application.status.waiting.for.guarantor.approve"),
    LOAN_APPLICATION_WAITING_FOR_GUARANTOR_APPROVE("loan.application.waiting.for.guarantor.approve"),

    LOAN_APPLICATION_GUARANTOR_INQUIRY_REJECTED_SAMAT("loan.application.guarantor.inquiry.rejected.samat"),
    LOAN_APPLICATION_GUARANTOR_INQUIRY_REJECTED_BOUNCE_CHEQUE("loan.application.guarantor.inquiry.rejected.bounce.cheque"),

    LOAN_APPLICATION_BORROWER_INQUIRY_REJECTED_SCORE("loan.application.borrower.inquiry.rejected.score"),
    LOAN_APPLICATION_BORROWER_INQUIRY_REJECTED_SAMAT("loan.application.borrower.inquiry.rejected.samat"),
    LOAN_APPLICATION_BORROWER_INQUIRY_REJECTED_BOUNCE_CHEQUE("loan.application.borrower.inquiry.rejected.bounce.cheque"),
    LOAN_APPLICATION_BORROWER_INQUIRY_REJECTED_BLU_BLACK("loan.application.borrower.inquiry.rejected.blu.black"),

    // *** redesign
    PRIMARY_PRODUCT_REQUIRED_UPDATE("primary.product.required.update"),
    LOAN_SUMMARY_TITLE("loan.summary.title"),
    LOAN_SUMMARY_ACTION_BUTTON_TITLE_FOR_SINGLE_LOAN("loan.summary.action.button.title.for.single.loan"),
    LOAN_SUMMARY_ACTION_BUTTON_TITLE_FOR_MULTIPLE_LOAN("loan.summary.action.button.title.for.multiple.loan"),
    LOAN_SUMMARY_SUBTITLE_FOR_ARREARS("loan.summary.subtitle.for.arrears"),
    LOAN_SUMMARY_SUBTITLE_FOR_REMAINING_DAYS("loan.summary.subtitle.for.remaining.days"),
    OVERDUE_INSTALLMENT_ALERT_MESSAGE("overdue.installment.alert.message"),
    PRIMARY_LOAN_APPLICATION_STATUS_WAITING_FOR_ESTABLISH("primary.loan.application.status.waiting.for.establish"),
    PRIMARY_LOAN_APPLICATION_STATUS_WAITING_FOR_SIGN_V2("primary.loan.application.status.waiting.for.sign.v2"),
    PRIMARY_LOAN_APPLICATION_STATUS_WAITING_FOR_INQUIRY_V2("primary.loan.application.status.waiting.for.inquiry.v2"),
    PRIMARY_LOAN_APPLICATION_STATUS_INQUIRY_REJECTED_V2("primary.loan.application.status.inquiry.rejected.v2"),
    PRIMARY_LOAN_APPLICATION_STATUS_INQUIRY_EXPIRED_V2("primary.loan.application.status.inquiry.expired.v2"),
    PRIMARY_LOAN_APPLICATION_STATUS_EXPIRED_V2("primary.loan.application.status.expired.v2"),
    PRIMARY_LOAN_APPLICATION_STATUS_CANCELED_V2("primary.loan.application.status.canceled.v2"),
    PRIMARY_LOAN_APPLICATION_ESTABLISHED_V2("primary.loan.application.status.established.v2"),
    SECONDARY_PRODUCT_REQUIRED_UPDATE("secondary.product.required.update"),
    SECONDARY_LOAN_APPLICATION_STATUS_WAITING_FOR_ESTABLISH("secondary.loan.application.status.waiting.for.establish"),
    SECONDARY_LOAN_APPLICATION_STATUS_WAITING_FOR_SIGN_V2("secondary.loan.application.status.waiting.for.sign.v2"),
    SECONDARY_LOAN_APPLICATION_STATUS_WAITING_FOR_INQUIRY_V2("secondary.loan.application.status.waiting.for.inquiry.v2"),
    SECONDARY_LOAN_APPLICATION_STATUS_INQUIRY_REJECTED_V2("secondary.loan.application.status.inquiry.rejected.v2"),
    SECONDARY_LOAN_APPLICATION_STATUS_INQUIRY_EXPIRED_V2("secondary.loan.application.status.inquiry.expired.v2"),
    SECONDARY_LOAN_APPLICATION_STATUS_EXPIRED_V2("secondary.loan.application.status.expired.v2"),
    SECONDARY_LOAN_APPLICATION_STATUS_CANCELED_V2("secondary.loan.application.status.canceled.v2"),
    SECONDARY_LOAN_APPLICATION_ESTABLISHED_V2("secondary.loan.application.status.established.v2"),
    ARCHIVED_LOAN_APPLICATION_STATUS_CANCELED("archived.loan.application.status.canceled"),
    ARCHIVED_LOAN_APPLICATION_STATUS_EXPIRED("archived.loan.application.status.expired"),
    // *** redesign


    LOAN_APPLICATION_SAMAT_INQUIRY_FAILED("loan.application.samat.inquiry.failed.message"),
    LOAN_APPLICATION_BOUNCED_CHEQUE_INQUIRY_FAILED("loan.application.bounced.cheque.inquiry.failed.message"),
    LOAN_APPLICATION_SCORING_FAILED("loan.application.scoring.inquiry.failed.message"),
    LOAN_APPLICATION_MAIN_INQUIRY_FAILED("loan.application.main.inquiry.failed.message"),
    LOAN_APPLICATION_BLU_BLACKLIST_FAILED("loan.application.blu.blacklist.inquiry.failed.message"),


    // loan
    LONA_ACCOUNT_NUMBER_NOT_FOUND("loan.accountnumber.notfound"),
    LOAN_STATUS_MANUAL_REPAYMENT("loan.status.manual.repayment"),
    LOAN_STATUS_AUTOMATIC_REPAYMENT("loan.status.automatic.repayment"),
    LOAN_STATUS_DUE_DATE_HAS_ARRIVED("loan.status.due.date.has.arrived"),
    LOAN_STATUS_ARREARS_STAGE("loan.status.arrears.stage"),
    LOAN_WHATIF_PRODUCT_WORD("loan.whatif.product.word"),
    LOAN_SIGN_DATE_WORD("loan.sign.date.word"),
    LOAN_CARD_IS_DISABLE("loan.card.is.disable"),
    LOAN_UNCHANGEABLE_AUTOMATIC_REPAYMENT("loan.unchangeable.automatic.repayment"),
    LOAN_UNCHANGEABLE_MANUAL_REPAYMENT("loan.unchangeable.manual.repayment"),
    LOAN_AUTO_REPAYMENT_PROFILE_INTERVAL_TEXT("loan.auto.repayment.profile.interval.text"),


    //loan alert banner
    NUMBER_ONE_PERSIAN_ORDINAL("number.one.persian.ordinal"),
    NUMBER_THREE_PERSIAN_ORDINAL("number.three.persian.ordinal"),
    PERSIAN_ORDINAL_SUFFIX_FOR_NUMBERS_THAN_ONE("persian.ordinal.suffix.for.numbers.than.one"),
    LOAN_ALERT_SUCCESS("loan.alert.success"),
    LOAN_ALERT_INFO("loan.alert.info"),
    LOAN_ALERT_WARNING("loan.alert.warning"),
    LOAN_ALERT_DANGER("loan.alert.danger"),
    LOAN_EXTRA_AMOUNT_TITLE("loan.extra.amount.title"),
    LOAN_EXTRA_AMOUNT_SUB_TITLE("loan.extra.amount.sub.title"),

    //badge text
    CONDITION_CREDIT_STATE_BADGE_ACTIVE("condition.credit.state.badge.active"),
    CONDITION_CREDIT_STATE_BADGE_INACTIVE("condition.credit.state.badge.inactive"),
    CONDITION_CREDIT_STATE_BADGE_WAITING_FOR_ACTIVATION("condition.credit.state.badge.waiting_for_activation"),

    //guarantor
    BORROWER_WORD("borrower.word"),
    BORROWER_STATUS_WAITING_FOR_SIGN("borrower.waiting.for.sign"),
    BORROWER_STATUS_SIGNED("borrower.signed"),
    BORROWER_STATUS_WAITING_FOR_INQUIRY("borrower.waiting.for.inquiry"),
    BORROWER_STATUS_INQUIRY_ACCEPTED("borrower.inquiry.accepted"),
    BORROWER_STATUS_INQUIRY_REJECTED("borrower.inquiry.rejected"),
    BORROWER_STATUS_INQUIRY_EXPIRED("borrower.inquiry.expired"),
    BORROWER_STATUS_WAITING_FOR_ESTABLISH("borrower.waiting.for.establish"),

    //guarantor,
    GUARANTOR_WORD("guarantor.word"),
    GUARANTOR_WAITING_FOR_APPROVE_STATUS("guarantor.status.waiting.for.approve"),
    GUARANTOR_NOT_APPROVED_STATUS("guarantor.status.not.approved"),
    GUARANTOR_APPROVED_STATUS("guarantor.status.approved"),
    GUARANTOR_REPAYMENT_TITLE("guarantor.repayment.title"),
    GUARANTOR_INSTALLMENT_DETAIL_BUTTON_TITLE("guarantor.installment.detail.button.title"),
    //Guarantor Inquiry Statuses
    GUARANTOR_WAITING_FOR_INQUIRY_STATUS("guarantor.waiting.for.inquiry.status"),
    GUARANTOR_INQUIRY_ACCEPTED_STATUS("guarantor.inquiry.accepted.status"),
    GUARANTOR_INQUIRY_REJECTED_STATUS("guarantor.inquiry.rejected.status"),
    GUARANTOR_INQUIRY_EXPIRED_STATUS("guarantor.inquiry.expired.status"),
    GUARANTOR_STATUS_WAITING_FOR_SIGN("guarantor.waiting.for.sign"),
    GUARANTOR_SIGNED("guarantor.signed"),
    GUARANTOR_WAITING_FOR_CUSTOMER_SIGN("guarantor.waiting.for.customer.sign"),

    //guarantor index
    FIRST_GUARANTOR("guarantors.index.persian.word.0"),
    SECOND_GUARANTOR("guarantors.index.persian.word.1"),
    THIRD_GUARANTOR("guarantors.index.persian.word.2"),
    // section
    LOAN_GUARANTEE_DESCRIPTION("loan.guarantor.description"),

    //guarantee
    //// detail
    LOAN_APPLICATION_DETAILS_GUARANTEE_LOAN_AMOUNT("loan.application.details.guarantee.loan.amount"),
    LOAN_APPLICATION_DETAILS_GUARANTEE_BORROWER_FULL_NAME("loan.application.details.guarantee.borrower.full.name"),
    LOAN_APPLICATION_DETAILS_GUARANTEE_REJECTED_DATE("loan.application.details.guarantee.rejected.date"),
    LOAN_APPLICATION_DETAILS_GUARANTEE_CANCEL_DATE("loan.application.details.guarantee.cancel.date"),
    LOAN_APPLICATION_DETAILS_GUARANTEE_TITLE("loan.application.details.guarantee.title"),
    LOAN_APPLICATION_SUMMARY_DETAILS_GUARANTEE_TITLE("loan.details.guarantee.title"),


    // guarantor deLinked
    LOAN_APPLICATION_DETAILS_GUARANTEE_SETTLED_DATE("loan.application.details.guarantee.settled.date");

    final String key;

}