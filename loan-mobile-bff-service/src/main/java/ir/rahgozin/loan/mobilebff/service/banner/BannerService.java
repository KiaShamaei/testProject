package ir.rahgozin.loan.mobilebff.service.banner;

import ir.rahgozin.loan.mobilebff.model.banner.Banner;

import java.util.List;

public interface BannerService {

    List<Banner> getVisibleBannersBySectionId(Long sectionItemId);

}
