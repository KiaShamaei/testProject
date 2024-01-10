package ir.rahgozin.loan.mobilebff.service.banneralert;

import ir.rahgozin.loan.loaninterface.establishment.model.dto.InstallmentSummaryDto;
import ir.rahgozin.loan.mobilebff.model.BannerAlert;

public interface BannerAlertService {

    BannerAlert generateBannerAlert(InstallmentSummaryDto installmentSummaryDto);
}
