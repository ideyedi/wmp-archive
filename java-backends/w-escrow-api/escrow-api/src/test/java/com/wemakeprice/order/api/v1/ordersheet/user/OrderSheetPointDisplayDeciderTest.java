package com.wemakeprice.order.api.v1.ordersheet.user;

import com.wemakeprice.escrow.api.service.order.EscrowUtils;
import com.wemakeprice.escrow.common.dto.order.manage.OrderSetManage;
import org.jetbrains.annotations.NotNull;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static com.wemakeprice.escrow.common.Constants.N;
import static com.wemakeprice.escrow.common.Constants.Y;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;


@RunWith(MockitoJUnitRunner.class)
public class OrderSheetPointDisplayDeciderTest {
    @Mock
    private EscrowUtils escrowUtils;
    @InjectMocks
    private OrderSheetPointDisplayDecider orderSheetPointDisplayDecider;

    @Test
    public void testIsDisplayPointY() {
        // given
        List<String> setCdList = new ArrayList<>();
        setCdList.add(EscrowUtils.IS_POINT_DISPLAY);

        List<OrderSetManage> expectedResult = getOrderSetManage(Y);

        given(escrowUtils.getOrderSetManageList(setCdList)).willReturn(expectedResult);

        // when
        final boolean result = orderSheetPointDisplayDecider.isDisplayPoint();

        // then
        assertThat(result).isTrue();
    }

    @Test
    public void testIsDisplayPointN() {
        // given
        List<String> setCdList = new ArrayList<>();
        setCdList.add(EscrowUtils.IS_POINT_DISPLAY);

        List<OrderSetManage> expectedResult = getOrderSetManage(N);

        given(escrowUtils.getOrderSetManageList(setCdList)).willReturn(expectedResult);

        // when
        final boolean result = orderSheetPointDisplayDecider.isDisplayPoint();

        // then
        assertThat(result).isFalse();
    }

    @NotNull
    private List<OrderSetManage> getOrderSetManage(String isDisplayPoint) {
        List<OrderSetManage> orderSetManages = new ArrayList<>();

        OrderSetManage orderSetManage = new OrderSetManage();

        orderSetManage.setSetCd(EscrowUtils.IS_POINT_DISPLAY);
        orderSetManage.setMngNo(11);
        orderSetManage.setSetNm("포인트 사용 설정");
        orderSetManage.setSetVal(isDisplayPoint);
        orderSetManage.setDescription("포인트 장애 발생시 'N' 으로 설정");
        orderSetManage.setUseYn("Y");
        orderSetManage.setRegId("2018010036");
        orderSetManage.setRegDt("2018-04-19 11:25:52.0");
        orderSetManage.setChgId("2017090086");
        orderSetManage.setChgDt("2019-02-20 18:05:36.0");

        orderSetManages.add(orderSetManage);

        return orderSetManages;
    }
}
