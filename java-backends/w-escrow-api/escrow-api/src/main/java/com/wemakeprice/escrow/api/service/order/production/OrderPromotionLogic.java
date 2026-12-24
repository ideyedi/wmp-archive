package com.wemakeprice.escrow.api.service.order.production;

import com.wemakeprice.escrow.api.config.db.construct.TransactionManagerName;
import com.wemakeprice.escrow.api.service.order.product.DataProcessService;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class OrderPromotionLogic {

    @Autowired
    private DataProcessService dataProcessService;

    /**
     * 주문관련 테이블 저장
     * 프로모션 정보 저장
     */
    @Transactional(value = TransactionManagerName.ESCROW, isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public void createOrderPromotion(List<Bundle> bundleList,  Map<Long, Prod> prodMapApi) {
        for (Bundle bundle : bundleList) {
            for (OrderProd orderProd : bundle.getOrderProdList()) {
                createPromotion(orderProd, prodMapApi.get(orderProd.getProdNo()));
            }
        }
    }

    /**
     * 프로모션 저장
     * @param orderProd
     * @param prod
     */
    private void createPromotion(OrderProd orderProd, Prod prod) {
        if (prod.getMartProdBranch() == null || MapUtils.isEmpty(prod.getMartProdBranch().getPromotions())) {
            return;
        }
        dataProcessService.createOrderPromotion(prod.getMartProdBranch().getPromotions(), orderProd.getOrderNo());
    }
}
