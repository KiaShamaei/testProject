package ir.rahgozin.loan.mobilebff.service.blacklist.impl;

import ir.rahgozin.loan.mobilebff.repository.loyaltycardblacklist.LoyaltyCardBlackListRepository;
import ir.rahgozin.loan.mobilebff.service.blacklist.LoyaltyCardBlackListService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

@Service
@Log4j2
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoyaltyCardBlackListServiceImpl implements LoyaltyCardBlackListService {

    final LoyaltyCardBlackListRepository loyaltyCardBlackListRepository;

    public boolean checkBlackList(String cif) {
        boolean isExistInBlackList = loyaltyCardBlackListRepository.existsByCifAndIsActiveIsTrue(cif);
        if (isExistInBlackList) {
            log.info("User With Cif:{} Is In Loyalty Card BlackList!!!!!", cif);
        }
        return isExistInBlackList;
    }


}
