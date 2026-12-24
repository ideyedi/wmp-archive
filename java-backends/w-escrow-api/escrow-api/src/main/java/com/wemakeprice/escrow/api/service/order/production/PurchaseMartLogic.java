package com.wemakeprice.escrow.api.service.order.production;

import com.wemakeprice.escrow.api.config.db.construct.TransactionManagerName;
import com.wemakeprice.escrow.api.service.order.product.DataProcessService;
import com.wemakeprice.escrow.common.dto.order.production.PurchaseMart;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class PurchaseMartLogic {

    @Autowired
    private DataProcessService dataProcessService;

    /**
     * 1. 마트정보 생성
     * */
    @Transactional(value = TransactionManagerName.ESCROW, isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public void createPurchaseMart(PurchaseMart purchaseMart, long purchaseNo) {
        purchaseMart.setPurchaseNo(purchaseNo);
        dataProcessService.createPurchaseMart(purchaseMart);
    }
}
