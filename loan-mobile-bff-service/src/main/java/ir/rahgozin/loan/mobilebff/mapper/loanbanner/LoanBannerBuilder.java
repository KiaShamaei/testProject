package ir.rahgozin.loan.mobilebff.mapper.loanbanner;

import ir.rahgozin.loan.mobilebff.entity.Banner;
import solutions.saman.bluebank.LoanBanner;

import java.util.List;

public interface LoanBannerBuilder {
    List<LoanBanner> buildLoanBanners(List<Banner> bannerList);
}
