package ir.rahgozin.loan.mobilebff.service.productgraylist;

import ir.rahgozin.loan.mobilebff.repository.productgraylist.entity.ProductGrayList;

public interface ProductGrayListService {
    ProductGrayList findAllByCif(String cif);
}
