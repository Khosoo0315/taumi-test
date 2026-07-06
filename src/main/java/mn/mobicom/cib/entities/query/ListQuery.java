/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.entities.query;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.QueryParam;

/**
 *
 * @author enkhbazar
 */
public class ListQuery {

    public static final int DEFAULT_LIMIT = 50;
    public static final int MIN_LIMIT = 1;
    public static final int MAX_LIMIT = 100;

    @QueryParam("sort")
    private String sort;

    @Min(0)
    @QueryParam("offset")
    private Integer offset = 0;

    @Min(MIN_LIMIT)
    @Max(MAX_LIMIT)
    @QueryParam("limit")
    @DefaultValue("50")
    private Integer limit = DEFAULT_LIMIT;

    @QueryParam("includeTotal")
    private boolean includeTotal = true;
    
    

    public String getSort() {
        return sort;
    }

    public void setSort(String sort) {
        this.sort = sort;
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

    public boolean getIncludeTotal() {
        return includeTotal;
    }

    public void setIncludeTotal(boolean includeTotal) {
        this.includeTotal = includeTotal;
    }
}
