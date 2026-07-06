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
public class User {

    //Мэдээлэл лавлаж буй хэрэглэгчийн ID
    private Integer userId;
    //Нэвтрэх имэйл
    private String email;
    //Гар утасны дугаар
    private String phone;
    //Нэр
    private String firstname;
    //Овог
    private String lastname;
    public Client client;

    public static class Branch {

        //Бүртгэлийн ID
        public Integer id;
        //Салбарын дугаар
        public Integer branchno;
        //Салбарын нэр
        public String branchname;
    }

    public static class Perms {

        //Хэрэглэгчийн эрхийн жагсаалт
        public String fp0220;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getFirstname() {
        return firstname;
    }

    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }

    public String getLastname() {
        return lastname;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

}
