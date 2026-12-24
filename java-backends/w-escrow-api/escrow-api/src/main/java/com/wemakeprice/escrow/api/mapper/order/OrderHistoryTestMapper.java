package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;

import java.util.Map;

@Deprecated
@EscrowMasterConnection
public interface OrderHistoryTestMapper {

    // 재구매 결제완료일 변경
    int updateOrderCompleteDt(Map<String, Object> parameterMap);
    // 재구매 결제완료일 원복
    int updateOrderCompleteDtRestore(long purchaseNo);
}