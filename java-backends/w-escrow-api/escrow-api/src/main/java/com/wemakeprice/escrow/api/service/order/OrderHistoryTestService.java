package com.wemakeprice.escrow.api.service.order;

import java.util.Map;

@Deprecated
public interface OrderHistoryTestService {

    Map<String, Object> updateOrderCompleteDt(long purchaseNo, int month, boolean isMoreDay) throws Exception;
    Map<String, Object> updateOrderCompleteDtRestore(long purchaseNo) throws Exception;
}