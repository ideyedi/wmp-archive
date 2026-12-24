package com.wemakeprice.escrow.api.service.order.discount.auto;

import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderGetDto;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderGetDto;
import com.wemakeprice.escrow.common.dto.cart.CartOption;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DirectDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountOpt;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountedBundle;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountedProduct;
import com.wemakeprice.order.api.v1.ordersheet.discount.CouponDiscountConverter;
import com.wemakeprice.order.api.v1.ordersheet.discount.DirectDiscountConverter;
import com.wemakeprice.order.api.v1.ordersheet.discount.DiscountOptConverter;
import org.apache.commons.collections4.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class AutoDiscountConverter {
    private AutoDiscountConverter() {
    }

    private static CouponDiscount from(CouponOrderGetDto couponOrderGetDto) {
        if (couponOrderGetDto == null) {
            return null;
        }
        return CouponDiscountConverter.fromCouponOrder(couponOrderGetDto);
    }

    private static DirectDiscount from(DiscountOrderGetDto discountOrderGetDto) {
        if (discountOrderGetDto == null) {
            return null;
        }
        return DirectDiscountConverter.fromDiscountOrder(discountOrderGetDto);
    }

    private static List<DiscountOpt> fromByOpt(List<CartOption> cartOptions) {
        if (CollectionUtils.isEmpty(cartOptions)) {
            return Collections.emptyList();
        }
        return DiscountOptConverter.fromDiscountOptOrder(cartOptions);
    }

    public static List<DiscountedProduct> from(List<AutoDiscountProduct> discountCases) {
        return discountCases.stream().map(m ->
                DiscountedProduct.create(m.getProdNo(), m.getSalePrice(), m.getOrderQty(),
                        from(m.getProductCoupon()),
                        from(m.getAddCoupon()),
                        from(m.getDirectDiscount()),
                        fromByOpt(m.getCartOptions())
                )
        ).collect(Collectors.toList());
    }

    public static List<DiscountedBundle> fromShipping(List<AutoDiscountShipping> autoDiscountShippings) {
        return autoDiscountShippings.stream().map(m ->
                DiscountedBundle.builder()
                        .shipProdNo(m.getShipProdNo())
                        .shippingCouponIssueNo(m.getShippingCoupon().getIssueNo())
                        .build()
        ).collect(Collectors.toList());
    }
}
