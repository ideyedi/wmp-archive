package com.wemakeprice.escrow.common.dto.order;

import com.wemakeprice.escrow.common.dto.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Created by shin on 2017. 6. 1..
 */
@Data
@EqualsAndHashCode(callSuper=false)
public class OrderMethod extends BaseModel {
    private String methodNm;
    private String methodCd;

    public OrderMethod(String methodNm, String methodCd){
        this.methodNm = methodNm;
        this.methodCd = methodCd;
    }

}
