package ir.rahgozin.loan.mobilebff.service.product.impl;

import ir.rahgozin.loan.common.utils.BigDecimalUtils;
import ir.rahgozin.loan.loaninterface.onboarding.dto.ProductStatusDto;
import ir.rahgozin.loan.loaninterface.onboarding.enumeration.ProductAvailabilityStatus;
import ir.rahgozin.loan.mobilebff.service.product.ProductStatusService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;


@Service
@Log4j2
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductStatusServiceImpl implements ProductStatusService {
    @Override
    public boolean isWhiteList(ProductStatusDto productStatusDto) {
        return productStatusDto.getProductStatus() != ProductAvailabilityStatus.NOT_AVAILABLE
            && BigDecimalUtils.isGreaterThan(productStatusDto.getMaxAmount(), BigDecimal.ZERO);
    }
}
