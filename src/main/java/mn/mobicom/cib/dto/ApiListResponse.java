/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.dto;

import java.util.List;

/**
 *
 * @author LMO
 */
public class ApiListResponse<T> extends ApiResponse<List<T>> {

    private Integer offset;
    private Integer limit;
    private Long total;

    public ApiListResponse(List<T> result) {
        super(result);
    }

    public ApiListResponse() {
    }

    public Integer getOffset() {
        return offset;
    }

    public void setOffset(Integer offset) {
        this.offset = offset;
    }

    public Integer getLimit() {
        return limit;
    }

    public void setLimit(Integer limit) {
        this.limit = limit;
    }

    public Long getTotal() {
        return total;
    }

    public void setTotal(Long total) {
        this.total = total;
    }

}
