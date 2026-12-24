package com.wemakeprice.order.stock.crawling;

import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;

@Component
public class StockFakeGenerator {
    /**
     * 상품상세에서 속일 재고 수량
     * @return
     */
    public int generateFakeStockOnProductDetail() {
        return ThreadLocalRandom.current().nextInt(1, 101);
    }

    /**
     * 장바구니에서 속일 재고 수량
     * @return
     */
    public int generateFakeStockOnCart() {
        return ThreadLocalRandom.current().nextInt(100, 200);
    }
}
