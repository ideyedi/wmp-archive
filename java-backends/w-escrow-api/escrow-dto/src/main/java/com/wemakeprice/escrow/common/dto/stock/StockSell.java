package com.wemakeprice.escrow.common.dto.stock;

import lombok.Data;

/**
 * Created by escrow on 2017. 5. 11..
 */
@Data
public class StockSell {
    private long stockSellNo;
    private long prodNo;
    private long optNo;
    private int sellQty;
    private int remainQty;
    private String useYn;
    private String regDt;
    private String chgDt;

    public static StockSell create(long prodNo, long optNo, int sellQty, int remainQty, String date) {
        StockSell stockSell = new StockSell();
        stockSell.setProdNo(prodNo);
        stockSell.setOptNo(optNo);
        stockSell.setSellQty(sellQty);
        stockSell.setRemainQty(remainQty);
        stockSell.setUseYn("Y");
        stockSell.setRegDt(date);
        stockSell.setChgDt(date);
        return stockSell;
    }
}
