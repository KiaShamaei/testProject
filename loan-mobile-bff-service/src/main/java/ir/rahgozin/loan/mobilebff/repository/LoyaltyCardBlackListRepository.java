package ir.rahgozin.loan.mobilebff.repository;

import ir.rahgozin.loan.mobilebff.entity.LoyaltyCardBlackList;
import org.springframework.data.repository.CrudRepository;

public interface LoyaltyCardBlackListRepository extends CrudRepository<LoyaltyCardBlackList, Long> {

    boolean existsByCifAndIsActiveIsTrue(String cif);

}
