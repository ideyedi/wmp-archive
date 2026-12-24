package com.wemakeprice.escrow.api.service.point;

import com.wemakeprice.escrow.common.dto.user.UserPoint;
import com.wemakeprice.order.api.v1.ordersheet.user.OrderSheetPointDisplayDecider;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.boot.test.rule.OutputCapture;

import java.io.IOException;

import static com.wemakeprice.escrow.common.Constants.N;
import static com.wemakeprice.escrow.common.Constants.Y;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class OrderSheetPointDeciderTest {
    @InjectMocks
    private OrderSheetPointDecider decider;

    @Mock
    private OrderSheetPointDisplayDecider orderSheetPointDisplayDecider;

    @Mock
    private PointService pointService;

    @Rule
    public OutputCapture outputCapture = new OutputCapture();

    @Test
    public void 포인트_노출_설정이_되어있고_회원이고_결제정책에서_포인트_사용가능_일때_포인트_사용_가능_하다() {
        boolean canUsePoint = decider.decideCanUsePoint(true, 1L, Y);

        //then
        assertThat(canUsePoint).isEqualTo(true);
    }

    @Test
    public void 포인트_노출_설정이_안되어있으면_포인트_사용이_불가능_하다() {
        //when
        boolean canUsePoint = decider.decideCanUsePoint(false, 1L, N);

        //then
        assertThat(canUsePoint).isEqualTo(false);
    }

    @Test
    public void 비회원이면_포인트_사용이_불가능_하다() {
        boolean canUsePoint = decider.decideCanUsePoint(true, 0L, N);

        //then
        assertThat(canUsePoint).isEqualTo(false);
    }

    @Test
    public void 결제정책에서_포인트_사용불가능이면_포인트_사용이_불가능_하다() {
        boolean canUsePoint = decider.decideCanUsePoint(true, 1L, N);

        //then
        assertThat(canUsePoint).isEqualTo(false);
    }


    @Test
    public void 비회원이면_빈포인트를_내려준다() throws Exception {
        long mid = 0L;

        //when
        UserPoint actual = decider.decideUserPoint(mid);

        //then
        assertThat(actual).isEqualTo(UserPoint.empty(mid));
        verify(orderSheetPointDisplayDecider).isDisplayPoint();
        verify(pointService, never()).getUserPoint(String.valueOf(mid));
    }

    @Test
    public void 포인트_노출_설정이_안되어있으면_빈포인트를_내려준다() throws Exception {
        long mid = 1L;

        given(orderSheetPointDisplayDecider.isDisplayPoint()).willReturn(false);
        //when
        UserPoint actual = decider.decideUserPoint(mid);

        //then
        assertThat(actual).isEqualTo(UserPoint.empty(mid));
        verify(pointService, never()).getUserPoint(String.valueOf(mid));
    }

    @Test
    public void 포인트_노출_설정이_되어있으고_회원이면_포인트_조회를_한다() throws Exception {
        long mid = 1L;

        given(orderSheetPointDisplayDecider.isDisplayPoint()).willReturn(true);

        UserPoint userPoint = UserPoint.create(String.valueOf(mid), "100", "100", "0");
        given(pointService.getUserPoint(String.valueOf(mid))).willReturn(userPoint);

        //when
        UserPoint actual = decider.decideUserPoint( mid);

        //then
        assertThat(actual).isEqualTo(userPoint);
        verify(pointService).getUserPoint(String.valueOf(mid));
    }

    @Test
    public void 포인트_조회_실패시_빈포인트를_내려준다() throws Exception {
        long mid = 1L;

        given(orderSheetPointDisplayDecider.isDisplayPoint()).willReturn(true);

        given(pointService.getUserPoint(String.valueOf(mid))).willThrow(new IOException("point server is dead!"));

        //when
        UserPoint actual = decider.decideUserPoint(mid);

        //then
        assertThat(actual).isEqualTo(UserPoint.empty(mid));
        assertThat(outputCapture.toString()).contains("[selectUserPoint] point 조회 실패 : m_id => ");
        verify(pointService).getUserPoint(String.valueOf(mid));
    }
}