package com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply;

import com.wemakeprice.escrow.api.service.order.discount.auto.AutoDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DirectDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountOpt;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountProduct;
import java.util.List;
import lombok.Getter;
import lombok.ToString;

@ToString
@Getter
public class DiscountAppliedProduct implements AutoDiscount {

    private final long prodNo;
    private final long salePrice;
    private final long orderQty;
    private final List<DiscountOpt> discountOptList;
    private final long totalSalePrice;

    private DirectDiscount directDiscount;
    private CouponDiscount prodBasicDiscount;
    private CouponDiscount prodAddDiscount;

    private DiscountAppliedProduct(DiscountProduct discountProduct) {
        this.prodNo = discountProduct.getProdNo();
        this.salePrice = discountProduct.getSalePrice();
        this.orderQty = discountProduct.getSalePriceQty();
        this.discountOptList = discountProduct.getDiscountOptList();
        this.totalSalePrice = discountProduct.getTotalSalePrice();
    }

    public static DiscountAppliedProduct create(DiscountProduct discountProduct) {
        return new DiscountAppliedProduct(discountProduct);
    }

    public DiscountAppliedProduct setDirectDiscount(DirectDiscount directDiscount) {
        this.directDiscount = directDiscount;
        return this;
    }

    public DiscountAppliedProduct setProdBasicDiscount(CouponDiscount prodBasicDiscount) {
        this.prodBasicDiscount = prodBasicDiscount;
        return this;
    }

    public DiscountAppliedProduct setProdAddDiscount(CouponDiscount prodAddDiscount) {
        this.prodAddDiscount = prodAddDiscount;
        return this;
    }

    /**
     * 쿠폰보다 즉시할인에 우선순위를 높게 둠
     *
     * @return
     */
    @Override
    public long getApplyPriority() {
        int priority = 0;
        if (this.directDiscount != null) {
            priority++;
        }
        return getTotalDiscountAmt() + priority;
    }

    /**
     * 사용 할 쿠폰의 남은 유효 기간
     *
     * @return
     */
    @Override
    public long getValidSecond() {
        long validSecond = 0;
        if (this.prodBasicDiscount != null) {
            validSecond += this.prodBasicDiscount.getValidTimeToSecond();
        }
        if (this.prodAddDiscount != null) {
            validSecond += this.prodAddDiscount.getValidTimeToSecond();
        }
        return validSecond;
    }

    /**
     * 사용 할 쿠폰의 쿠폰번호가 빠른순서로 우선순위를 두기 위해
     * 할인금액+유효기간까지 동일할 경우 쿠폰번호가 빠른 순서
     *
     * @return
     */
    @Override
    public long getCouponNoPriority() {
        long couponNo = 0;
        if (this.prodBasicDiscount != null) {
            couponNo += this.prodBasicDiscount.getCouponNo();
        }
        if (this.prodAddDiscount != null) {
            couponNo += this.prodAddDiscount.getCouponNo();
        }
        return couponNo;
    }

    @Override
    public long getTotalDiscountAmt() {
        long totalDiscountAmt = getDirectDiscountAmt() + getProductDiscountAmt() + getAddDiscountAmt();
        return totalDiscountAmt > getTotalSalePrice() ? 0 : totalDiscountAmt;
    }

    public long getDirectDiscountAmt() {
        return this.directDiscount == null ? 0L : this.directDiscount.getSalePriceDiscount();
    }

    public long getProductDiscountAmt() {
        return this.prodBasicDiscount == null ? 0L : this.prodBasicDiscount.getSalePriceDiscount();
    }

    public long getAddDiscountAmt() {
        return this.prodAddDiscount == null ? 0L : this.prodAddDiscount.getSalePriceDiscount();
    }
}
