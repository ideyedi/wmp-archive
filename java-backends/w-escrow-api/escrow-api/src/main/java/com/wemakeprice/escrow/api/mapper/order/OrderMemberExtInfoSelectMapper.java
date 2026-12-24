package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowSlaveConnection;
import com.wemakeprice.escrow.common.dto.order.OrderMemberExtInfo;
import org.apache.ibatis.annotations.Param;

/**
 * Created by we on 2017- 2- 14.
 */
@EscrowSlaveConnection
public interface OrderMemberExtInfoSelectMapper {

    /**
     * 고객의 중복 주문 여부를 확인한다.
     * @param mid
     * @return
     */
    OrderMemberExtInfo selectOrderMemberExtInfo(@Param("mid") long mid);
}
