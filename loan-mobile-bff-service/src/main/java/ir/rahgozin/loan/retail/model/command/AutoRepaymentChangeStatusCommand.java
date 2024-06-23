package ir.rahgozin.loan.retail.model.command;

import com.fasterxml.jackson.annotation.JsonInclude;
import ir.rahgozin.loan.retail.model.enumuration.AutomaticRepaymentStatus;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Setter
@EqualsAndHashCode
@ToString
public class AutoRepaymentChangeStatusCommand {
    private AutomaticRepaymentStatus automaticRepaymentStatus;
}
