package com.wemakeprice.escrow.api.service.order.realtime;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequestBuilder;
import com.wemakeprice.escrow.api.service.slave.order.OrderPartnerRealTimeSlaveService;
import com.wemakeprice.escrow.api.util.AppPlatformUtils;
import com.wemakeprice.escrow.common.dto.order.AppPlatform;
import com.wemakeprice.escrow.common.dto.realtime.PartnerStockMapping;
import java.util.Collections;
import java.util.List;
import org.assertj.core.util.Lists;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.MockitoJUnitRunner;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.ORDER_CREATE_ERROR_5118;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.ORDER_CREATE_ERROR_5119;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mockStatic;

@RunWith(MockitoJUnitRunner.class)
public class OrderRealTimeCheckServiceWmpTest {

    @Mock
    private RealTimeCheckServiceWmp realTimeCheckServiceWmp;

    @Mock
    private OrderPartnerRealTimeSlaveService orderPartnerRealTimeSlaveService;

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
    public void 실시간재고체크_연동실패() throws Exception {
        given(AppPlatformUtils.getAppPlatform()).willReturn(AppPlatform.WMP);

        OrderRequest orderRequest = OrderRequestBuilder.anOrderRequest().build();
        List<String> partnerIds = Collections.emptyList();

        doThrow(new InvalidRequestParameterException(ORDER_CREATE_ERROR_5118, ORDER_CREATE_ERROR_5118.getMessage()))
            .when(realTimeCheckServiceWmp).check(orderRequest, partnerIds);

        assertThatThrownBy(() -> realTimeCheckServiceWmp.check(orderRequest, partnerIds))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(ORDER_CREATE_ERROR_5118.getMessage());
    }

    @Test
    public void 실시간재고체크_타임아웃실패() throws Exception {
        given(AppPlatformUtils.getAppPlatform()).willReturn(AppPlatform.WMP);

        OrderRequest orderRequest = OrderRequestBuilder.anOrderRequest().build();
        List<String> partnerIds = Collections.emptyList();

        doThrow(new InvalidRequestParameterException(ORDER_CREATE_ERROR_5119, ORDER_CREATE_ERROR_5119.getMessage()))
            .when(realTimeCheckServiceWmp).check(orderRequest, partnerIds);

        assertThatThrownBy(() -> realTimeCheckServiceWmp.check(orderRequest, partnerIds))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(ORDER_CREATE_ERROR_5119.getMessage());
    }

    @Test
    public void 실시간재고체크_업체명() {
        given(orderPartnerRealTimeSlaveService.selectOrderRealTimeMappingUrl(Lists.newArrayList("escrow")))
            .willReturn(Lists.newArrayList(aPartnerStockMappingBuilder()));
        PartnerStockMapping result = orderPartnerRealTimeSlaveService.selectOrderRealTimeMappingUrl(Lists.newArrayList("escrow")).get(0);

        assertThat(result).isNotNull();
        assertThat(result.getPartnerNm()).isEqualTo("에스크로");
    }

    private PartnerStockMapping aPartnerStockMappingBuilder() {

        PartnerStockMapping partnerStockMapping = new PartnerStockMapping();
        partnerStockMapping.setPartnerId("escrow");
        partnerStockMapping.setPartnerNm("에스크로");

        return partnerStockMapping;
    }
}
