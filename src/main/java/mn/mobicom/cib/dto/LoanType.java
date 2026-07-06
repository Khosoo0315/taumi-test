/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package mn.mobicom.cib.dto;

/**
 *
 * @author mendbayar.ba
 */
public enum LoanType {
    LN("Зээл"),
    LG("Батлан даалт"),
    LC("Аккредитив"),
    LS("Түрээс"),
    DUTY("Санхүүгийн үүрэг"),
    RCV("Авлага"),
    LINE("Зээлийн шугам"),
    BOND("BOND"),
    NA("");
    private final String value;

    private LoanType(String value) {
        this.value = value;
    }

    public static LoanType findByType(String value) {
        if (value != null) {
            for (LoanType e : LoanType.values()) {
                if (e.value.equalsIgnoreCase(value)) {
                    return e;
                }
            }
        }
        return NA;
    }
}
