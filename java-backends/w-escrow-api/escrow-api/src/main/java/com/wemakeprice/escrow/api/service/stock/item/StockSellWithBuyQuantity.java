package com.wemakeprice.escrow.api.service.stock.item;

import com.wemakeprice.escrow.common.dto.stock.StockSell;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StockSellWithBuyQuantity {
    private StockSell stockSell;
    private Integer buyQuantity;

    public static StockSellWithBuyQuantity create(StockSell stockSell, Integer buyQuantity) {
        return new StockSellWithBuyQuantity(stockSell, buyQuantity);
    }

    public long getStockSellNo() {
        return stockSell.getStockSellNo();
    }

    public long getProductNo() {
        return stockSell.getProdNo();
    }

    public boolean isActive() {
        return "Y".equals(stockSell.getUseYn());
    }

    public long getOptionNo() {
        return stockSell.getOptNo();
    }

    public Integer getBuyQuantity(){
        return buyQuantity == null ? 0 : buyQuantity;
    }
}
