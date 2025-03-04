package ir.rahgozin.loan.retail.service.hint.impl;

import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.model.enumuration.HintPlaceHoldersEnum;
import ir.rahgozin.loan.retail.repository.hint.HintProfileRepository;
import ir.rahgozin.loan.retail.repository.hint.HintRepository;
import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import ir.rahgozin.loan.retail.repository.hint.entity.HintProfile;
import ir.rahgozin.loan.retail.service.hint.HintProfileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Log4j2
@RequiredArgsConstructor
public class HintProfileServiceImpl implements HintProfileService {

    final HintProfileRepository repository;
    final HintRepository hintRepository;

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

    @Override
    public List<Hint> getHintsByPages(Long id, List<Hint.Page> pages) {
        List<Hint> hints = repository.findDistinctByIdAndHints_PageIn(id, pages).stream()
                .flatMap(hintProfile -> Optional.ofNullable(hintProfile.getHints())
                        .orElseThrow(() -> new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_ENTITY_NOT_FOUND)).stream())
                .filter(hint -> Hint.HintStatus.ACTIVE.equals(hint.getStatus()))
                .collect(Collectors.toList());
        return hints;
    }

    @Override
    public List<Hint> getHintsByPages(List<Hint.Page> pages) {
        return hintRepository.findByStatusAndPageIn(Hint.HintStatus.ACTIVE, pages);
    }
}
