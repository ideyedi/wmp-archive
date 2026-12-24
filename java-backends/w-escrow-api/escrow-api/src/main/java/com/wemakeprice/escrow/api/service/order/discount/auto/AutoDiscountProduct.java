package com.wemakeprice.escrow.api.service.order.discount.auto;

import com.google.common.collect.Lists;
import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderGetDto;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderGetDto;
import com.wemakeprice.escrow.common.dto.cart.CartOption;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import com.wemakeprice.order.discount.DiscountCalculateType;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;

@Getter
@Setter
public class AutoDiscountProduct implements AutoDiscount {
    private long prodNo;
    private long salePrice;
    private long orderQty;

    private CouponOrderGetDto productCoupon;
    private CouponOrderGetDto addCoupon;
    private DiscountOrderGetDto directDiscount;
    private List<CartOption> cartOptions;

    public static AutoDiscountProduct create(OrderCoupon item) {
        AutoDiscountProduct autoDiscountProduct = new AutoDiscountProduct();
        autoDiscountProduct.setProdNo(item.getProdNo());
        autoDiscountProduct.setSalePrice(item.getSalePrice());
        autoDiscountProduct.setOrderQty(item.getSalePriceQty());
        autoDiscountProduct.setCartOptions(item.getCartOption());
        return autoDiscountProduct;
    }

    @Override
    public long getTotalDiscountAmt() {
        long totalDiscountAmt = getDirectDiscountAmt() + getProductCouponAmt() + getAddCouponAmt();
        if (totalDiscountAmt > getTotalSalePrice()) {
            return 0;
        } else {
            return totalDiscountAmt;
        }
    }

    /**
     * 쿠폰보다 즉시할인에 우선순위를 높게 둠
     *
     * @return
     */
    @Override
    public long getApplyPriority() {
        int priority = 0;
        if (directDiscount != null) {
            priority++;
        }
        return getTotalDiscountAmt() + priority;
    }

    /**
     * 사용 할 쿠폰에 남은 유효 기간
     *
     * @return
     */
    @Override
    public long getValidSecond() {
        long validSecond = 0;
        if (productCoupon != null) {
            validSecond += productCoupon.getValidTimeToSecond();
        }
        if (addCoupon != null) {
            validSecond += addCoupon.getValidTimeToSecond();
        }
        return validSecond;
    }

    /**
     * 사용 할 쿠폰에 쿠폰번호가 빠른순서로 우선순위를 두기 위해
     * 할인금액+유효기간까지 동일할 경우 쿠폰번호가 빠른 순서
     *
     * @return
     */
    @Override
    public long getCouponNoPriority() {
        long couponNo = 0;
        if (productCoupon != null) {
            couponNo += productCoupon.getCouponNo();
        }
        if (addCoupon != null) {
            couponNo += addCoupon.getCouponNo();
        }
        return couponNo;
    }

    private boolean isOptionProduct() {
        return CollectionUtils.isNotEmpty(cartOptions);
    }

    public long getTotalSalePrice() {
        if (isOptionProduct()) {
            return cartOptions.stream().map(c -> c.getOptSalePrice() * c.getQty()).reduce(0L, Long::sum);
        }
        return this.salePrice * this.orderQty;
    }

    private long getDirectDiscountAmt() {
        if (directDiscount == null) {
            return 0;
        }
        DiscountCalculateType type = DiscountCalculateType.fromCode(directDiscount.getDiscountType());
        if (type == null) {
            return 0;
        }

        if (isOptionProduct()) {
            List<Long> discounts = Lists.newArrayList();
            cartOptions.forEach(o -> {
                long discountAmt = type.calculate(o.getOptSalePrice(), directDiscount.getDiscountPrice(), directDiscount.getDiscountRate(), directDiscount.getDiscountMax());
                if (o.getOptSalePrice() > discountAmt) {
                    discounts.add(discountAmt * o.getQty());
                }
            });
            return discounts.stream().reduce(0L, Long::sum);
        } else {
            long discountAmt = type.calculate(this.salePrice, directDiscount.getDiscountPrice(), directDiscount.getDiscountRate(), directDiscount.getDiscountMax());
            return discountAmt * this.orderQty;
        }
    }

    private long getProductCouponAmt() {
        if (productCoupon == null) {
            return 0;
        }
        return getDiscountAmt(productCoupon.getDiscountType(), productCoupon.getDiscountPrice(), productCoupon.getDiscountRate(), productCoupon.getDiscountMax());
    }

    private long getAddCouponAmt() {
        if (addCoupon == null) {
            return 0;
        }
        return getDiscountAmt(addCoupon.getDiscountType(), addCoupon.getDiscountPrice(), addCoupon.getDiscountRate(), addCoupon.getDiscountMax());
    }

    private long getDiscountAmt(String discountType, int discountPrice, int discountRate, int discountMax) {
        DiscountCalculateType type = DiscountCalculateType.fromCode(discountType);
        if (type == null) {
            return 0;
        }
        long discountAmt = type.calculate(getTotalSalePrice(), discountPrice, discountRate, discountMax);
        if (discountAmt > getTotalSalePrice()) {
            return 0;
        } else {
            return discountAmt;
        }
    }
}
