package ir.rahgozin.loan.mobilebff.service.product.impl;

import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.mobilebff.repository.productproperty.entity.ProductProperty;
import ir.rahgozin.loan.mobilebff.repository.productproperty.ProductPropertyRepository;
import ir.rahgozin.loan.mobilebff.service.product.ProductPropertyService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

@Service
@Log4j2
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductPropertyServiceImpl implements ProductPropertyService {

    final ProductPropertyRepository repository;
    @Override
    public ProductProperty getById(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_ENTITY_NOT_FOUND));
    }

}
