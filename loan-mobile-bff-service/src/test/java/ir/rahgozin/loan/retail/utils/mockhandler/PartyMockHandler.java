package ir.rahgozin.loan.retail.utils.mockhandler;

import ir.rahgozin.loan.retail.client.party.model.CustomerInfoDTO;
import ir.rahgozin.loan.retail.client.party.model.CustomerInfoDTO.ClientClassification;
import ir.rahgozin.loan.retail.client.party.model.CustomerInfoDTO.LegalForm;
import ir.rahgozin.loan.retail.client.party.model.CustomerInfoDTO.Type;
import org.springframework.context.annotation.Profile;

@Profile("test")
public class PartyMockHandler {
    public static CustomerInfoDTO mockCustomer(String cif) {
        CustomerInfoDTO customerInfoDTO = new CustomerInfoDTO();
        customerInfoDTO.setFirstname("firstname");
        Type gender = new Type();
        gender.setName("man");
        gender.setActive(true);
        gender.setId("33");
        gender.setMandatory(false);
        customerInfoDTO.setGender(gender);
        customerInfoDTO.setStaff(false);
        customerInfoDTO.setDisplayName("firstname lastname");
        customerInfoDTO.setExternalId("");
        customerInfoDTO.setActive(false);
        customerInfoDTO.setMobileNo("09120000000");
        customerInfoDTO.setLegalForm(new LegalForm());
        customerInfoDTO.setSubStatus(new ClientClassification());
        customerInfoDTO.setLastname("lastname");
        customerInfoDTO.setMinor(false);
        customerInfoDTO.setAccountNo(cif);
        return customerInfoDTO;
    }
}
