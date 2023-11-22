package ir.rahgozin.loan.mobilebff.repository;

import ir.rahgozin.loan.mobilebff.entity.ProductGrayList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductGrayListRepository extends JpaRepository<ProductGrayList, Long> {
    ProductGrayList findAllByCif(String cif);
}
