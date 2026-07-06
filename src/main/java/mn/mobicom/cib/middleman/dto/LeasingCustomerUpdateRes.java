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
@XmlRootElement(name = "LeasingCustomerUpdateRes")
@XmlAccessorType(XmlAccessType.FIELD)
public class LeasingCustomerUpdateRes {

    @XmlElement(name = "Code")
    private int code;
    @XmlElement(name = "Info")
    private String info;
    @XmlElement(name = "RequestId")
    private String requestId;
    @XmlElement(name = "Updated")
    private int updated;

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getInfo() {
        return info;
    }

    public void setInfo(String info) {
        this.info = info;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public int getUpdated() {
        return updated;
    }

    public void setUpdated(int updated) {
        this.updated = updated;
    }

}
