package ir.rahgozin.loan.retail.repository.loyaltycardblacklist;

import ir.rahgozin.loan.retail.repository.loyaltycardblacklist.entity.LoyaltyCardBlackList;
import org.springframework.data.repository.CrudRepository;

public interface LoyaltyCardBlackListRepository extends CrudRepository<LoyaltyCardBlackList, Long> {

    boolean existsByCifAndIsActiveIsTrue(String cif);

}
