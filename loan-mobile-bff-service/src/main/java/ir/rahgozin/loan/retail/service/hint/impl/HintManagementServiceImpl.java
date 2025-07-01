package ir.rahgozin.loan.retail.service.hint.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.retail.model.enumuration.HintKey;
import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import ir.rahgozin.loan.retail.service.hint.HintManagementService;
import ir.rahgozin.loan.retail.service.hint.HintProfileService;
import ir.rahgozin.loan.retail.service.hint.dto.HintProductFilterDto;
import ir.rahgozin.loan.retail.service.product.ProductService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@Log4j2
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HintManagementServiceImpl implements HintManagementService {
    ProductService productService;
    HintProfileService hintProfileService;

    @Override
    public List<Hint> getHintsByProductFilterAndKeysInAndPagesIn(HintProductFilterDto productFilterDto, List<HintKey> keys, List<Hint.Page> pages) {
        log.info("get hints for product {} and keys {} in pages {}", productFilterDto.getProductCode(), keys, pages);
        List<Hint> hints = productService.getProductHintsByPages(productFilterDto.getProductCode(), pages);
        return filterHintsByProductStateCheckingAndKeysIn(hints, productFilterDto, keys);
    }

    @Override
    public List<Hint> getHintsByKeysInAndPagesIn(List<HintKey> keys, List<Hint.Page> pages) {
        return hintProfileService.getHintsByPages(pages)
                .stream().filter(hint -> keys.contains(hint.getKey()))
                .toList();
    }

    private List<Hint> filterHintsByProductStateCheckingAndKeysIn(List<Hint> hints, HintProductFilterDto productFilterDto,
                                                                  List<HintKey> hintKeys) {
        if (hints.isEmpty()) {
            log.info("Hint are empty for productCode: {}", productFilterDto.getProductCode());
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
                    log.info("General Hint found for cif: {} and productCode: {}", cif, productFilterDto.getProductCode());
                    finalHints.add(generalHint);
                });

        if (productFilterDto.isGrayList()) {
            log.info("Setting hints in GrayList State for cif: {} and productCode: {}", cif, productFilterDto.getProductCode());
            finalHints.addAll(getHintsByState(filteredHints, Hint.State.GRAY_LIST));
        } else if (productFilterDto.isWhiteList()) {
            log.info("Setting hints in WhiteList State for cif: {} and productCode: {}", cif, productFilterDto.getProductCode());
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
