package com.wemakeprice.api.order.helper.create.assertion;

import com.wemakeprice.escrow.api.mapper.order.ShippingMapper;
import com.wemakeprice.escrow.common.dto.ship.ShipMng;
import com.wemakeprice.escrow.common.dto.ship.Shipping;
import org.springframework.beans.factory.annotation.Autowired;

import static com.wemakeprice.escrow.common.Constants.PROD_SHIP_METHOD_KP;
import static com.wemakeprice.escrow.common.Constants.PROD_SHIP_METHOD_TI;
import static com.wemakeprice.escrow.common.Constants.SHIP_STATUS_D1;
import static com.wemakeprice.escrow.common.Constants.SHIP_STATUS_NN;
import static org.assertj.core.api.Assertions.assertThat;

public class ShippingAssert {

    @Autowired
    private ShippingMapper mapper;

    public void is_파트너_택배배송_결제완료(long bundleNo, long mid) {
        Shipping savedShipping = mapper.selectShippingByBundleNo(bundleNo);
        assertThat(savedShipping).isNotNull();
        assertThat(savedShipping.getBundleNo()).isEqualTo(bundleNo);
        assertThat(savedShipping.getPartnerId()).isNotBlank(); //어디서 넣어주는 값?
        assertThat(savedShipping.getShipMng()).isEqualTo(ShipMng.PARTNER.getCode());
        assertThat(savedShipping.getShipMethod()).isEqualTo(PROD_SHIP_METHOD_KP);
        assertThat(savedShipping.getShipAddrNo()).isGreaterThan(0);
        assertThat(savedShipping.getShipStatus()).isEqualTo(SHIP_STATUS_D1);
        assertThat(savedShipping.getMid()).isEqualTo(mid);
    }

    public void is_파트너_택배배송_배송대기(long bundleNo, long mid) {
        Shipping savedShipping = mapper.selectShippingByBundleNo(bundleNo);
        assertThat(savedShipping).isNotNull();
        assertThat(savedShipping.getBundleNo()).isEqualTo(bundleNo);
        assertThat(savedShipping.getPartnerId()).isNotBlank();
        assertThat(savedShipping.getShipMng()).isEqualTo(ShipMng.PARTNER.getCode());
        assertThat(savedShipping.getShipMethod()).isEqualTo(PROD_SHIP_METHOD_KP);
        assertThat(savedShipping.getShipAddrNo()).isGreaterThan(0);
        assertThat(savedShipping.getShipStatus()).isEqualTo(SHIP_STATUS_NN);
        assertThat(savedShipping.getMid()).isEqualTo(mid);
    }

    public void is_파트너_E티켓_배송대기(long bundleNo, long mid) {
        Shipping savedShipping = mapper.selectShippingByBundleNo(bundleNo);
        assertThat(savedShipping).isNotNull();
        assertThat(savedShipping.getBundleNo()).isEqualTo(bundleNo);
        assertThat(savedShipping.getPartnerId()).isNotBlank();
        assertThat(savedShipping.getShipMng()).isEqualTo(ShipMng.PARTNER.getCode());
        assertThat(savedShipping.getShipMethod()).isEqualTo(PROD_SHIP_METHOD_TI);
        assertThat(savedShipping.getShipAddrNo()).isGreaterThan(0);
        assertThat(savedShipping.getShipStatus()).isEqualTo(SHIP_STATUS_NN);
        assertThat(savedShipping.getMid()).isEqualTo(mid);
    }
}
