package ir.rahgozin.loan.mobilebff.service.banner;

import ir.rahgozin.loan.mobilebff.entity.Banner;

import java.util.List;

public interface BannerService {

    List<Banner> getVisibleBannersBySectionId(Long sectionItemId);

}
