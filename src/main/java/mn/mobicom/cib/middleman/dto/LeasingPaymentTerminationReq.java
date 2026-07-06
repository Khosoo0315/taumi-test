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
@XmlRootElement(name = "LeasingCustomerPayment2")
@XmlAccessorType(XmlAccessType.FIELD)
public class LeasingPaymentTerminationReq {

    @XmlElement(name = "Status")
    private String status;
    @XmlElement(name = "Status2")
    private String status2;
    @XmlElement(name = "AppStatus")
    private String appStatus;
    @XmlElement(name = "Offset")
    private String offset;
    @XmlElement(name = "Fetch")
    private String fetch;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStatus2() {
        return status2;
    }

    public void setStatus2(String status2) {
        this.status2 = status2;
    }

    public String getAppStatus() {
        return appStatus;
    }

    public void setAppStatus(String appStatus) {
        this.appStatus = appStatus;
    }

    public String getOffset() {
        return offset;
    }

    public void setOffset(String offset) {
        this.offset = offset;
    }

    public String getFetch() {
        return fetch;
    }

    public void setFetch(String fetch) {
        this.fetch = fetch;
    }

}
