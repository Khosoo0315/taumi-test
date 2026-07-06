/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import mn.mobicom.cib.service.LocaleService;
import mn.mobicom.cib.service.LocaleService.Message;


/**
 *
 * @author LMO
 */
public class ApiResponse<T> {

    private Integer code = 0;
    private String info;
    @JsonIgnore
    private Message message = Message.OK;
    private T result;

    public ApiResponse() {
    }

    public ApiResponse(T result) {
        this.result = result;
    }

    public ApiResponse(Integer code, Message info, T result) {
        this.code = code;
        this.message = info;
        this.result = result;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getInfo() {
        if (message == null) {
            return null;
        }
        return LocaleService.getMessage(message);
    }

    /**
     *
     * @param info
     * @deprecated solioroi
     */
    @Deprecated
    public void setInfo(String info) {
        this.message = new Message(info);
    }

    public void setMessage(Message info) {
        this.message = info;
    }

    public T getResult() {
        return result;
    }

    public void setResult(T result) {
        this.result = result;
    }

}
