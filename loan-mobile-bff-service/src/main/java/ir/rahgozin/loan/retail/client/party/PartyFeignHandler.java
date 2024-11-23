package ir.rahgozin.loan.retail.client.party;

import ir.rahgozin.loan.retail.client.party.model.CustomerInfoDTO;

public interface PartyFeignHandler {

    CustomerInfoDTO getCustomerInfo(String cif);
}
