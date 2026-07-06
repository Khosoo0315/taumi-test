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
public class LoginRes {

    //Хэрэглэгчийн дэлгэрэнгүй мэдээлэл
    public User user;
    //Token type. (Bearer)
    public String token;

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

}
