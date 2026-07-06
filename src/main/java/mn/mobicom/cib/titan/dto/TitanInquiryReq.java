/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.titan.dto;

/**
 *
 * @author mendbayar.ba
 */
public class TitanInquiryReq {

    //Бүтээгдэхүүний код
    private String productno;
    //Бүтээгдэхүүний код
    private String purptypeid;
    //Лавлагаа авч буй шалтгааны тайлбар
    private String purposedesc;
    //Төлбөрийн дансны төрлийн ID “02”-Дараа төлбөрт дансны төрөл
    private String acnttypeid;
    //Лавлаж буй зээлдэгч буюу харилцагчийн РД
    private String custregno;
    //Лавлаж буй зээлдэгч буюу 
    //харилцагчийн дэлгэрэнгүй төрөл
    //“01”- Монгол улсын иргэн
    //“02”- Гадаадын иргэн
    //“03”- Бизнессийн байгууллага
    //“04”- Төрийн байгууллага
    //“05”- Сүм хийд
    //“06”- Сан(Foundation)
    private String custtypeid;
    //Харилцагчийн имэйл хаяг
    private String custemail;
    //Харилцагчийн утасны дугаар
    private Integer custphone;

    public String getProductno() {
        return productno;
    }

    public void setProductno(String productno) {
        this.productno = productno;
    }

    public String getPurptypeid() {
        return purptypeid;
    }

    public void setPurptypeid(String purptypeid) {
        this.purptypeid = purptypeid;
    }

    public String getPurposedesc() {
        return purposedesc;
    }

    public void setPurposedesc(String purposedesc) {
        this.purposedesc = purposedesc;
    }

    public String getAcnttypeid() {
        return acnttypeid;
    }

    public void setAcnttypeid(String acnttypeid) {
        this.acnttypeid = acnttypeid;
    }

    public String getCustregno() {
        return custregno;
    }

    public void setCustregno(String custregno) {
        this.custregno = custregno;
    }

    public String getCusttypeid() {
        return custtypeid;
    }

    public void setCusttypeid(String custtypeid) {
        this.custtypeid = custtypeid;
    }

    public String getCustemail() {
        return custemail;
    }

    public void setCustemail(String custemail) {
        this.custemail = custemail;
    }

    public Integer getCustphone() {
        return custphone;
    }

    public void setCustphone(Integer custphone) {
        this.custphone = custphone;
    }

}
