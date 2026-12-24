package com.wemakeprice.escrow.api.service.order.discount.auto;

import com.wemakeprice.escrow.api.service.order.discount.auto.apply.DiscountApplication;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponBundle;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountedBundle;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountedProduct;

import java.util.List;

public class AutoDiscounter {

    private final DiscountApplication discountApplication;

    public AutoDiscounter(DiscountApplication discountApplication) {
        this.discountApplication = discountApplication;
    }

    public List<DiscountedProduct> maximumDiscountProducts(List<OrderCoupon> items) {
        List<AutoDiscountProduct> autoDiscountProducts = discountApplication.createAutoDiscountProducts(items);
        return AutoDiscountConverter.from(autoDiscountProducts);
    }

    public List<DiscountedBundle> maximumDiscountShipping(OrderCouponBundle orderCouponBundle) {
        List<AutoDiscountShipping> autoDiscountShippings = discountApplication.createAutoDiscountBundles(orderCouponBundle);
        return AutoDiscountConverter.fromShipping(autoDiscountShippings);
    }
}
