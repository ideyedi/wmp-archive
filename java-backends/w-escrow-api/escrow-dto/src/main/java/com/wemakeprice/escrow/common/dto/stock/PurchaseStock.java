package com.wemakeprice.escrow.common.dto.stock;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PurchaseStock {
    private long prodNo;
    private long optNo;
    private int purchaseQty;

    public static PurchaseStock create(long prodNo, long optNo, int purchaseQty) {
        PurchaseStock purchaseStock = new PurchaseStock();
        purchaseStock.setProdNo(prodNo);
        purchaseStock.setOptNo(optNo);
        purchaseStock.setPurchaseQty(purchaseQty);
        return purchaseStock;
    }
}
