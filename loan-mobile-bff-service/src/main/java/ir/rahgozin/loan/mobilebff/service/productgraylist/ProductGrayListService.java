package ir.rahgozin.loan.mobilebff.service.productgraylist;

import ir.rahgozin.loan.mobilebff.entity.ProductGrayList;

public interface ProductGrayListService {
    ProductGrayList findAllByCif(String cif);
}
