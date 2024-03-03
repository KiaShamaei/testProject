package ir.rahgozin.loan.mobilebff.adapter.loansummary.mapper;

import ir.rahgozin.loan.mobilebff.infrastructure.config.MapstructConfig;
import ir.rahgozin.loan.mobilebff.model.BannerAlert;
import org.mapstruct.Mapper;
import solutions.saman.bluebank.LoanAlert;

@Mapper(config = MapstructConfig.class)
public interface LoanSummaryMapper {

    LoanAlert toLoanAlert(BannerAlert bannerAlert);
}
