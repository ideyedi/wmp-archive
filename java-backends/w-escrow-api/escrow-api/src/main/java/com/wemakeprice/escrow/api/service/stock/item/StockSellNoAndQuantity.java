package com.wemakeprice.escrow.api.service.stock.item;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StockSellNoAndQuantity {
    private long stockSellNo;

    private int buyQuantity;

    public static StockSellNoAndQuantity create(long stockSellNo, int buyQuantity) {
        StockSellNoAndQuantity result = new StockSellNoAndQuantity();
        result.stockSellNo = stockSellNo;
        result.buyQuantity = buyQuantity;
        return result;
    }
}
