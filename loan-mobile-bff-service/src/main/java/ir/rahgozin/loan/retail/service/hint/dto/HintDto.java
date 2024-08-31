package ir.rahgozin.loan.retail.service.hint.dto;

import ir.rahgozin.loan.retail.model.enumuration.AlertLevelEnum;
import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
public class HintDto {
    private String message;
    @Setter
    private Hint.MessageAlignment messageAlignment;
    @Setter
    private AlertLevelEnum level;
    @Setter
    private Integer positionNumber;
    @Setter
    private String key; //id in protobuf layer
    @Setter
    private boolean hasIcon;

    public void setMessage(String message, List<String> placeHolderValues) {
        this.message = String.format(message, placeHolderValues.toArray());
    }

}
