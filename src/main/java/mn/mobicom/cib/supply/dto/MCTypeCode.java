/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package mn.mobicom.cib.supply.dto;

/**
 *
 * @author mendbayar.ba
 */
public enum MCTypeCode {
    NEWLEASING(1),
    NEWRECEIVABLE(2),
    PAYMENTLEASING(3),
    CLASSCHANGELEASING(4),
    PAYMENTRECEIVABLE(5),
    CLASSCHANGERECEIVABLE(6);

    private final int code;

    private MCTypeCode(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
