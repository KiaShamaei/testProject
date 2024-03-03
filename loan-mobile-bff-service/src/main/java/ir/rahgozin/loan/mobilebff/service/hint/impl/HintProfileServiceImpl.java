package ir.rahgozin.loan.mobilebff.service.hint.impl;

import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.mobilebff.repository.hint.entity.Hint;
import ir.rahgozin.loan.mobilebff.repository.hint.entity.HintProfile;
import ir.rahgozin.loan.mobilebff.model.enumuration.HintPlaceHoldersEnum;
import ir.rahgozin.loan.mobilebff.repository.hint.HintProfileRepository;
import ir.rahgozin.loan.mobilebff.service.hint.HintProfileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Log4j2
@RequiredArgsConstructor
public class HintProfileServiceImpl implements HintProfileService {

    final HintProfileRepository repository;

    @Override
    public List<HintPlaceHoldersEnum> getHintParameters(Hint hint) {
        return hint.getListPlaceHolders().stream().map(HintPlaceHoldersEnum::convertToHintProfileEnum).collect(Collectors.toList());
    }

    @Override
    public List<Hint> getHints(Long id) {
       HintProfile hintProfile = repository.findById(id).orElseThrow(() ->
               new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_ENTITY_NOT_FOUND));
       return hintProfile.getHints();
    }


}
