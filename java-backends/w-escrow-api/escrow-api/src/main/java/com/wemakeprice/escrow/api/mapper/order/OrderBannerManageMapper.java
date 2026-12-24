package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowSlaveConnection;
import com.wemakeprice.escrow.common.dto.order.OrderBannerManage;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@EscrowSlaveConnection
public interface OrderBannerManageMapper {
    /**
     * 주문 배너 조회
     * @Param deviceType
     * @Param displayArea
     * @return
     */
    List<OrderBannerManage> selectOrderBannerList(@Param("deviceType") String deviceType, @Param("displayAreas") List<String> displayAreas);
}
