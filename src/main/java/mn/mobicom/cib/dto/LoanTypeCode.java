/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.dto;

/**
 *
 * @author mendbayar.ba
 */
public enum LoanTypeCode {

    HEVIIN("01", "Хэвийн"),
    HUGATSAAHETERSEN("02", "Хугацаа хэтэрсэн"),
    HEVIINBUS("03", "Хэвийн бус"),
    ERGELZEETEI("04", "Эргэлзээтэй"),
    MUU("05", "Муу"),
    NA("", "");

    private final String valueCode;
    private final String value;

    private LoanTypeCode(String valueCode, String value) {
        this.valueCode = valueCode;
        this.value = value;
    }

    static public LoanTypeCode findByCode(String code) {
        if (code != null) {
            for (LoanTypeCode e : LoanTypeCode.values()) {
                if (e.value.equalsIgnoreCase(code)) {
                    return e;
                }
            }
        }
        return NA;
    }

    private String getValue() {
        return value;
    }

    private String getValueCode() {
        return valueCode;
    }

}
