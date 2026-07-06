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
public class Client {

    //Хэрэглэгчийн ID
    private Integer clientId;
    //Хэрэглэгчийн бүртгэлийн код
    private String clientCode;
    //Хэрэглэгчийн нэр
    private String clientName;
    // Хэрэглэгчийн овог
    private String clientLastName;

    public Integer getClientId() {
        return clientId;
    }

    public void setClientId(Integer clientId) {
        this.clientId = clientId;
    }

    public String getClientCode() {
        return clientCode;
    }

    public void setClientCode(String clientCode) {
        this.clientCode = clientCode;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public String getClientLastName() {
        return clientLastName;
    }

    public void setClientLastName(String clientLastName) {
        this.clientLastName = clientLastName;
    }

}
