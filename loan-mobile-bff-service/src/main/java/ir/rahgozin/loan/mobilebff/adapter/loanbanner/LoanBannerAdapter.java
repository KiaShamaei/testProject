package ir.rahgozin.loan.mobilebff.adapter.loanbanner;

import ir.rahgozin.loan.mobilebff.entity.Banner;
import solutions.saman.bluebank.LoanBanner;

import java.util.List;

public interface LoanBannerAdapter {
    List<LoanBanner> adaptLoanBanners(List<Banner> bannerList);
}
