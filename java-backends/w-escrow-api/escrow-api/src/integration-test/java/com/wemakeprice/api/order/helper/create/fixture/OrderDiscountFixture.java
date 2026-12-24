package com.wemakeprice.api.order.helper.create.fixture;

import com.wemakeprice.escrow.common.dto.cart.CartResponse;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscount;
import org.assertj.core.util.Lists;

import java.util.List;
import java.util.stream.Collectors;

public class OrderDiscountFixture {
    public static List<OrderDiscount> from(CartResponse orderSheet) {
        return orderSheet.getDirectList().stream()
                .map(t -> {
                    OrderDiscount orderDiscount = new OrderDiscount();
                    orderDiscount.setProdNo(t.getProdNo());
                    orderDiscount.setDiscountKind("PROD".equals(t.getDiscountKind()) ? "prod_discount" : "");
                    orderDiscount.setDiscountNo(t.getDiscountNo());
                    orderDiscount.setDiscountType(t.getDiscountType());
                    orderDiscount.setDiscountPrice((long) t.getDiscountPrice());
                    return orderDiscount;
                }).collect(Collectors.toList());
    }

    public static List<OrderDiscount> productCoupon(long prodNo) {
        OrderDiscount orderDiscount = new OrderDiscount();
        orderDiscount.setProdNo(prodNo);
        orderDiscount.setDiscountKind("prod_coupon");
        orderDiscount.setCouponNo(3643);
        orderDiscount.setIssueNo(5332384L);
        orderDiscount.setApplyType("BASIC");
        orderDiscount.setDiscountType("RATE");
        orderDiscount.setDiscountPrice(550L);
        return Lists.newArrayList(orderDiscount);
    }
}
