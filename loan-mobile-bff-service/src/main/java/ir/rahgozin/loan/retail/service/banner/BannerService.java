package ir.rahgozin.loan.retail.service.banner;

import ir.rahgozin.loan.retail.repository.bffconfiguration.banner.entity.Banner;

import java.util.List;

public interface BannerService {

    List<Banner> getVisibleBannersBySectionId(Long sectionItemId);

}
