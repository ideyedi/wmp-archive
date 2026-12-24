package com.wemakeprice.escrow.api.service.order.realtime;

import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequestBuilder;
import com.wemakeprice.escrow.api.util.AppPlatformUtils;
import com.wemakeprice.escrow.common.dto.order.AppPlatform;
import com.wemakeprice.order.builder.product.ProductBuilder;
import java.util.Arrays;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.MockedStatic;
import org.mockito.junit.MockitoJUnitRunner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mockStatic;

@RunWith(MockitoJUnitRunner.class)
public class RealTimeCheckManagerTest {

    @InjectMocks
    private RealTimeCheckManager realTimeCheckManager;

    private static MockedStatic<AppPlatformUtils> appPlatformUtils;

    @Before
    public void setUp() {
        appPlatformUtils = mockStatic(AppPlatformUtils.class);
    }

    @After
    public void close() {
        appPlatformUtils.close();
    }

    @Test
    public void test_getWmpBasedPartnerIds() {
        given(AppPlatformUtils.getAppPlatform()).willReturn(AppPlatform.WMP);

        OrderRequest request = OrderRequestBuilder.anOrderRequest().withProducts(
            ProductBuilder.aProduct().withProductNo(1234L).withPartnerId("gsshopapi").build(),
            ProductBuilder.aProduct().withProductNo(2234L).withPartnerId("escrow").build(),
            ProductBuilder.aProduct().withProductNo(3234L).withPartnerId("gsshopapi").build(),
            ProductBuilder.aProduct().withProductNo(4234L).withPartnerId("123512351").build()
        ).build();

        List<String> partnerIds = realTimeCheckManager.getWmpBasedPartnerIds(request);

        assertThat(partnerIds).isNotEmpty()
            .isEqualTo(Arrays.asList("escrow", "123512351"));
    }

    @Test
    public void test_getPartnerBasedPartnerIds() {
        given(AppPlatformUtils.getAppPlatform()).willReturn(AppPlatform.WMP);

        OrderRequest request = OrderRequestBuilder.anOrderRequest().withProducts(
            ProductBuilder.aProduct().withProductNo(1234L).withPartnerId("gsshopapi").build(),
            ProductBuilder.aProduct().withProductNo(2234L).withPartnerId("cjoshopping").build(),
            ProductBuilder.aProduct().withProductNo(3234L).withPartnerId("gsshopapi").build(),
            ProductBuilder.aProduct().withProductNo(4234L).withPartnerId("123512351").build()
        ).build();

        List<String> partnerIds = realTimeCheckManager.getPartnerBasedPartnerIds(request);

        assertThat(partnerIds).isNotEmpty()
            .isEqualTo(Arrays.asList("gsshopapi", "cjoshopping"));
    }
}
