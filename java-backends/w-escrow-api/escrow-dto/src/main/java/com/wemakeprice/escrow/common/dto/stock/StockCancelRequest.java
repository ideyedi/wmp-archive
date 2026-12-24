package com.wemakeprice.escrow.common.dto.stock;

import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class StockCancelRequest {
    private long purchaseNo;
    private String buyStatus;
    private String chgDt;
    List<OrderProd> orderProdList;

    public static StockCancelRequest create(long purchaseNo, String buyStatus, String chgDt) {
        StockCancelRequest stockCancelRequest = new StockCancelRequest();
        stockCancelRequest.setPurchaseNo(purchaseNo);
        stockCancelRequest.setBuyStatus(buyStatus);
        stockCancelRequest.setChgDt(chgDt);
        return stockCancelRequest;
    }
}
