package ir.rahgozin.loan.mobilebff.adapter.loanbanner;

import ir.rahgozin.loan.mobilebff.repository.bffconfiguration.banner.entity.Banner;
import ir.rahgozin.loan.mobilebff.service.sectioninquiry.model.BannerDTO;
import solutions.saman.bluebank.LoanBanner;

import java.util.List;

public interface LoanBannerAdapter {
    List<LoanBanner> adaptLoanBanners(List<Banner> bannerList);

    LoanBanner adaptLoanBanner(BannerDTO bannerDTO);
}
