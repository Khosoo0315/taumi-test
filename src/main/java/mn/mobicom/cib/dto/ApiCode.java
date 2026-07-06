/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.dto;

/**
 *
 * @author LMO
 */
public enum ApiCode {

    OK(0),
    UNAUTHORIZED(1),
    NOT_FOUND(2),
    INVALID_CLONE_RECORD(3),
    INVALID_PRODUCTION_RECORD(4),
    BAD_REQUEST(5),
    INSUFFICIENT_ACCESS(6),
    EXPIRED(7),
    USED(8),
    LIMIT_EXCEEDED(9),
    NOT_ENOUGH_BALANCE(10),
    INVALID_RATEPLAN(11),
    INVALID_CUSTOMER(12),
    OUT_OF_STOCK(13),
    INVALID_PIN(14), // for pin check
    DEVICE_BLOCKED(15), // for pin check
    UNKNOWN_DEVICE(16), // for new device
    INVALID_OTP(17), // for new device
    CONFLICT(18),
    TXN_ERROR(402),//
    ACCOUNT_LOCKED(996),
    TOO_MANY_REQUEST(997),
    BAD_GATEWAY(998),
    INTERNAL_ERROR(999);

    private final int code;

    private ApiCode(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
