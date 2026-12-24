package com.wemakeprice.escrow.common.dto.analytics;

import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

@ToString
@Getter
public class CookieOvenRequest {

    private final String clickKey;
    private final String orderNumber;
    private final int point;
    private final int discount; // 배송비 할인
    private final List<CookieOvenOrder> orders;

    @Builder
    private CookieOvenRequest(String clickKey, String orderNumber, int point, int discount, List<CookieOvenOrder> orders) {
        this.clickKey = clickKey;
        this.orderNumber = orderNumber;
        this.point = point;
        this.discount = discount;
        this.orders = orders != null ? orders : new ArrayList<>();
    }

    @ToString
    @Getter
    @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
    public static class CookieOvenOrder {

        private final Integer prodNumber;
        private final Integer amount; // 상품 판매가격 - 상품 할인가격 - 상품별 장바구니 할인가격
        private final Integer categoryCode;

        public static CookieOvenOrder create(OrderProd orderProd, int amount) {
            return new CookieOvenOrder((int) orderProd.getProdNo(), amount, orderProd.getLcateCd());
        }

//        public static CookieOvenOrder create(OrderProd orderProd) {
//            long amount = orderProd.getDiscountedOrderPrice();
//            return new CookieOvenOrder((int) orderProd.getProdNo(), (int) amount, orderProd.getLcateCd());
//        }

//        public static CookieOvenOrder create(OrderProd orderProd, Map<Long, Long> prodCartDiscountMap) {
//            long cartDiscountAmt = prodCartDiscountMap.getOrDefault(orderProd.getProdNo(), 0L);
//            long amount = orderProd.getDiscountedOrderPrice() - cartDiscountAmt;
//            return new CookieOvenOrder((int) orderProd.getProdNo(), (int) amount, orderProd.getLcateCd());
//        }
    }
}
