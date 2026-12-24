package com.wemakeprice.escrow.common.dto.order;

import lombok.Data;

@Data
public class OrderCardMethod extends OrderMethod {
    private String wmpInterest;

    public OrderCardMethod(String methodNm, String methodCd, String wmpInterest){
        super(methodNm, methodCd);
        this.wmpInterest = wmpInterest;
    }
}
