package ir.rahgozin.loan.retail.client.party.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CustomerInfoDTO {
    String officeName;

    String firstname;

    Type occupation;

    Type gender;

    boolean isStaff;

    String displayName;

    String externalId;

    boolean active;

    List<String> dateOfBirth;

    ClientClassification clientClassification;

    String mobileNo;

    LegalForm legalForm;

    ClientClassification subStatus;

    String lastname;

    boolean isMinor;

    Type clientType;

    String officeId;

    ClientNonPersonDetails clientNonPersonDetails;

    String accountNo;

    Timeline timeline;

    String id;

    List<String> activationDate;

    LegalForm status;

    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    @JsonIgnoreProperties(ignoreUnknown = true)
    @NoArgsConstructor
    public static class ClientClassification {
        boolean active;

        boolean mandatory;
    }

    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    @JsonIgnoreProperties(ignoreUnknown = true)
    @NoArgsConstructor
    public static class ClientNonPersonDetails {
        ClientClassification citizenship;

        ClientClassification corporateType;

        ClientClassification economySector;

        ClientClassification economySubSector;
    }

    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Type {
        String name;

        boolean active;

        String id;

        boolean mandatory;
    }


    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    @JsonIgnoreProperties(ignoreUnknown = true)
    @NoArgsConstructor
    public static class LegalForm {
        String code;

        String id;

        String value;
    }


    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    @JsonIgnoreProperties(ignoreUnknown = true)
    @NoArgsConstructor
    public static class Timeline {
        String submittedByLastname;

        String submittedByFirstname;

        String submittedByUsername;

        String activatedByUsername;

        String activatedByLastname;

        List<String> activatedOnDate;

        String activatedByFirstname;

        List<String> submittedOnDate;
    }
}
