package ir.rahgozin.loan.retail.service.guarantor;

import lombok.Getter;

@Getter
public enum StatusConstants {
    CREATE(100),
    APPROVE(200),
    ACTIVATE(300),
    WITHDRAWN(400),
    REJECTED(500),
    CLOSE(600),
    WRITE_OFF(601),
    RESCHEDULE(602),
    OVERPAY(700),
    DISBURSE(800);

    StatusConstants(int code) {
        this.code = code;
    }

    final int code;
}
