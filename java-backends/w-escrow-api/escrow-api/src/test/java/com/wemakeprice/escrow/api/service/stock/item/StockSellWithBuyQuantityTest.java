package com.wemakeprice.escrow.api.service.stock.item;

import com.wemakeprice.escrow.common.dto.stock.StockSell;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;


public class StockSellWithBuyQuantityTest {

    @Test
    public void testIsActive() {
        StockSell stockSell = new StockSell();
        stockSell.setUseYn("Y");

        StockSellWithBuyQuantity target = StockSellWithBuyQuantity.create(stockSell, 1);
        assertThat(target.isActive()).isTrue();

        stockSell = new StockSell();
        target = StockSellWithBuyQuantity.create(stockSell, 1);
        assertThat(target.isActive()).isFalse();
    }
}