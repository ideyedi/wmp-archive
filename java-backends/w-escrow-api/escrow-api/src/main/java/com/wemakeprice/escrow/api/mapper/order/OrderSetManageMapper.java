package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.common.dto.order.manage.OrderSetManage;

import java.util.List;

@EscrowMasterConnection
public interface OrderSetManageMapper {
    // Select
    OrderSetManage selectOrderSetManage(OrderSetManage orderSetManage);

    // Select List
    List<OrderSetManage> selectOrderSetManageList(List setCdList);
}