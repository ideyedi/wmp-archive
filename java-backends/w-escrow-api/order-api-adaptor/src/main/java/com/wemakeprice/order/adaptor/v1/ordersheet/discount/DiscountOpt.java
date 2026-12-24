package com.wemakeprice.order.adaptor.v1.ordersheet.discount;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
// TODO 이름을 변경해보려고 했는데.. 애매해서.. 정해주세요~
public class DiscountOpt {
    private long optNo;
    private long optQty;
    private long optSalePrice;

    public static DiscountOpt create(long optNo, long optQty, long optSalePrice) {
        return new DiscountOpt(optNo, optQty, optSalePrice);
    }
}
