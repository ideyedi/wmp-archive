package com.wemakeprice.escrow.api.service.order.discount.paymentmethod;

import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply.DiscountAppliedCart;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply.DiscountAppliedProduct;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply.DiscountAppliedBundle;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.ToString;

@ToString
@Getter
public class PaymentMethodDiscount {

    private final PaymentMethodDto paymentMethod;

    private final List<DiscountAppliedProduct> discountedProducts;
    private final List<DiscountAppliedBundle> discountedBundles;

    private CouponDiscount couponCart;

    private long cartDiscountAmt = 0L;
    private long diffDiscountAmt = 0L;
    private long totalDiscountAmt = 0L;

    private PaymentMethodDiscount(PaymentMethodDto paymentMethod) {
        this.paymentMethod = paymentMethod;
        this.discountedProducts = new ArrayList<>();
        this.discountedBundles = new ArrayList<>();
    }

    public static PaymentMethodDiscount create(PaymentMethodDto paymentMethod, List<DiscountAppliedProduct> discountProds
            , List<DiscountAppliedBundle> discountShips, DiscountAppliedCart discountCart) {

        return new PaymentMethodDiscount(paymentMethod)
            .setDiscountProducts(discountProds)
            .setDiscountShippings(discountShips)
            .setDiscountCart(discountCart);
    }

    private PaymentMethodDiscount setDiscountProducts(List<DiscountAppliedProduct> discountedProducts) {
        if (discountedProducts != null) {
            this.discountedProducts.addAll(discountedProducts);
            for (DiscountAppliedProduct discountedProduct : discountedProducts) {
                this.totalDiscountAmt += discountedProduct.getTotalDiscountAmt();
            }
        }
        return this;
    }

    private PaymentMethodDiscount setDiscountShippings(List<DiscountAppliedBundle> discountedBundles) {
        if (discountedBundles != null) {
            this.discountedBundles.addAll(discountedBundles);
            for (DiscountAppliedBundle discountedBundle : discountedBundles) {
                this.totalDiscountAmt += discountedBundle.getTotalDiscountAmt();
            }
        }
        return this;
    }

    private PaymentMethodDiscount setDiscountCart(DiscountAppliedCart discountCart) {
        if (discountCart != null) {
            this.couponCart = discountCart.getCartDiscount();
            this.cartDiscountAmt = discountCart.getTotalDiscountAmt();
            this.totalDiscountAmt += this.cartDiscountAmt;
        }
        return this;
    }

    public PaymentMethodDiscount setDiffDiscountAmt(long baseTotalDiscountAmt) {
        this.diffDiscountAmt = this.totalDiscountAmt - baseTotalDiscountAmt;
        return this;
    }
}
