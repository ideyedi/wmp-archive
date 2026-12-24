package com.wemakeprice.escrow.order.coupon;

import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
@Getter
public enum OrderDiscountType {

    PROD_COUPON("prod_coupon", Target.PRODUCT, Category.COUPON),
    SHIP_COUPON("ship_coupon", Target.SHIP, Category.COUPON),
    PROD_DISCOUNT("prod_discount", Target.PRODUCT, Category.DISCOUNT),
    AFFI_DISCOUNT("affi_discount", Target.PRODUCT, Category.DISCOUNT),
    CART_COUPON("cart_coupon", Target.ORDER, Category.COUPON),
    CARD_DISCOUNT("card_discount", Target.ORDER, Category.DISCOUNT);

    private final String code;

    // 적용대상
    private final Target target;

    // 할인유형
    private final Category category;

    OrderDiscountType(String code, Target target, Category category) {
        this.code = code;
        this.target = target;
        this.category = category;
    }

    private static final Map<String, OrderDiscountType> COUPON_TYPE_MAP = Arrays.stream(OrderDiscountType.values()).collect(Collectors.toMap(OrderDiscountType::getCode, Function.identity()));

    public static OrderDiscountType findByCode(String discountKind) {
        return COUPON_TYPE_MAP.get(discountKind);
    }

    public boolean isDiscount() {
        return category == Category.DISCOUNT;
    }

    public boolean isCoupon() {
        return category == Category.COUPON;
    }

    public enum Target {
        PRODUCT, SHIP, ORDER
    }

    public enum Category {
        COUPON, DISCOUNT
    }
}
