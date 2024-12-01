package ir.rahgozin.loan.retail.client.account.model;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AccountInquiryDTO {
    List<Card> cards;

    List<Saving> savings;

    Party party;

    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Party {
        String cif;

        String clientId;

        String mobileNumber;
    }

    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Card {
        String pan;

        String cif;

        String status;

        String savingsAccountNumber;
    }

    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Saving {
        String cif;

        String accountNo;

        String iban;

        String savingsProductShortName;

        String id;

        Status subStatus;

        Status status;
    }

    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Status {
        int id;

        String value;
    }
}

