package ir.rahgozin.loan.retail.service.productgraylist;

import ir.rahgozin.loan.retail.repository.productgraylist.entity.ProductGrayList;

public interface ProductGrayListService {
    ProductGrayList findAllByCif(String cif);
}
