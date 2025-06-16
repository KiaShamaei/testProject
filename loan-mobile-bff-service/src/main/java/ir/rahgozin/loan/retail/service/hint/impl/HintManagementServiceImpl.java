package ir.rahgozin.loan.retail.service.hint.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.HintKey;
import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import ir.rahgozin.loan.retail.repository.product.entity.Product;
import ir.rahgozin.loan.retail.service.hint.HintManagementService;
import ir.rahgozin.loan.retail.service.hint.HintProfileService;
import ir.rahgozin.loan.retail.service.product.ProductService;
import ir.rahgozin.loan.retail.service.product.ProductStatusService;
import ir.rahgozin.loan.retail.service.productgraylist.ProductGrayListManagementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@Log4j2
@RequiredArgsConstructor
public class HintManagementServiceImpl implements HintManagementService {
    final ProductGrayListManagementService productGrayListManagementService;
    final ProductStatusService productStatusService;
    final ProductService productService;
    final HintProfileService hintProfileService;

    //    TODO: Consider Specific DTO for product
    @Override
    public List<Hint> getHintsByProductStateCheckingAndKeysInAndPagesIn(Product product, ProductStatusDto productStatusDto, List<HintKey> keys, List<Hint.Page> pages) {
        log.info("get hints for product {} and keys {} in pages {}", product.getCode(), keys, pages);
        List<Hint> hints = productService.getProductHintsByPages(product.getCode(), pages);
        return filterHintsByProductStateCheckingAndKeysIn(hints, product, productStatusDto, keys);
    }

    @Override
    public List<Hint> getHintsByProductStateCheckingAndKeysInAndPagesIn(ProductStatusDto productStatusDto, List<HintKey> keys, List<Hint.Page> pages) {
        log.info("get hints for product status code {} and keys {} in pages {}", productStatusDto.getCode(), keys, pages);
        Product product = productService.getByCode(productStatusDto.getCode());
        List<Hint> hints = productService.getProductHintsByHintProfileIdAndPages(product.getHintProfileId(), pages);
        return filterHintsByProductStateCheckingAndKeysIn(hints, product, productStatusDto, keys);
    }

    @Override
    public List<Hint> getHintsByKeysInAndPagesIn(List<HintKey> keys, List<Hint.Page> pages) {
        return hintProfileService.getHintsByPages(pages)
                .stream().filter(hint -> keys.contains(hint.getKey()))
                .toList();
    }

    @Override
    public List<Hint> getHintsByKeysInAndDetailPagesIn(List<HintKey> keys, List<Hint.Page> pages) {
        return hintProfileService.getHintsByPages(pages)
                .stream().filter(hint -> keys.contains(hint.getKey()))
                .toList();
    }

    private List<Hint> filterHintsByProductStateCheckingAndKeysIn(List<Hint> hints, Product product, ProductStatusDto productStatusDto,
                                                                  List<HintKey> hintKeys) {
        if (hints.isEmpty()) {
            log.info("Hint are empty for productCode: {}", productStatusDto.getCode());
            return Collections.emptyList();
        }

        List<Hint> finalHints = new ArrayList<>();
        String cif = SecurityUtils.getCif();
        List<Hint> filteredHints = hints.stream()
                .filter(hint -> hintKeys.contains(hint.getKey()))
                .toList();

        filteredHints.stream()
                .filter(hint -> Hint.State.GENERAL.equals(hint.getState()))
                .forEach(generalHint -> {
                    log.info("General Hint found for cif: {} and productCode: {}", cif, productStatusDto.getCode());
                    finalHints.add(generalHint);
                });

        if (productGrayListManagementService.isGrayList(product, productStatusDto, cif)) {
            log.info("Setting hints in GrayList State for cif: {} and productCode: {}", cif, productStatusDto.getCode());
            finalHints.addAll(getHintsByState(filteredHints, Hint.State.GRAY_LIST));
        } else if (productStatusService.isWhiteList(productStatusDto)) {
            log.info("Setting hints in WhiteList State for cif: {} and productCode: {}", cif, productStatusDto.getCode());
            finalHints.addAll(getHintsByState(filteredHints, Hint.State.WHITE_LIST));
        }

        return finalHints;
    }

    private List<Hint> getHintsByState(List<Hint> hints, Hint.State state) {
        return hints.stream()
                .filter(hint -> state.equals(hint.getState()))
                .toList();
    }
}
