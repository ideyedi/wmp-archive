package com.wemakeprice.order.api.v1.ordersheet.user;

import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.order.OrderMemberExtInfo;
import com.wemakeprice.escrow.common.dto.payment.MemberCashReceipt;
import com.wemakeprice.escrow.common.dto.payment.RecentlyMemberMethod;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.escrow.common.dto.user.UserPoint;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.OrderSheetUserResponse;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class OrderSheetUserPurchaseResponseConverterTest {
    @Test
    public void testConvert() {
        // given
        User user = new User();
        user.setMid(1L);
        MemberCashReceipt memberCashReceipt = new MemberCashReceipt();
        UserPoint userPoint = new UserPoint();
        RecentlyMemberMethod recentlyMemberMethod = new RecentlyMemberMethod();
        recentlyMemberMethod.setParentMethodCd(ParentMethodCd.CARD);
        OrderMemberExtInfo orderMemberExtInfo = new OrderMemberExtInfo();
        OrderSheetUserResponseConverter converter = new OrderSheetUserResponseConverter();

        // when
        OrderSheetUserResponse result = converter.convert(user, memberCashReceipt, userPoint, recentlyMemberMethod, orderMemberExtInfo);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getBaseMobile1()).isNullOrEmpty();
        assertThat(result.getBaseMobile2()).isNullOrEmpty();
        assertThat(result.getBaseMobile3()).isNullOrEmpty();
    }

    @Test
    public void testConvertWithShippingMobileNo() {
        // given
        User user = new User();
        user.setMid(1L);
        user.setShipMobileNo("010-0000-1234");
        MemberCashReceipt memberCashReceipt = new MemberCashReceipt();
        UserPoint userPoint = new UserPoint();
        RecentlyMemberMethod recentlyMemberMethod = new RecentlyMemberMethod();
        recentlyMemberMethod.setParentMethodCd(ParentMethodCd.NONE);
        OrderMemberExtInfo orderMemberExtInfo = new OrderMemberExtInfo();
        OrderSheetUserResponseConverter converter = new OrderSheetUserResponseConverter();

        // when
        OrderSheetUserResponse result = converter.convert(user, memberCashReceipt, userPoint, recentlyMemberMethod, orderMemberExtInfo);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getBaseMobile1()).isEqualTo("010");
        assertThat(result.getBaseMobile2()).isEqualTo("0000");
        assertThat(result.getBaseMobile3()).isEqualTo("1234");
    }

    @Test
    public void testConvertWhenNull() {
        // given
        OrderSheetUserResponseConverter converter = new OrderSheetUserResponseConverter();

        // when
        OrderSheetUserResponse result = converter.convert(null, null, null, null, null);

        // then
        assertThat(result).isNotNull();
    }
}