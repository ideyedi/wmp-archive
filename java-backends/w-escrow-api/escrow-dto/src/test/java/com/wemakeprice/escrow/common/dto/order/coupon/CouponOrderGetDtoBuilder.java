package com.wemakeprice.escrow.common.dto.order.coupon;

import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderGetDto;

public class CouponOrderGetDtoBuilder {

    private long issueNo;
    private int couponNo;
    private String couponPurpose;
    private String applyType;
    private String discountType;
    private int discountPrice;
    private int discountRate;
    private int discountMax;
    public String parentMethodCd;
    private String paymentMethod;
    private String isApplyPc;
    private String isApplyApp;
    private String isApplyMw;
    private String validEndDt;
    private String wpayYn;

    public static CouponOrderGetDtoBuilder builder() {
        return new CouponOrderGetDtoBuilder();
    }

    public CouponOrderGetDtoBuilder issueNo(long issueNo) {
        this.issueNo = issueNo;
        return this;
    }

    public CouponOrderGetDtoBuilder couponNo(int couponNo) {
        this.couponNo = couponNo;
        return this;
    }

    public CouponOrderGetDtoBuilder couponPurpose(String couponPurpose) {
        this.couponPurpose = couponPurpose;
        return this;
    }

    public CouponOrderGetDtoBuilder applyType(String applyType) {
        this.applyType = applyType;
        return this;
    }

    public CouponOrderGetDtoBuilder discountType(String discountType) {
        this.discountType = discountType;
        return this;
    }

    public CouponOrderGetDtoBuilder discountPrice(int discountPrice) {
        this.discountPrice = discountPrice;
        return this;
    }

    public CouponOrderGetDtoBuilder discountRate(int discountRate) {
        this.discountRate = discountRate;
        return this;
    }

    public CouponOrderGetDtoBuilder discountMax(int discountMax) {
        this.discountMax = discountMax;
        return this;
    }

    public CouponOrderGetDtoBuilder parentMethodCd(String parentMethodCd) {
        this.parentMethodCd = parentMethodCd;
        return this;
    }

    public CouponOrderGetDtoBuilder paymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
        return this;
    }

    public CouponOrderGetDtoBuilder isApplyPc(String isApplyPc) {
        this.isApplyPc = isApplyPc;
        return this;
    }

    public CouponOrderGetDtoBuilder isApplyApp(String isApplyApp) {
        this.isApplyApp = isApplyApp;
        return this;
    }

    public CouponOrderGetDtoBuilder isApplyMw(String isApplyMw) {
        this.isApplyMw = isApplyMw;
        return this;
    }

    public CouponOrderGetDtoBuilder validEndDt(String validEndDt) {
        this.validEndDt = validEndDt;
        return this;
    }

    public CouponOrderGetDtoBuilder wpayYn(String wpayYn) {
        this.wpayYn = wpayYn;
        return this;
    }

    public CouponOrderGetDto build() {
        CouponOrderGetDto couponOrderGetDto = new CouponOrderGetDto();
        couponOrderGetDto.setIssueNo(issueNo);
        couponOrderGetDto.setCouponNo(couponNo);
        couponOrderGetDto.setCouponPurpose(couponPurpose);
        couponOrderGetDto.setApplyType(applyType);
        couponOrderGetDto.setDiscountType(discountType);
        couponOrderGetDto.setDiscountPrice(discountPrice);
        couponOrderGetDto.setDiscountRate(discountRate);
        couponOrderGetDto.setDiscountMax(discountMax);
        couponOrderGetDto.setParentMethodCd(parentMethodCd);
        couponOrderGetDto.setPaymentMethod(paymentMethod);
        couponOrderGetDto.setIsApplyPc(isApplyPc);
        couponOrderGetDto.setIsApplyApp(isApplyApp);
        couponOrderGetDto.setIsApplyMw(isApplyMw);
        couponOrderGetDto.setValidEndDt(validEndDt);
        couponOrderGetDto.setWpayYn(wpayYn);
        return couponOrderGetDto;
    }

}
