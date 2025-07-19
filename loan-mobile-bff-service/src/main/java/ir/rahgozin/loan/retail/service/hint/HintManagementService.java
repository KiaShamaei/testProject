package ir.rahgozin.loan.retail.service.hint;

import ir.rahgozin.loan.retail.model.enumuration.HintKey;
import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import ir.rahgozin.loan.retail.service.hint.dto.HintProductFilterDto;

import java.util.List;

public interface HintManagementService {

    List<Hint> getHintsByProductFilterAndKeysInAndPagesIn(HintProductFilterDto productFilterDto, List<HintKey> keys, List<Hint.Page> pages);

    List<Hint> getHintsByKeysInAndPagesIn(List<HintKey> keys, List<Hint.Page> pages);

}
