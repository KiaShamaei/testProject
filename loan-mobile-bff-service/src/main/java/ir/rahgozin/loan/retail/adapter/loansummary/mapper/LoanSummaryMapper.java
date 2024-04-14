package ir.rahgozin.loan.retail.adapter.loansummary.mapper;

import ir.rahgozin.loan.retail.infrastructure.config.MapstructConfig;
import ir.rahgozin.loan.retail.model.BannerAlert;
import org.mapstruct.Mapper;
import solutions.saman.bluebank.LoanAlert;

@Mapper(config = MapstructConfig.class)
public interface LoanSummaryMapper {

    LoanAlert toLoanAlert(BannerAlert bannerAlert);
}
