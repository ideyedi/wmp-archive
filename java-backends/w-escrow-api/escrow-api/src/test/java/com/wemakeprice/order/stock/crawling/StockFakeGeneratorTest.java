package com.wemakeprice.order.stock.crawling;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;
public class StockFakeGeneratorTest {
    @Test
    public void test_상품상세_가짜재고_범위는_1부터_100(){
        //given
        StockFakeGenerator generator = new StockFakeGenerator();

        //when
        int fakeStock = generator.generateFakeStockOnProductDetail();

        //then
        assertThat(fakeStock).isBetween(1, 100);
    }

    @Test
    public void test_장바구니_가짜재고_범위는_100부터_199(){
        //given
        StockFakeGenerator generator = new StockFakeGenerator();

        //when
        int fakeStock = generator.generateFakeStockOnCart();

        //then
        assertThat(fakeStock).isBetween(100, 199);
    }
}