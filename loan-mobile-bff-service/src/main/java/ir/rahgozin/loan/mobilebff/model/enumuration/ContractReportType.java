package ir.rahgozin.loan.mobilebff.model.enumuration;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Optional;

@Getter
@AllArgsConstructor
public enum ContractReportType {
    HTML("text/html; charset=utf-8"),
    PDF("application/pdf");

    final String contentType;

    public static Optional<ContractReportType> ofContractType(String contentType) {
        return Optional.ofNullable(contentType)
                .flatMap(name -> Arrays.stream(ContractReportType.values())
                        .filter(contractReportType -> contractReportType.getContentType().equals(contentType))
                        .findFirst());
    }

}
