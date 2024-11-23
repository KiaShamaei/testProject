package ir.rahgozin.loan.retail.client.party;

import ir.rahgozin.loan.retail.client.party.client.PartyClient;
import ir.rahgozin.loan.retail.client.party.model.CustomerInfoDTO;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PartyFeignHandlerImpl implements PartyFeignHandler {
    PartyClient partyClient;

    @Override
    public CustomerInfoDTO getCustomerInfo(String cif) {
        return partyClient.getCustomerInfo(cif);
    }
}
