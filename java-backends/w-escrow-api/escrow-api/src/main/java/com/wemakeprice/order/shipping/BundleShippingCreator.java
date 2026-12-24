package com.wemakeprice.order.shipping;

import com.wemakeprice.escrow.api.mapper.order.ShippingMapper;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.prod.ShipMethod;
import com.wemakeprice.escrow.common.dto.ship.Shipping;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import lombok.AllArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Component;

import static com.wemakeprice.escrow.common.Constants.Y;

@AllArgsConstructor
@Component
public class BundleShippingCreator {
    static final String INIT_SHIP_STATUS = "NN";

    private ShippingMapper shippingMapper;

    Shipping create(Bundle bundle, OrderRequest request) {
        Shipping shipping = toShipping(bundle, request);
        shippingMapper.createShipping(shipping);
        return shipping;
    }

    Shipping toShipping(Bundle bundle, OrderRequest request) {
        Shipping shipping = new Shipping();
        shipping.setBundleNo(bundle.getBundleNo());
        shipping.setMid(request.getMid());
        shipping.setShipAddrNo(bundle.getShippingAddress().getShipAddrNo());
        shipping.setShipStatus(INIT_SHIP_STATUS);
        shipping.setRegDt(DateTimeUtils.getToday());
        shipping.setChgId(String.valueOf(request.getMid()));
        shipping.setChgDt(DateTimeUtils.getToday());

        Prod representativeProduct = request.getProduct(bundle.getOrderProdList().get(0).getProdNo());

        shipping.setShipMethod(representativeProduct.getShipMethod());
        shipping.setPartnerId(representativeProduct.getBasic().getPartnerId());
        shipping.setShipMng(representativeProduct.getShip().getShipMng());
        shipping.setWarehouse(representativeProduct.getShip().getWarehouse());

        ShipMethod shipMethod = representativeProduct.getShip().getShipMethodType();
        /** 해외배송약관동의 및 통관부호 저장(해외배송상품만) **/
        if (shipMethod != null && shipMethod.isOversea()) {
            shipping.setConfirmOverseaYn(Y);
            shipping.setPersonalOverseaNo(request.getPersonalOverseaNo());
        } else {
            shipping.setConfirmOverseaYn(StringUtils.EMPTY);
            shipping.setPersonalOverseaNo(StringUtils.EMPTY);
        }
        return shipping;
    }

}
