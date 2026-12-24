package com.wemakeprice.escrow.common.dto.order.coupon;

import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderGetDto;

public class DiscountOrderGetDtoBuilder {

    private int discountNo;
    private String discountKind;
    private String discountType;
    private int discountPrice;
    private int discountRate;
    private int discountMax;
    private String provider;

    public static DiscountOrderGetDtoBuilder builder() {
        return new DiscountOrderGetDtoBuilder();
    }

    public DiscountOrderGetDtoBuilder discountNo(int discountNo) {
        this.discountNo = discountNo;
        return this;
    }

    public DiscountOrderGetDtoBuilder discountKind(String discountKind) {
        this.discountKind = discountKind;
        return this;
    }

    public DiscountOrderGetDtoBuilder discountType(String discountType) {
        this.discountType = discountType;
        return this;
    }

    public DiscountOrderGetDtoBuilder discountPrice(int discountPrice) {
        this.discountPrice = discountPrice;
        return this;
    }

    public DiscountOrderGetDtoBuilder discountRate(int discountRate) {
        this.discountRate = discountRate;
        return this;
    }

    public DiscountOrderGetDtoBuilder discountMax(int discountMax) {
        this.discountMax = discountMax;
        return this;
    }

    public DiscountOrderGetDtoBuilder provider(String provider) {
        this.provider = provider;
        return this;
    }

    public DiscountOrderGetDto build() {
        DiscountOrderGetDto discountOrderGetDto = new DiscountOrderGetDto();
        discountOrderGetDto.setDiscountNo(discountNo);
        discountOrderGetDto.setDiscountKind(discountKind);
        discountOrderGetDto.setDiscountType(discountType);
        discountOrderGetDto.setDiscountPrice(discountPrice);
        discountOrderGetDto.setDiscountRate(discountRate);
        discountOrderGetDto.setDiscountMax(discountMax);
        discountOrderGetDto.setProvider(provider);
        return discountOrderGetDto;
    }

}
