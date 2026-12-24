package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowSlaveConnection;
import org.apache.ibatis.annotations.Param;

@EscrowSlaveConnection
public interface ClaimSlaveMapper {

    /**
     * 주문취소 대상 상품의 prod_type 조회
     * @param bundleNo
     * @param prodNo
     * @return
     */
    String selectSlaveOrderCancelProdType(@Param("bundleNo") long bundleNo, @Param("prodNo") long prodNo);

}
