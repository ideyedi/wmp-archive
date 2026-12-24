package com.wemakeprice.order.api.v1.ordersheet.payment;

import com.wemakeprice.escrow.api.service.order.OrderPolicyService;
import com.wemakeprice.escrow.common.dto.admin.PaymentPolicyApplyMethod;
import com.wemakeprice.escrow.common.dto.admin.PaymentPolicyMethodResponse;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.order.adaptor.v1.ordersheet.app.AppInfo;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.OrderSheetPaymentRequest;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.List;

import static com.wemakeprice.escrow.common.Constants.N;
import static com.wemakeprice.escrow.common.Constants.Y;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;


@RunWith(MockitoJUnitRunner.class)
public class OrderSheetPaymentPolicyFinderTest {
    @Mock
    private OrderPolicyService orderPolicyService;
    @InjectMocks
    private OrderSheetPaymentPolicyFinder orderSheetPaymentPolicyFinder;

    @Test
    public void testFindPaymentPolicyApplyMethod() {
        // given
        UserAgentType userAgentType = UserAgentType.APP;
        Long channelId = 1L;
        boolean isContainNpuRpu = true;
        List<Long> prodNoList = Collections.singletonList(2L);
        List<Integer> lcateList = Collections.singletonList(3);
        List<Integer> mcateList = Collections.singletonList(4);
        List<Integer> scateList = Collections.singletonList(5);
        List<Integer> dcateList = Collections.singletonList(6);
        final OrderSheetPaymentRequest request = createRequest(userAgentType, channelId, isContainNpuRpu, prodNoList, lcateList, mcateList, scateList, dcateList);

        final PaymentPolicyApplyMethod expectedResult = new PaymentPolicyApplyMethod();
        given(orderPolicyService.selectPaymentPolicyApplyMethodList(any(PaymentPolicyMethodResponse.class))).willReturn(expectedResult);

        // when
        final PaymentPolicyApplyMethod result = orderSheetPaymentPolicyFinder.findPaymentPolicyApplyMethod(request, false, false);

        // then
        assertThat(result).isEqualTo(expectedResult);

        ArgumentCaptor<PaymentPolicyMethodResponse> captor = ArgumentCaptor.forClass(PaymentPolicyMethodResponse.class);
        verify(orderPolicyService).selectPaymentPolicyApplyMethodList(captor.capture());

        PaymentPolicyMethodResponse param = captor.getValue();
        assertThat(param.getChannelId()).isEqualTo(channelId);
        assertThat(param.getExistsIos()).isEqualTo(N);
        assertThat(param.getExistsWonder()).isEqualTo(N);
        assertThat(param.getExceptVBankYn()).isEqualTo(Y);
        assertThat(param.getProdNoList()).isEqualTo(prodNoList);
        assertThat(param.getLcateList()).isEqualTo(lcateList);
        assertThat(param.getMcateList()).isEqualTo(mcateList);
        assertThat(param.getScateList()).isEqualTo(scateList);
        assertThat(param.getDcateList()).isEqualTo(dcateList);
        assertThat(param.getPlatform()).isEqualTo("모바일");
    }

    private OrderSheetPaymentRequest createRequest(
            UserAgentType userAgentType,
            Long channelId,
            boolean isContainNpuRpu,
            List<Long> prodNoList,
            List<Integer> lcateList,
            List<Integer> mcateList,
            List<Integer> scateList,
            List<Integer> dcateList) {

        OrderSheetPaymentRequest request = new OrderSheetPaymentRequest();

        request.setAppInfo(AppInfo.builder()
                .affiliateCd(channelId)
                .userAgentType(userAgentType)
                .build());

        request.setContainNpuRpu(isContainNpuRpu);
        request.setProdNoList(prodNoList);
        request.setLcateList(lcateList);
        request.setMcateList(mcateList);
        request.setScateList(scateList);
        request.setDcateList(dcateList);

        return request;
    }
}