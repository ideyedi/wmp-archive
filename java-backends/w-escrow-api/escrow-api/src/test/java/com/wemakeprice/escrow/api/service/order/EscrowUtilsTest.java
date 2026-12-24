package com.wemakeprice.escrow.api.service.order;

import com.wemakeprice.escrow.common.dto.order.manage.OrderSetManage;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Java6Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Matchers.any;

@RunWith(MockitoJUnitRunner.class)
public class EscrowUtilsTest {
    @InjectMocks
    private EscrowUtils escrowUtils;

    @Mock
    private OrderSetManageService orderSetmanageService;

    @Test
    public void testIsMqUse() throws Exception {
        ReflectionTestUtils.setField(escrowUtils, "mqEnabled", true);

        OrderSetManage orderSetManage = new OrderSetManage();
        orderSetManage.setSetVal("Y");
        given(orderSetmanageService.selectOrderSetManage(any())).willReturn(orderSetManage);

        assertThat(escrowUtils.isMqUseYn()).isTrue();
    }

    @Test
    public void testIsMqUse_enable_false() throws Exception {
        ReflectionTestUtils.setField(escrowUtils, "mqEnabled", false);

        OrderSetManage orderSetManage = new OrderSetManage();
        orderSetManage.setSetVal("Y");
        given(orderSetmanageService.selectOrderSetManage(any())).willReturn(orderSetManage);

        assertThat(escrowUtils.isMqUseYn()).isFalse();
    }

    @Test
    public void testIsMqUse_manage_null() throws Exception {
        ReflectionTestUtils.setField(escrowUtils, "mqEnabled", false);
        given(orderSetmanageService.selectOrderSetManage(any())).willReturn(null);

        assertThat(escrowUtils.isMqUseYn()).isFalse();
    }

    @Test
    public void testIsMqUse_manage_N() throws Exception {
        ReflectionTestUtils.setField(escrowUtils, "mqEnabled", true);
        OrderSetManage orderSetManage = new OrderSetManage();
        orderSetManage.setSetVal("N");
        given(orderSetmanageService.selectOrderSetManage(any())).willReturn(orderSetManage);

        assertThat(escrowUtils.isMqUseYn()).isFalse();
    }
}