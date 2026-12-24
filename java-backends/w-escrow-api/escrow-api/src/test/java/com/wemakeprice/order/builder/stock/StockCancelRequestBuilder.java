package com.wemakeprice.order.builder.stock;

import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.stock.StockCancelRequest;
import com.wemakeprice.escrow.common.util.DateTimeUtils;

import java.util.List;

public class StockCancelRequestBuilder {

    private long purchaseNo = 30L;
    private String buyStatus = "F7";   // F7: 마이페이지 취소, F8: 무통장입금만료 취소
    private String chgDt = DateTimeUtils.getToday();
    List<OrderProd> orderProdList;

    public static StockCancelRequestBuilder aStockCancelRequest() {
        return new StockCancelRequestBuilder();
    }

    public StockCancelRequestBuilder withPurchaseNo(long purchaseNo) {
        this.purchaseNo = purchaseNo;
        return this;
    }

    public StockCancelRequestBuilder withBuyStatus(String buyStatus) {
        this.buyStatus = buyStatus;
        return this;
    }

    public StockCancelRequestBuilder withProdList(List<OrderProd> orderProdList) {
        this.orderProdList = orderProdList;
        return this;
    }

    public StockCancelRequest build() {

        StockCancelRequest stockCancelRequest = new StockCancelRequest();
        stockCancelRequest.setPurchaseNo(this.purchaseNo);
        stockCancelRequest.setBuyStatus(this.buyStatus);
        stockCancelRequest.setChgDt(this.chgDt);
        stockCancelRequest.setOrderProdList(this.orderProdList);
        return stockCancelRequest;
    }

}
