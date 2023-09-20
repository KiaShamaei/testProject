package ir.rahgozin.loan.mobilebff.model.banner.repository;

import ir.rahgozin.loan.mobilebff.model.banner.Banner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BannerRepository extends JpaRepository<Banner, Long> {
    @Query(value = "select banner from Banner banner where banner.sectionItem.section.id = :sectionId " +
        " and banner.sectionItem.visible is true order by banner.sectionItem.priority asc")
    List<Banner> findAllByVisibleSectionItem(Long sectionId);

}
