package com.wemakeprice.escrow.api.service.order.discount.coupon;

import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderGetDto;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.ApplyType;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponTypePolicy;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class AvailableProductCoupon {

    private final List<CouponOrderGetDto> couponProdBasicList;
    private final List<CouponOrderGetDto> couponProdAddList;
    private final List<CouponOrderGetDto> couponShipList;

    public AvailableProductCoupon() {
        this.couponProdBasicList = new ArrayList<>();
        this.couponProdAddList = new ArrayList<>();
        this.couponShipList = new ArrayList<>();
    }

    public void add(CouponOrderGetDto coupon) {
        if (coupon == null) {
            return;
        }

        if (CouponTypePolicy.PROD.getCode().equals(coupon.getCouponType())) {
            if (ApplyType.BASIC.getCode().equals(coupon.getApplyType())) {
                couponProdBasicList.add(coupon);
            } else if (ApplyType.ADD.getCode().equals(coupon.getApplyType())) {
                couponProdAddList.add(coupon);
            }
        } else if (CouponTypePolicy.SHIP.getCode().equals(coupon.getCouponType())) {
            couponShipList.add(coupon);
        }
    }
}
