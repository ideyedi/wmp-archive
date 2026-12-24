package com.wemakeprice.order.adaptor.v1.ordersheet.discount;

import lombok.Getter;
import lombok.Setter;
import org.springframework.util.CollectionUtils;

import java.util.List;

@Getter
@Setter
public class DiscountedProduct {
    private long prodNo;
    private long salePrice;
    private long orderQty;

    private CouponDiscount productCoupon;
    private CouponDiscount addCoupon;
    private DirectDiscount directDiscount;
    private List<DiscountOpt> discountOpts;

    public static DiscountedProduct create(long prodNo, long salePrice, long orderQty,
                                           CouponDiscount productCoupon, CouponDiscount addCoupon, DirectDiscount directDiscount, List<DiscountOpt> discountOpts) {
        DiscountedProduct discountedProduct = new DiscountedProduct();
        discountedProduct.setProdNo(prodNo);
        discountedProduct.setSalePrice(salePrice);
        discountedProduct.setOrderQty(orderQty);
        discountedProduct.setProductCoupon(productCoupon);
        discountedProduct.setAddCoupon(addCoupon);
        discountedProduct.setDirectDiscount(directDiscount);
        discountedProduct.setDiscountOpts(discountOpts);
        return discountedProduct;
    }

    public long getDirectDiscountAmt() {
        if (directDiscount == null || directDiscount.getDiscountType() == null) {
            return 0;
        }
        DiscountCalculateType type = DiscountCalculateType.fromCode(directDiscount.getDiscountType().name());

        // TODO 모바일이 배포되지 않은상태에서 discountOpts 으로 가져오면 오류발생 우려(운영배포후 정리함)
        if (!CollectionUtils.isEmpty(discountOpts)) {
            return discountOpts.stream().mapToLong(o -> {
                long discountAmt = type.calculate(o.getOptSalePrice(), directDiscount.getDiscountPrice(), directDiscount.getDiscountRate(), directDiscount.getDiscountMax());
                if (o.getOptSalePrice() > discountAmt) {
                    return discountAmt * o.getOptQty();
                }
                return 0;
            }).reduce(0L, Long::sum);
        } else {
            long discountAmt = type.calculate(this.salePrice, directDiscount.getDiscountPrice(), directDiscount.getDiscountRate(), directDiscount.getDiscountMax());
            return discountAmt * this.orderQty;
        }
    }

    public long getProductCouponAmt() {
        if (productCoupon == null) {
            return 0;
        }
        return getDiscountAmt(productCoupon.getDiscountType(), productCoupon.getDiscountPrice(), productCoupon.getDiscountRate(), productCoupon.getDiscountMax());
    }

    public long getAddCouponAmt() {
        if (addCoupon == null) {
            return 0;
        }
        return getDiscountAmt(addCoupon.getDiscountType(), addCoupon.getDiscountPrice(), addCoupon.getDiscountRate(), addCoupon.getDiscountMax());
    }

    private long getDiscountAmt(DiscountType discountType, long discountPrice, int discountRate, int discountMax) {
        DiscountCalculateType type = DiscountCalculateType.fromCode(discountType.name());
        if (type == null) {
            return 0;
        }
        return type.calculate(getTotalSalePrice(), discountPrice, discountRate, discountMax);
    }

    private long getTotalSalePrice() {
        // TODO 모바일이 배포되지 않은상태에서 discountOpts 으로 가져오면 오류발생 우려(운영배포후 정리함)
        if (!CollectionUtils.isEmpty(discountOpts)) {
            return discountOpts.stream().map(c -> c.getOptSalePrice() * c.getOptQty()).reduce(0L, Long::sum);
        }
        return this.salePrice * this.orderQty;
    }
}
