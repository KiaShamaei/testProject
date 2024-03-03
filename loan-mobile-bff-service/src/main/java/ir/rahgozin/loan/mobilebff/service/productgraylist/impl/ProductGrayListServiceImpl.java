package ir.rahgozin.loan.mobilebff.service.productgraylist.impl;

import ir.rahgozin.loan.mobilebff.repository.productgraylist.entity.ProductGrayList;
import ir.rahgozin.loan.mobilebff.repository.productgraylist.ProductGrayListRepository;
import ir.rahgozin.loan.mobilebff.service.productgraylist.ProductGrayListService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

@Service
@Log4j2
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductGrayListServiceImpl implements ProductGrayListService {
    final ProductGrayListRepository repository;

    @Override
    public ProductGrayList findAllByCif(String cif) {
        return repository.findAllByCif(cif);
    }
}
