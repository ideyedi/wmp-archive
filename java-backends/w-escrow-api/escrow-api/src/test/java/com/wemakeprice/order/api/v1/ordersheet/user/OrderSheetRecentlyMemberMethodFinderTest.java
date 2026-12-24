package com.wemakeprice.order.api.v1.ordersheet.user;


import com.wemakeprice.escrow.api.mapper.order.OrderSelectSlaveMapper;
import com.wemakeprice.escrow.common.dto.payment.RecentlyMemberMethod;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.boot.test.rule.OutputCapture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;


@RunWith(MockitoJUnitRunner.class)
public class OrderSheetRecentlyMemberMethodFinderTest {
    @Mock
    private OrderSelectSlaveMapper orderSelectSlaveMapper;
    @InjectMocks
    private OrderSheetRecentlyMemberMethodFinder orderSheetRecentlyMemberMethodFinder;

    @Rule
    public OutputCapture outputCapture = new OutputCapture();

    @Test
    public void 정상일경우() {
        // given
        long mid = 1L;
        RecentlyMemberMethod expectedResult = new RecentlyMemberMethod();
        given(orderSelectSlaveMapper.selectSlaveRecentlyMemberMethod(mid)).willReturn(expectedResult);

        // when
        final RecentlyMemberMethod result = orderSheetRecentlyMemberMethodFinder.findRecentlyMemberMethod(mid);

        // then
        assertThat(result).isEqualTo(expectedResult);

        verify(orderSelectSlaveMapper).selectSlaveRecentlyMemberMethod(mid);
    }

    @Test
    public void db조회시_에러가_발생해도_위로_전파되지_않는다() {
        // given
        long mid = 1L;
        given(orderSelectSlaveMapper.selectSlaveRecentlyMemberMethod(mid)).willThrow(new RuntimeException("db 조회시 에러"));

        // when
        final RecentlyMemberMethod result = orderSheetRecentlyMemberMethodFinder.findRecentlyMemberMethod(mid);

        // then
        assertThat(result).isNull();
        assertThat(outputCapture.toString()).contains("최근결제수단 정보 조회 실패, mid : " + mid);

        verify(orderSelectSlaveMapper).selectSlaveRecentlyMemberMethod(mid);
    }
}