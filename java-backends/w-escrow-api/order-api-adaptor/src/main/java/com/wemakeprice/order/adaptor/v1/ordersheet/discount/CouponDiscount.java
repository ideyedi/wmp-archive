package com.wemakeprice.order.adaptor.v1.ordersheet.discount;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.commons.lang3.time.DateUtils;

import java.text.ParseException;
import java.util.Date;
import java.util.List;

@ToString
@Getter
@Setter
public class CouponDiscount extends Discount {
    private long issueNo;
    private int couponNo;
    private String couponPurpose;
    private CouponTypePolicy couponType;
    private ApplyType applyType;
    private String couponEndDt;
    private String mobileCouponEndDt;
    private String wpayYn;
    private List<Long> prodNoList;

    @Builder
    public CouponDiscount(String name, DiscountType discountType, long salePriceDiscount, int discountPrice, int discountRate, int discountMax, int purchaseMin,String parentMethodCd, String paymentMethod, String paymentMethodNm) {
        super(name, discountType, salePriceDiscount, discountPrice, discountRate, discountMax, purchaseMin, parentMethodCd, paymentMethod, paymentMethodNm, false);
    }

    public long getValidTimeToSecond() {
        if (couponEndDt == null) {
            return 0;
        }
        try {
            return (DateUtils.parseDate(couponEndDt, "yyyy-MM-dd HH:mm:ss").getTime() - new Date().getTime()) / 1000;
        } catch (ParseException e) {
            return 0;
        }
    }

}
