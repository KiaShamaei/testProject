package ir.rahgozin.loan.mobilebff.service.condition.impl;

import ir.rahgozin.loan.mobilebff.repository.condition.ConditionSectionRepository;
import ir.rahgozin.loan.mobilebff.service.condition.ConditionSectionService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

@Log4j2
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Service
public class ConditionSectionServiceImpl implements ConditionSectionService {

    final ConditionSectionRepository repository;
}