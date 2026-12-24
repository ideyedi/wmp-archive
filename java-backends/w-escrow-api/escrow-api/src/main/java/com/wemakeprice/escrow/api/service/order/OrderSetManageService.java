package com.wemakeprice.escrow.api.service.order;


import com.wemakeprice.escrow.common.dto.order.manage.OrderSetManage;

import java.util.List;

public interface OrderSetManageService {

    OrderSetManage selectOrderSetManage(OrderSetManage orderSetManage) throws Exception;

    List<OrderSetManage> selectOrderSetManageList(List<String> setCdList) throws Exception;

}
