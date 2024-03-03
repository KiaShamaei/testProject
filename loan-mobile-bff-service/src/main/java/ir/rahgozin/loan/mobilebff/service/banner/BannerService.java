package ir.rahgozin.loan.mobilebff.service.banner;

import ir.rahgozin.loan.mobilebff.repository.bffconfiguration.banner.entity.Banner;

import java.util.List;

public interface BannerService {

    List<Banner> getVisibleBannersBySectionId(Long sectionItemId);

}
