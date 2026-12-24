package com.wemakeprice.order.shipping;

import com.wemakeprice.HttpRequestHelper;
import com.wemakeprice.escrow.api.mapper.order.ShippingMapper;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.prod.ShipMethod;
import com.wemakeprice.escrow.common.dto.ship.Shipping;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static com.wemakeprice.escrow.api.service.order.production.request.OrderRequestBuilder.anOrderRequest;
import static com.wemakeprice.order.builder.create.BundleBuilder.aBundle;
import static com.wemakeprice.order.builder.create.OrderProdBuilder.anOrderProd;
import static com.wemakeprice.order.builder.product.ProductBuilder.aProduct;
import static com.wemakeprice.order.builder.product.ShipBuilder.aShip;
import static com.wemakeprice.order.shipping.BundleShippingCreator.INIT_SHIP_STATUS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class BundleShippingCreatorTest {

    @InjectMocks
    private BundleShippingCreator creator;

    @Mock
    private ShippingMapper shippingMapper;

    @Before
    public void setup() {
        HttpRequestHelper.createWeMakePriceAppRequest();
    }

    @Test
    public void testCreate() {
        long bundleNo = 102L;
        long mid = 111L;
        long shippingAddressNo = 9001L;
        long productNo = 121L;

        Bundle bundle = aBundle()
                .withBundleNo(bundleNo)
                .withOrderProd(anOrderProd().withProductNo(productNo).build())
                .withShippingAddressNo(shippingAddressNo).build();

        Prod product = aProduct().withProductNo(productNo).withShip(
                aShip().shipMethod("shipMethod").shipMng("W").warehouseInside("inside")).build();

        OrderRequest request = anOrderRequest().withMid(mid)
                .withProducts(product)
                .build();
        request.setPersonalOverseaNo("personal");

        Shipping shipping = creator.create(bundle, request);

        assertThat(shipping.getBundleNo()).isEqualTo(bundleNo);
        assertThat(shipping.getMid()).isEqualTo(mid);
        assertThat(shipping.getShipAddrNo()).isEqualTo(shippingAddressNo);
        assertThat(shipping.getShipStatus()).isEqualTo(INIT_SHIP_STATUS);
        assertThat(shipping.getRegDt()).isNotBlank();
        assertThat(shipping.getChgDt()).isNotBlank();
        assertThat(shipping.getChgId()).isEqualTo(String.valueOf(mid));

        assertThat(shipping.getShipMethod()).isEqualTo("shipMethod");
        assertThat(shipping.getShipMng()).isEqualTo("W");
        assertThat(shipping.getWarehouse()).isEqualTo("inside");
        assertThat(shipping.getConfirmOverseaYn()).isEmpty();
        assertThat(shipping.getPersonalOverseaNo()).isEmpty();


        verify(shippingMapper).createShipping(shipping);
    }

    @Test
    public void testCreate_oversea() {
        long productNo = 121L;

        Bundle bundle = aBundle()
                .withOrderProd(anOrderProd().withProductNo(productNo).build())
                .withShippingAddressNo(11L)
                .build();

        Prod product = aProduct().withProductNo(productNo).withShip(
                aShip().shipMethod(ShipMethod.OVERSEA_PARCEL.getCode()).shipMng("shipMng").warehouseInside("inside")).build();

        OrderRequest request = anOrderRequest()
                .withProducts(product)
                .build();
        request.setPersonalOverseaNo("personal");

        Shipping shipping = creator.create(bundle, request);

        assertThat(shipping.getShipMethod()).isEqualTo(ShipMethod.OVERSEA_PARCEL.getCode());
        assertThat(shipping.getConfirmOverseaYn()).isEqualTo("Y");
        assertThat(shipping.getPersonalOverseaNo()).isEqualTo("personal");
    }

}