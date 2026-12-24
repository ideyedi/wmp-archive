package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowSlaveConnection;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;

import java.util.List;

@EscrowSlaveConnection
public interface OrderProdSlaveMapper {
    List<OrderProd> selectOrderProdByPurchaseNo(long purchaseNo);
}
