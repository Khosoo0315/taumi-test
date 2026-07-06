/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.entities.dto;

import java.io.Serializable;
import java.util.Date;

/**
 *
 * @author mendbayar.ba
 */
public class CheckUserDataLogDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;
    private String channel;
    private String subChannel;
    private String regNo;
    private String titanResponse;
    private Date createDate;
    private String burenResponse;
    private String gwResponse;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getSubChannel() {
        return subChannel;
    }

    public void setSubChannel(String subChannel) {
        this.subChannel = subChannel;
    }

    public String getRegNo() {
        return regNo;
    }

    public void setRegNo(String regNo) {
        this.regNo = regNo;
    }

    public String getTitanResponse() {
        return titanResponse;
    }

    public void setTitanResponse(String titanResponse) {
        this.titanResponse = titanResponse;
    }

    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    public String getBurenResponse() {
        return burenResponse;
    }

    public void setBurenResponse(String burenResponse) {
        this.burenResponse = burenResponse;
    }

    public String getGwResponse() {
        return gwResponse;
    }

    public void setGwResponse(String gwResponse) {
        this.gwResponse = gwResponse;
    }

}
