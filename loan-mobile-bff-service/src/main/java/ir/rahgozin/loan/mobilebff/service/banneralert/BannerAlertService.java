package ir.rahgozin.loan.mobilebff.service.banneralert;

import ir.rahgozin.loan.mobilebff.model.BannerAlert;
import ir.rahgozin.loan.mobilebff.model.dto.InstallmentSummaryDto;

import java.util.Optional;

public interface BannerAlertService {

    Optional<BannerAlert> generateBannerAlert(InstallmentSummaryDto installmentSummaryDto);
}
