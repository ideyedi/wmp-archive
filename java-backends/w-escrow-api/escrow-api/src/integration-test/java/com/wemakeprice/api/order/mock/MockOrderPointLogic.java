package com.wemakeprice.api.order.mock;

import com.wmp.point.adapter.UseTransactionData;
import com.wmp.point.dto.UsePointDTO;

public class MockOrderPointLogic {

    private ThreadLocal<Long> usedPoint = new ThreadLocal<>();

    public UseTransactionData usePointProcess(long mid, long usePoint, long purchaseNo) throws Exception {
        UseTransactionData result = new UseTransactionData();
        result.setTransactionId(purchaseNo);
        usedPoint.set(usePoint);
        return result;
    }

    public UsePointDTO userPointCommit(UseTransactionData useTransactionData) throws Exception {
        UsePointDTO result = new UsePointDTO();
        result.setUsedPrice(String.valueOf(usedPoint.get()));
        return result;
    }
}
