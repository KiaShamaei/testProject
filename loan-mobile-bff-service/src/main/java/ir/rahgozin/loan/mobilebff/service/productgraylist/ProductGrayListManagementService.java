package ir.rahgozin.loan.mobilebff.service.productgraylist;

import java.util.List;

public interface ProductGrayListManagementService {
    List<String> getGrayListedProductCodesByCif(String cif);
}
