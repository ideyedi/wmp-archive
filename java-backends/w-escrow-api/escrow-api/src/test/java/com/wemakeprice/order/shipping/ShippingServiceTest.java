package com.wemakeprice.order.shipping;

import com.wemakeprice.HttpRequestHelper;
import com.wemakeprice.escrow.api.mapper.order.ShippingMapper;
import com.wemakeprice.escrow.api.service.order.production.OrderDateProcess;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.ship.Shipping;
import com.wemakeprice.escrow.common.dto.ship.ShippingAddress;
import com.wemakeprice.order.builder.create.OrderProdBuilder;
import com.wemakeprice.order.builder.product.OptionBuilder;
import com.wemakeprice.order.builder.product.ProductBuilder;
import com.wemakeprice.order.product.ProductType;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static com.wemakeprice.escrow.api.service.order.production.request.OrderRequestBuilder.anOrderRequest;
import static com.wemakeprice.order.builder.create.BundleBuilder.aBundle;
import static com.wemakeprice.order.builder.create.OrderProdBuilder.anOrderProd;
import static com.wemakeprice.order.builder.create.PaymentBuilder.aPayment;
import static com.wemakeprice.order.builder.create.PaymentOrderBuilder.aPaymentOrder;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class ShippingServiceTest {
    @InjectMocks
    private ShippingService shippingService;

    @Mock
    private ShippingMapper shippingMapper;

    @Mock
    private ShippingAddressCreator shippingAddressCreator;

    @Mock
    private BundleShippingCreator bundleShippingCreator;

    @Mock
    private OrderDateProcess orderDateProcess;

    @Before
    public void setup() {
        HttpRequestHelper.createWeMakePriceAppRequest();
    }

    @Test
    public void testCreate() {
        long mid = 100L;
        ShippingAddress shippingAddress = new ShippingAddress();
        HttpRequestHelper.createWeMakePriceAppRequest();
        OrderRequest orderRequest = anOrderRequest().withMid(mid).withBundles(aBundle().withBundleNo(1).withOrderProd(OrderProdBuilder.anOrderProd().withProductNo(1L).build())
                , aBundle().withBundleNo(2).withOrderProd(OrderProdBuilder.anOrderProd().withProductNo(2).build()))
            .withProducts(ProductBuilder.aProduct().withProductNo(1L).withOption(OptionBuilder.anOption().optionUse(false)).build()
                , ProductBuilder.aProduct().withProductNo(2L).withOption(OptionBuilder.anOption().optionUse(false)).build()).build();
        orderRequest.setShippingAddress(shippingAddress);
        Bundle bundle1 = orderRequest.getBundleList().get(0);
        Bundle bundle2 = orderRequest.getBundleList().get(1);

        ShippingAddress newShippingAddress = new ShippingAddress();
        given(shippingAddressCreator.create(shippingAddress, mid)).willReturn(newShippingAddress);

        Shipping shipping1 = new Shipping();
        given(bundleShippingCreator.create(bundle1, orderRequest)).willReturn(shipping1);

        Shipping shipping2 = new Shipping();
        given(bundleShippingCreator.create(bundle2, orderRequest)).willReturn(shipping2);

        shippingService.create(orderRequest);

        assertThat(bundle1.getShippingAddress()).isEqualTo(newShippingAddress);
        assertThat(bundle2.getShippingAddress()).isEqualTo(newShippingAddress);
        assertThat(bundle1.getShipping()).isEqualTo(shipping1);
        assertThat(bundle2.getShipping()).isEqualTo(shipping2);
    }

    @Test
    public void testComplete() {
        long bundleNo = 121L;
        String paymentCompletedDt = "completedDt";
        String originShipDt = "originShipDt";

        Bundle bundle = aBundle().withBundleNo(bundleNo)
                .withOrderProd(anOrderProd().build())
                .withShipping(new Shipping())
                .build();
        PaymentOrder paymentOrder = aPaymentOrder()
                .withBundles(bundle)
                .withPayment(aPayment().completedDt(paymentCompletedDt))
                .build();

        given(orderDateProcess.getOriginShipDt(bundle)).willReturn(originShipDt);

        shippingService.complete(paymentOrder);

        ArgumentCaptor<Shipping> argumentCaptor = ArgumentCaptor.forClass(Shipping.class);
        verify(shippingMapper).updateShipping(argumentCaptor.capture());

        Shipping updated = argumentCaptor.getValue();
        assertThat(updated.getShipStatus()).isEqualTo("D1");
        assertThat(updated.getChgDt()).isNotBlank();
        assertThat(updated.getPaymentCompletedDt()).isEqualTo(paymentCompletedDt);
        assertThat(updated.getOriginShipDt()).isEqualTo(originShipDt);
    }

    @Test
    public void testComplete_local() {
        long bundleNo = 121L;

        Bundle bundle = aBundle().withBundleNo(bundleNo)
                .withOrderProd(anOrderProd().withProdType(ProductType.LOCAL.getCode()).build())
                .withShipping(new Shipping())
                .build();
        PaymentOrder paymentOrder = aPaymentOrder()
                .withBundles(bundle)
                .build();

        shippingService.complete(paymentOrder);

        ArgumentCaptor<Shipping> argumentCaptor = ArgumentCaptor.forClass(Shipping.class);
        verify(shippingMapper).updateShipping(argumentCaptor.capture());

        Shipping updated = argumentCaptor.getValue();
        assertThat(updated.getShipStatus()).isEqualTo("D2");
    }
}
