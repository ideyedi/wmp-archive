package com.wemakeprice.order.builder.stock;

import com.wemakeprice.escrow.common.dto.stock.StockOption;
import com.wemakeprice.escrow.common.dto.stock.StockSellData;
import org.assertj.core.util.Lists;

import java.util.List;

public class StockSellDataBuilder {
    private long prodNo;
    private List<StockOption> stockOptionList;


    public static StockSellDataBuilder aStockSellData() {
        return new StockSellDataBuilder();
    }

    public StockSellDataBuilder withProdNo(long prodNo) {
        this.prodNo = prodNo;
        return this;
    }

    public StockSellDataBuilder withStockOption(StockOption... stockOption) {
        this.stockOptionList = Lists.newArrayList(stockOption);
        return this;
    }

    public StockSellData build() {
        StockSellData stockSellData = new StockSellData();
        stockSellData.setProdNo(this.prodNo);
        stockSellData.setOptionList(this.stockOptionList);
        return stockSellData;
    }
}
