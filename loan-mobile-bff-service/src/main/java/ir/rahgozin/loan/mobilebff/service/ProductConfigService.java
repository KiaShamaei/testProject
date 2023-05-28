package ir.rahgozin.loan.mobilebff.service;

import ir.rahgozin.loan.mobilebff.model.entity.Hint;

import java.util.Set;

public interface ProductConfigService {

    Set<Hint> getProductHints(String code);
}
