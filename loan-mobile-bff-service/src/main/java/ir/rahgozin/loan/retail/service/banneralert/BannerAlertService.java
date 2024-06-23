package ir.rahgozin.loan.retail.service.banneralert;

import ir.rahgozin.loan.retail.model.BannerAlert;
import ir.rahgozin.loan.retail.model.dto.PrimaryLoanSummaryDto;

import java.util.Optional;

public interface BannerAlertService {

    Optional<BannerAlert> generateBannerAlert(PrimaryLoanSummaryDto primaryLoanSummaryDto);
}
