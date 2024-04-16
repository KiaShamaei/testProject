package ir.rahgozin.loan.mobilebff.service.banneralert;

import ir.rahgozin.loan.loaninterface.establishment.model.dto.PrimaryLoanSummaryDto;
import ir.rahgozin.loan.mobilebff.model.BannerAlert;

import java.util.Optional;

public interface BannerAlertService {

    Optional<BannerAlert> generateBannerAlert(PrimaryLoanSummaryDto primaryLoanSummaryDto);
}
