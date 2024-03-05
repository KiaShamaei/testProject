package ir.rahgozin.loan.mobilebff.model.command;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
public class CreateContractDownloadLinkCommand {
    String loanApplicationRef;
    ReportType reportType;

    public enum ReportType {
        HTML, PDF
    }
}
