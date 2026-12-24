package com.wemakeprice.order.builder.create;

import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import org.assertj.core.util.Lists;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class OrderProdBuilder {
    private long productNo = 333L;
    private int prodQty = 1;
    private String prodType;

    private List<OrderOpt> orderOpt = Lists.newArrayList(OrderOptBuilder.anOrderOpt().build());

    public static OrderProdBuilder anOrderProd() {
        return new OrderProdBuilder();
    }

    public OrderProdBuilder withProductNo(long productNo) {
        this.productNo = productNo;
        return this;
    }

    public OrderProdBuilder withOrderOpt(OrderOptBuilder... orderOpts) {
        this.orderOpt = Arrays.asList(orderOpts).stream().map(OrderOptBuilder::build).collect(Collectors.toList());
        return this;
    }

    public OrderProdBuilder withProdQty(int prodQty) {
        this.prodQty = prodQty;
        return this;
    }

    public OrderProdBuilder withProdType(String prodType) {
        this.prodType = prodType;
        return this;
    }

    public OrderProd build() {
        OrderProd result = new OrderProd();
        result.setProdNo(productNo);
        result.setOrderOpt(orderOpt);
        result.setProdQty(prodQty);
        result.setProdType(prodType);
        return result;
    }

}
