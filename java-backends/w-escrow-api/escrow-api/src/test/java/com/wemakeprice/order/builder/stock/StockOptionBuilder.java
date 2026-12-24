package com.wemakeprice.order.builder.stock;

import com.wemakeprice.escrow.common.dto.stock.StockOption;

public class StockOptionBuilder {

    private long optNo;
    private Integer sellQty;
    private Integer remainQty;


    public static StockOptionBuilder aStockOption() {
        return new StockOptionBuilder();
    }

    public StockOptionBuilder withOptInfo(long optNo, Integer sellQty, Integer remainQty) {
        this.optNo = optNo;
        this.sellQty = sellQty;
        this.remainQty = remainQty;
        return this;
    }

    public StockOption build() {
        StockOption stockOption = new StockOption();
        stockOption.setOptNo(this.optNo);
        stockOption.setSellQty(this.sellQty);
        stockOption.setRemainQty(this.remainQty);

        return stockOption;
    }
}
