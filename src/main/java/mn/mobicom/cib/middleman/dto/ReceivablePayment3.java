/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mn.mobicom.cib.middleman.dto;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author mendbayar.ba
 */
@XmlRootElement(name = "ReceivableCustomerPayment3Res")
@XmlAccessorType(XmlAccessType.FIELD)
public class ReceivablePayment3 {

    @XmlElement(name = "Code")
    public String code;

    @XmlElement(name = "Customers")
    public Customers customers;
}
