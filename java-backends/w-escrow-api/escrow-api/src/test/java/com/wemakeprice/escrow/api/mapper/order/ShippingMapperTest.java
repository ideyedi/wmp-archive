package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.AbstractRepositoryTest;
import com.wemakeprice.escrow.common.dto.ship.Shipping;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

public class ShippingMapperTest extends AbstractRepositoryTest {
    @Autowired
    private ShippingMapper shippingMapper;

    @Test
    public void testCreateShipping() {
        long bundleNo = 1065L;

        //D1
        Shipping shipping = shippingMapper.selectShippingByBundleNo(bundleNo);
        assertThat(shipping.getShipStatus()).isEqualTo("D1");

        shipping.setPaymentCompletedDt(DateTimeUtils.getToday());
        shipping.setChgDt(DateTimeUtils.getToday());
        shipping.setShipStatus("D2");
        shipping.setPaymentCompletedDt(DateTimeUtils.getToday());

        shippingMapper.updateShipping(shipping);

        shipping = shippingMapper.selectShippingByBundleNo(bundleNo);
        assertThat(shipping.getShipStatus()).isEqualTo("D2");
        assertThat(shipping.getPaymentCompletedDt()).isNotBlank();
    }

    @Test
    public void testComplete() {

        Shipping shipping = new Shipping();
        shipping.setShipNo(558L);
        shipping.setShipStatus("D2");
        shipping.setChgDt("2020-02-01 12:11:00.0");
        shipping.setPaymentCompletedDt("2020-02-03 12:11:00.0");
        shipping.setOriginShipDt("2020-03-03 12:11:00.0");

        shippingMapper.updateShipping(shipping);

        Shipping updated = shippingMapper.selectShippingByShipNo(shipping.getShipNo());
        assertThat(updated.getShipNo()).isEqualTo(shipping.getShipNo());
        assertThat(updated.getShipStatus()).isEqualTo(shipping.getShipStatus());
        assertThat(updated.getChgDt()).isEqualTo(shipping.getChgDt());
        assertThat(updated.getPaymentCompletedDt()).isEqualTo(shipping.getPaymentCompletedDt());
        assertThat(updated.getOriginShipDt()).isEqualTo(shipping.getOriginShipDt());
    }
}
