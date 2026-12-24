package com.wemakeprice.order.discount;

import java.util.Arrays;
import java.util.List;
import lombok.Getter;

//todo order-api-adpator로
public enum DiscountCalculateType {

    PRICE("PRICE") {
        @Override
        public long calculate(long totalSalePrice, int discountPrice, int discountRate, int discountMax) {
            if (discountMax != 0) {
                return Math.min(discountPrice, discountMax);
            }
            return discountPrice;
        }
    },
    RATE("RATE") {
        @Override
        public long calculate(long totalSalePrice, int discountPrice, int discountRate, int discountMax) {
            long ratePrice = (totalSalePrice * discountRate) / 1000L * 10L;
            if (discountMax != 0) {
                return Math.min(ratePrice, discountMax);
            }
            return ratePrice;
        }
    };

    @Getter
    private final String code;

    DiscountCalculateType(String code) {
        this.code = code;
    }

    private static final List<DiscountCalculateType> DISCOUNT_TYPES = Arrays.asList(DiscountCalculateType.values());

    public static DiscountCalculateType fromCode(String code) {
        return DISCOUNT_TYPES.stream()
            .filter(t -> t.code.equals(code))
            .findFirst().orElse(null);
    }

    public abstract long calculate(long totalSalePrice, int discountPrice, int discountRate, int discountMax);
}
