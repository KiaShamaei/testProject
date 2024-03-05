package ir.rahgozin.loan.mobilebff.service.product;

import ir.rahgozin.loan.mobilebff.model.dto.ProductStatusDto;

public interface ProductStatusService {

    boolean isWhiteList(ProductStatusDto productStatusDto);
}
