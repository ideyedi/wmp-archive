package com.wemakeprice.order.api.v1.ordersheet.user;

import com.wemakeprice.escrow.api.service.order.OrderMemberExtService;
import com.wemakeprice.escrow.api.service.point.OrderSheetPointDecider;
import com.wemakeprice.escrow.api.service.user.UserInfoService;
import com.wemakeprice.escrow.common.dto.order.OrderMemberExtInfo;
import com.wemakeprice.escrow.common.dto.payment.MemberCashReceipt;
import com.wemakeprice.escrow.common.dto.payment.RecentlyMemberMethod;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.escrow.common.dto.user.UserPoint;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.OrderSheetUserRequest;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.OrderSheetUserResponse;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class OrderSheetUserFinderTest {

    @Mock
    private UserInfoService userInfoService;
    @Mock
    private OrderSheetMemberCashReceiptFinder orderSheetMemberCashReceiptFinder;
    @Mock
    private OrderSheetRecentlyMemberMethodFinder orderSheetRecentlyMemberMethodFinder;
    @Mock
    private OrderSheetPointDecider orderSheetPointDecider;
    @Mock
    private OrderMemberExtService orderMemberExtService;
    @Mock
    private OrderSheetUserResponseConverter converter;
    @InjectMocks
    private OrderSheetUserFinder orderSheetUserFinder;
    @Mock
    private OrderSheetUserCartValidator orderSheetUserCartValidator;

    @Test
    public void testFind() throws Exception {
        // given
        long mid = 1L;
        boolean isDisplayPoint = true;
        User user = new User();
        UserPoint userPoint = new UserPoint();
        MemberCashReceipt memberCashReceipt = new MemberCashReceipt();
        RecentlyMemberMethod recentlyMemberMethod = new RecentlyMemberMethod();
        OrderMemberExtInfo orderMemberExtInfo = new OrderMemberExtInfo();
        OrderSheetUserRequest request = new OrderSheetUserRequest();
        request.setMid(mid);
        OrderSheetUserResponse orderSheetUserResponse = new OrderSheetUserResponse();

        given(userInfoService.userInfo(mid)).willReturn(user);
        given(orderSheetPointDecider.decideUserPoint(mid)).willReturn(userPoint);
        given(orderSheetMemberCashReceiptFinder.findMemberCashReceipt(mid)).willReturn(memberCashReceipt);
        given(orderSheetRecentlyMemberMethodFinder.findRecentlyMemberMethod(mid)).willReturn(recentlyMemberMethod);
        given(orderMemberExtService.getOrderMemberExtInfo(mid)).willReturn(orderMemberExtInfo);
        given(converter.convert(user, memberCashReceipt, userPoint, recentlyMemberMethod, orderMemberExtInfo)).willReturn(orderSheetUserResponse);

        // when
        OrderSheetUserResponse result = orderSheetUserFinder.find(request);

        // then
        assertThat(result).isNotNull();
        verify(userInfoService).userInfo(mid);
        verify(orderSheetPointDecider).decideUserPoint(mid);
        verify(orderSheetMemberCashReceiptFinder).findMemberCashReceipt(mid);
        verify(orderSheetRecentlyMemberMethodFinder).findRecentlyMemberMethod(mid);
        verify(orderMemberExtService).getOrderMemberExtInfo(mid);
        verify(converter).convert(user, memberCashReceipt, userPoint, recentlyMemberMethod, orderMemberExtInfo);
    }
}