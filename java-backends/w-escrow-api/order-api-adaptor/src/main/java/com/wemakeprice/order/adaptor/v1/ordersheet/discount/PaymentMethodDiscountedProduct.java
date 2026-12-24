package com.wemakeprice.order.adaptor.v1.ordersheet.discount;

import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
public class PaymentMethodDiscountedProduct {

    private final long prodNo;
    private final long salePrice;
    private final long orderQty;
    private final List<DiscountOpt> discountOptList;

    private final DirectDiscount directDiscount;
    private final CouponDiscount prodBasicDiscount;
    private final CouponDiscount prodAddDiscount;

    private final long totalSalePrice;
    private final long totalDiscountAmt;

    @Builder
    private PaymentMethodDiscountedProduct(long prodNo, long salePrice, long orderQty, List<DiscountOpt> discountOptList
            , DirectDiscount directDiscount, CouponDiscount prodBasicDiscount, CouponDiscount prodAddDiscount
            , long totalSalePrice) {

        this.prodNo = prodNo;
        this.salePrice = salePrice;
        this.orderQty = orderQty;
        this.discountOptList = discountOptList;

        this.directDiscount = directDiscount;
        this.prodBasicDiscount = prodBasicDiscount;
        this.prodAddDiscount = prodAddDiscount;

        this.totalSalePrice = totalSalePrice;

        long directDiscountAmt = directDiscount == null ? 0L : directDiscount.getSalePriceDiscount();
        long prodBasicDiscountAmt = prodBasicDiscount == null ? 0L : prodBasicDiscount.getSalePriceDiscount();
        long prodAddDiscountAmt = prodAddDiscount == null ? 0L : prodAddDiscount.getSalePriceDiscount();
        this.totalDiscountAmt = directDiscountAmt + prodBasicDiscountAmt + prodAddDiscountAmt;
    }
}
