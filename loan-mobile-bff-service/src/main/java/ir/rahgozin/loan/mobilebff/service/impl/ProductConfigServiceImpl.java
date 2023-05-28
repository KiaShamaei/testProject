package ir.rahgozin.loan.mobilebff.service.impl;

import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.mobilebff.model.entity.Hint;
import ir.rahgozin.loan.mobilebff.model.entity.ProductConfig;
import ir.rahgozin.loan.mobilebff.repository.ProductConfigRepository;
import ir.rahgozin.loan.mobilebff.service.HintProfileService;
import ir.rahgozin.loan.mobilebff.service.ProductConfigService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;

@Service
@Log4j2
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductConfigServiceImpl implements ProductConfigService {

    final ProductConfigRepository repository;
    final HintProfileService hintProfileService;

    @Override
    public Set<Hint> getProductHints(String code) {
        ProductConfig productConfig = Optional.ofNullable(repository.findByCode(code)).orElseThrow(() ->
                new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_ENTITY_NOT_FOUND)).get();
        return hintProfileService.getHints(productConfig.getHintProfileId());
    }
}
