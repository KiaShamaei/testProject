package ir.rahgozin.loan.mobilebff.repository;

import ir.rahgozin.loan.mobilebff.model.entity.ProductConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductConfigRepository extends JpaRepository<ProductConfig, Long> {

    Optional<ProductConfig> findByCode(String code);

}
