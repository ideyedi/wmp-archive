package com.wemakeprice.escrow.api.service.order;

import com.wemakeprice.escrow.common.dto.order.OrderMemberExtInfo;

public interface OrderMemberExtService {

    int createOrderMemberExtInfo(OrderMemberExtInfo orderMemberExtInfo) throws Exception;

    OrderMemberExtInfo getOrderMemberExtInfo(long mid) throws Exception;

}
