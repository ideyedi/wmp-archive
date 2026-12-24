package com.wemakeprice.escrow.api.service.stock;

import com.wemakeprice.escrow.api.service.stock.item.ClaimStockBuyRequest;
import com.wemakeprice.escrow.api.service.stock.item.StockStatus;
import com.wemakeprice.escrow.common.dto.claim.ClaimOrderCancelParam;
import com.wemakeprice.escrow.common.dto.stock.StockBuy;
import com.wemakeprice.escrow.common.dto.stock.StockSell;
import com.wemakeprice.escrow.common.util.DateTimeUtils;

public class ClaimStockCancelRequest {
    private ClaimOrderCancelParam param;

    private StockSell stockSell;

    public static ClaimStockCancelRequest create(ClaimOrderCancelParam claimOrderCancelParam, StockSell stockSell) {
        ClaimStockCancelRequest request = new ClaimStockCancelRequest();
        request.param = claimOrderCancelParam;
        request.stockSell = stockSell;
        return request;
    }

    public long getClaimBundleNo() {
        return param.getClaimBundleNo();
    }

    public long getStockSellNo() {
        return stockSell.getStockSellNo();
    }

    public ClaimStockBuyRequest createClaimStockBuyRequest() {
        return new ClaimStockBuyRequest(getClaimBundleNo(), getStockSellNo());
    }

    public long getOrderOptNo() {
        return param.getOrderOptNo();
    }

    public StockBuy createStockBuy() {
        String today = DateTimeUtils.getToday();

        StockBuy claimStockBuy = new StockBuy();
        claimStockBuy.setStockSellNo(stockSell.getStockSellNo());
        claimStockBuy.setBuyQty((param.getCancelQty() * -1));
        claimStockBuy.setBuyStatus(StockStatus.COMPLETE.getCode());
        claimStockBuy.setRemainChgYn(stockSell.getUseYn());
        claimStockBuy.setClaimBundleNo(param.getClaimBundleNo());
        claimStockBuy.setRegDt(today);
        claimStockBuy.setChgDt(today);
        return claimStockBuy;
    }
}
