package com.wemakeprice.escrow.common.dto.order.production;


import org.assertj.core.util.Lists;
import org.junit.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;


public class OrderProdTest {

    @Test
    public void orderProd_getOrderPrice() {

        long prodPrice = 10000;
        int prodQty = 100;

        OrderProd orderProd = new OrderProd();

        orderProd.setProdPrice(prodPrice);
        orderProd.setProdQty(prodQty);

        OrderOpt orderOpt1 = new OrderOpt();
        orderOpt1.setOptPrice(321);
        orderOpt1.setOptQty(15);

        OrderOpt orderOpt2 = new OrderOpt();
        orderOpt2.setOptPrice(-272);
        orderOpt2.setOptQty(23);

        OrderOpt orderOpt3 = new OrderOpt();
        orderOpt3.setOptPrice(475);
        orderOpt3.setOptQty(11);

        OrderOpt orderOpt4 = new OrderOpt();
        orderOpt3.setOptPrice(513);
        orderOpt3.setOptQty(17);

        OrderOpt orderOpt5 = new OrderOpt();
        orderOpt3.setOptPrice(-6231);
        orderOpt3.setOptQty(34);

        List<OrderOpt> optList = Lists.newArrayList(
                orderOpt1, orderOpt2, orderOpt3
        );

        orderProd.setOrderOpt(optList);

        assertThat(orderProd.getOrderPrice()).isEqualTo(getOptSalePrice(prodPrice, orderOpt1) + getOptSalePrice(prodPrice, orderOpt2)
                + getOptSalePrice(prodPrice, orderOpt3) + getOptSalePrice(prodPrice, orderOpt4) + getOptSalePrice(prodPrice, orderOpt5));
    }

    private long getOptSalePrice(long prodPrice, OrderOpt orderOpt) {
        return (prodPrice + orderOpt.getOptPrice()) * orderOpt.getOptQty();
    }
}
