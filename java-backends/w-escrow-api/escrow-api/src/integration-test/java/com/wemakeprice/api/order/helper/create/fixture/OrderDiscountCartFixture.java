package com.wemakeprice.api.order.helper.create.fixture;

import com.wemakeprice.escrow.common.dto.order.production.OrderDiscountCart;

public class OrderDiscountCartFixture {
    public static OrderDiscountCart none() {
        OrderDiscountCart result = new OrderDiscountCart();
        result.setDiscountKind("none");
        result.setDiscountNo(0);
        result.setCouponNo(0);
        result.setIssueNo(0L);
        result.setDiscountPrice(0L);
        return result;
    }
}
