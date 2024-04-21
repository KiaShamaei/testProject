package ir.rahgozin.loan.retail.service.product;

import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;

public interface ProductStatusService {

    boolean isWhiteList(ProductStatusDto productStatusDto);
}
