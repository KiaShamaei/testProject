package ir.rahgozin.loan.retail.utils.mockhandler;

import ir.rahgozin.loan.retail.repository.productgraylist.entity.ProductGrayList;
import org.springframework.context.annotation.Profile;

import java.util.List;

@Profile("test")
public class ProductGrayListMockHandler {
    public ProductGrayList mockProductGrayList(List<String> grayList) {
        ProductGrayList productGrayList = new ProductGrayList();
        productGrayList.setId(1L);
        productGrayList.setCif("10001234");
        productGrayList.setProductGrayList(grayList);
        return productGrayList;
    }
}
