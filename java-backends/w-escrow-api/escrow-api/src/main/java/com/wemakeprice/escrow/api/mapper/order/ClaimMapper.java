package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.common.dto.claim.ClaimOrderCancelStatus;

import org.apache.ibatis.annotations.Param;

import java.util.List;

@EscrowMasterConnection
public interface ClaimMapper {


    /**
     * 주문취소시 결제상태를 조회합니다.
     * @return
     */
    ClaimOrderCancelStatus selectOrderCancelPaymentStatus(@Param("purchaseNo") long purchaseNo, @Param("mid") long mid);
    /**
     * 주문취소시 배송상태를 조회합니다.
     * @return
     */
    ClaimOrderCancelStatus selectOrderCancelShipStatus(@Param("bundleNo") long bundleNo, @Param("mid") long mid, @Param("cancelableShipStatusList") List cancelableShipStatusList);

}
