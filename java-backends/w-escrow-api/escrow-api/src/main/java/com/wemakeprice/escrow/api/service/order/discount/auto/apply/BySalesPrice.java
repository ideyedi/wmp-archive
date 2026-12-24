package com.wemakeprice.escrow.api.service.order.discount.auto.apply;

import com.wemakeprice.escrow.api.service.order.discount.auto.AutoDiscountProduct;
import com.wemakeprice.escrow.api.service.order.discount.auto.AutoDiscountShipping;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponBundle;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponShipNo;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static java.util.Collections.reverseOrder;
import static java.util.Comparator.comparing;

public class BySalesPrice extends DiscountApplication {

    @Override
    public List<AutoDiscountProduct> createAutoDiscountProducts(List<OrderCoupon> item) {
        List<OrderCoupon> sortedProds = item.stream()
                .sorted(
                        comparing(OrderCoupon::getTotalSalePrice, reverseOrder())
                        .thenComparing(OrderCoupon::getProdNo)
                )
                .collect(Collectors.toList());

        AutoDiscountContext context = new AutoDiscountContext();
        return sortedProds.stream().map(c -> getDiscountsByProd(c, context))
                .filter(Optional::isPresent).map(Optional::get)
                .collect(Collectors.toList());
    }

    @Override
    public List<AutoDiscountShipping> createAutoDiscountBundles(OrderCouponBundle orderCouponBundle) {
        List<OrderCouponShipNo> sortedShipping = orderCouponBundle.getOrderCouponShipNoList().stream().sorted(
                comparing(OrderCouponShipNo::getShipFee, reverseOrder())
        ).collect(Collectors.toList());

        AutoDiscountContext context = new AutoDiscountContext();
        return sortedShipping.stream().map(c -> getDiscountsByShipping(c, context))
                .filter(Optional::isPresent).map(Optional::get)
                .collect(Collectors.toList());
    }
}
