package com.wemakeprice.api.order.helper.create.assertion;

import com.wemakeprice.escrow.api.mapper.order.OrderMapper;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class OrderProdAssert {
    @Autowired
    private OrderMapper orderMapper;

    public void isNormal(long bundleNo, long purchaseNo) {
        List<OrderProd> savedOrderProds = orderMapper.selectOrderProd(purchaseNo);
        assertThat(savedOrderProds).isNotEmpty();

        savedOrderProds.forEach(savedOrderProd -> {
            assertThat(savedOrderProd.getPurchaseNo()).isEqualTo(purchaseNo);
            assertThat(savedOrderProd.getBundleNo()).isEqualTo(bundleNo);

            List<OrderOpt> savedOrderOpts = orderMapper.selectOrderOpt(savedOrderProd.getOrderNo());
            assertThat(savedOrderOpts).isNotEmpty();

            savedOrderOpts.forEach(savedOrderOpt -> {
                assertThat(savedOrderOpt.getOrderNo()).isEqualTo(savedOrderProd.getOrderNo());
                assertThat(savedOrderOpt.getStockBuyNo()).isGreaterThan(0); // 체크해야 할가?
            });
        });
    }
}
