package com.wemakeprice.escrow.api.service.order.realtime;

import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import java.util.List;

public interface RealTimeCheckService {

    void check(OrderRequest request, List<String> partnerIds) throws Exception;
}
