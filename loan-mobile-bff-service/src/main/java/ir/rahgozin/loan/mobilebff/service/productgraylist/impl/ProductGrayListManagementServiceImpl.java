package ir.rahgozin.loan.mobilebff.service.productgraylist.impl;

import ir.rahgozin.loan.mobilebff.entity.ProductGrayList;
import ir.rahgozin.loan.mobilebff.service.productgraylist.ProductGrayListManagementService;
import ir.rahgozin.loan.mobilebff.service.productgraylist.ProductGrayListService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Log4j2
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductGrayListManagementServiceImpl implements ProductGrayListManagementService {
    final ProductGrayListService productGrayListService;
    @Override
    public List<String> getGrayListedProductCodesByCif(String cif) {
        ProductGrayList productGrayList = productGrayListService.findAllByCif(cif);
        return productGrayList.getProductCodeList();
    }
}
