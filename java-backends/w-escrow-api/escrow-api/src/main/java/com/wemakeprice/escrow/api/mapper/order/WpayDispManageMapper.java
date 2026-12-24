package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowSlaveConnection;
import com.wemakeprice.escrow.common.dto.order.payment.WPayEvent;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@EscrowSlaveConnection
public interface WpayDispManageMapper {

    /**
     * 위메프페이 이벤트
     *
     * @param platform
     * @return
     */
    List<WPayEvent> selectWpayEvent(@Param("platform") String platform);
}
