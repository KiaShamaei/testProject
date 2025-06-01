package ir.rahgozin.loan.retail.infrastructure.header;

public record ProfileInfo(String accountNumber, String profileId, ProfileType profileType) {
    public enum ProfileType {
        PERSONAL,
        PERSONAL_BUSINESS,
    }
}
