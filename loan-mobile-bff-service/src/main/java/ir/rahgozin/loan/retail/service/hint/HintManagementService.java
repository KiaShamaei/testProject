package ir.rahgozin.loan.retail.service.hint;

import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.HintKey;
import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import ir.rahgozin.loan.retail.repository.product.entity.Product;

import java.util.List;

public interface HintManagementService {

    List<Hint> getHintsByProductStateCheckingAndKeysInAndPagesIn(Product product, ProductStatusDto productStatusDto, List<HintKey> keys, List<Hint.Page> pages);

    List<Hint> getHintsByProductStateCheckingAndKeysInAndPagesIn(ProductStatusDto productStatusDto, List<HintKey> keys, List<Hint.Page> pages);

    List<Hint> getHintsByKeysInAndPagesIn(List<HintKey> keys, List<Hint.Page> pages);

    List<Hint> getHintsByKeysInAndDetailPagesIn(List<HintKey> keys, List<Hint.Page> pages);
}
