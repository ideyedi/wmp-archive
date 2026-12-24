package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.common.dto.order.OrderMemberExtInfo;

/**
 * Created on 2019. 4. 15
 */
@EscrowMasterConnection
public interface OrderMemberExtInfoMapper {

    int createOrderMemberExtInfo(OrderMemberExtInfo orderMemberExtInfo);
}
