/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mn.mobicom.cib.entities;

import java.io.Serializable;
import java.util.Date;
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

/**
 *
 * @author mendbayar.ba
 */
@Entity
@Table(name = "supply_data_log")
@NamedQueries({
    @NamedQuery(name = "SupplyDataLog.findAll", query = "SELECT c FROM SupplyDataLog c")
})
public class SupplyDataLog implements Serializable {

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

    @Column(name = "reg_no")
    @Size(min = 1, max = 16)
    private String regNo;

    @Column(name = "titan_response", columnDefinition = "TEXT")
    private String titanResponse;

    @Column(name = "titan_request", columnDefinition = "TEXT")
    private String titanRequest;

    @Column(name = "create_date")
    @Temporal(TemporalType.TIMESTAMP)
    private Date createDate;

    @Column(name = "type")
    @Size(min = 1, max = 32)
    private String type;

    @Column(name = "datapackage_no")
    @Size(min = 1, max = 64)
    private String datapackageNo;

    @Column(name = "datapackage_size")
    private Integer datapackageSize;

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

    public String getRegNo() {
        return regNo;
    }

    public void setRegNo(String regNo) {
        this.regNo = regNo;
    }

    public String getTitanRequest() {
        return titanRequest;
    }

    public void setTitanRequest(String titanRequest) {
        this.titanRequest = titanRequest;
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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDatapackageNo() {
        return datapackageNo;
    }

    public void setDatapackageNo(String datapackageNo) {
        this.datapackageNo = datapackageNo;
    }

    public Integer getDatapackageSize() {
        return datapackageSize;
    }

    public void setDatapackageSize(Integer datapackageSize) {
        this.datapackageSize = datapackageSize;
    }

}
