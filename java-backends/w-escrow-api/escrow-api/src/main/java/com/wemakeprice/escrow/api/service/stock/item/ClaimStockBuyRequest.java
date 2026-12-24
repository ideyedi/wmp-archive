package com.wemakeprice.escrow.api.service.stock.item;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class ClaimStockBuyRequest {
    private long claimBundleNo;
    private long stockSellNo;
}
