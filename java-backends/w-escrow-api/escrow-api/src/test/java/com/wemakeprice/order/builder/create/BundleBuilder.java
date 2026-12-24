package com.wemakeprice.order.builder.create;

import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.ship.Shipping;
import com.wemakeprice.escrow.common.dto.ship.ShippingAddress;
import org.assertj.core.util.Lists;

import java.util.List;

public class BundleBuilder {
    private long bundleNo = 102L;
    private List<OrderProd> orderProdList;
    private ShippingAddress shippingAddress;
    private Shipping shipping;

    public static BundleBuilder aBundle() {
        return new BundleBuilder();
    }

    public BundleBuilder withBundleNo(long bundleNo) {
        this.bundleNo = bundleNo;
        return this;
    }

    public BundleBuilder withOrderProd(OrderProd... orderProds) {
        this.orderProdList = Lists.newArrayList(orderProds);
        return this;
    }

    public BundleBuilder withShippingAddressNo(long shippingAddressNo) {
        shippingAddress = new ShippingAddress();
        shippingAddress.setShipAddrNo(shippingAddressNo);
        return this;
    }

    public BundleBuilder withShipping(Shipping shipping) {
        this.shipping = shipping;
        return this;
    }

    public Bundle build() {
        Bundle bundle = new Bundle();
        bundle.setBundleNo(bundleNo);
        bundle.setOrderProdList(orderProdList);
        bundle.setShippingAddress(shippingAddress);
        bundle.setShipping(shipping);
        return bundle;
    }

}
