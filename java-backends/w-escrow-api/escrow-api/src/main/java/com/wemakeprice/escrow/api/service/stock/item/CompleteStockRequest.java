package com.wemakeprice.escrow.api.service.stock.item;

import com.wemakeprice.escrow.common.util.DateTimeUtils;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Set;

@AllArgsConstructor
@Getter
public class CompleteStockRequest {
    private Set<Long> stockBuyNos;
    private String completeDate;

    public static CompleteStockRequest create(Set<Long> stockBuyNos) {
        return new CompleteStockRequest(stockBuyNos, DateTimeUtils.getToday());
    }

    public String getStatus() {
        return StockStatus.COMPLETE.getCode();
    }
}
