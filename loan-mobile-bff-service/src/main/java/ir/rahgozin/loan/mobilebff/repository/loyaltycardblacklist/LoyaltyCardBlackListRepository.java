package ir.rahgozin.loan.mobilebff.repository.loyaltycardblacklist;

import ir.rahgozin.loan.mobilebff.repository.loyaltycardblacklist.entity.LoyaltyCardBlackList;
import org.springframework.data.repository.CrudRepository;

public interface LoyaltyCardBlackListRepository extends CrudRepository<LoyaltyCardBlackList, Long> {

    boolean existsByCifAndIsActiveIsTrue(String cif);

}
