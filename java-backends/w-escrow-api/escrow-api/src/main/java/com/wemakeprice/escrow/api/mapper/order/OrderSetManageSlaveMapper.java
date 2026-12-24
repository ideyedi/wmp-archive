package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowSlaveConnection;
import com.wemakeprice.escrow.common.dto.order.manage.OrderSetManage;

import java.util.List;

@EscrowSlaveConnection
public interface OrderSetManageSlaveMapper {
    // Select
    OrderSetManage selectOrderSetManage(OrderSetManage orderSetManage);

    // Select List
    List<OrderSetManage> selectOrderSetManageList(List setCdList);
}