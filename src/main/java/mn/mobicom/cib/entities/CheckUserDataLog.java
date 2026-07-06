/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.entities;

import java.io.Serializable;
import java.util.Date;
import java.util.Map;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import mn.mobicom.cib.entities.dto.CheckUserDataLogDto;
import mn.mobicom.cib.helper.Convertable;

/**
 *
 * @author mendbayar.ba
 */
@Entity
@Table(name = "check_user_data_log")
@NamedQueries({
    @NamedQuery(name = "CheckUserDataLog.findAll", query = "SELECT c FROM CheckUserDataLog c")
})
public class CheckUserDataLog implements Serializable, Convertable<CheckUserDataLogDto> {
    
    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Integer id;
    
    @NotNull
    @Column(name = "channel")
    @Size(min = 1, max = 16)
    private String channel;
    
    @Column(name = "sub_channel")
    @Size(min = 1, max = 16)
    private String subChannel;
    
    @Column(name = "reg_no")
    @Size(min = 1, max = 16)
    private String regNo;
    
    @Column(name = "titan_response", columnDefinition = "TEXT")
    private String titanResponse;
    
    @Column(name = "create_date")
    @Temporal(TemporalType.TIMESTAMP)
    private Date createDate;
    
    @Column(name = "buren_response", columnDefinition = "TEXT")
    private String burenResponse;
    
    @Column(name = "gw_response", columnDefinition = "TEXT")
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
    
    @Override
    public CheckUserDataLogDto convert(Map<String, Object> options) {
        CheckUserDataLogDto checkUserDataLogdto = new CheckUserDataLogDto();
        checkUserDataLogdto.setId(this.getId());
        checkUserDataLogdto.setChannel(this.getChannel());
        checkUserDataLogdto.setSubChannel(this.getSubChannel());
        checkUserDataLogdto.setRegNo(this.getRegNo());
        checkUserDataLogdto.setCreateDate(this.getCreateDate());
        checkUserDataLogdto.setTitanResponse(this.getTitanResponse());
        checkUserDataLogdto.setBurenResponse(this.getBurenResponse());
        checkUserDataLogdto.setGwResponse(this.getGwResponse());
        return checkUserDataLogdto;
    }
}
