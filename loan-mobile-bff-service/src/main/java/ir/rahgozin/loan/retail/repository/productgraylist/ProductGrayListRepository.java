package ir.rahgozin.loan.retail.repository.productgraylist;

import ir.rahgozin.loan.retail.repository.productgraylist.entity.ProductGrayList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductGrayListRepository extends JpaRepository<ProductGrayList, Long> {
    ProductGrayList findAllByCif(String cif);
}
