package com.wemakeprice.api.order.ordersheet;

import com.wemakeprice.api.order.AbstractIntegrationTest;
import com.wemakeprice.api.order.helper.ProductBuilder;
import com.wemakeprice.api.order.helper.ProductFixture;
import com.wemakeprice.api.order.helper.ordersheet.OrderSheetRequest;
import com.wemakeprice.api.order.helper.ordersheet.TestOrderSheetHelper;
import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.common.dto.cart.CartResponse;
import com.wemakeprice.escrow.common.dto.user.UserPoint;
import com.wemakeprice.green.web.client.header.UserAgentType;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

public class OrderSheetNonUserIntegrationTest extends AbstractIntegrationTest {
    @Autowired
    private TestOrderSheetHelper orderSheetHelper;

    @Test
    public void testGetOrderSheet() throws Exception {

        OrderSheetRequest request = OrderSheetRequest.builder().mid(0).build();

        CartResponse orderSheet = this.orderSheetHelper.directOrder(request);

        assertThat(orderSheet.getUser().getUserName()).isNull();
        assertThat(orderSheet.getTotalPrice()).isNotZero();
        assertThat(orderSheet.getIsPoint()).isEqualTo("0");
        assertThat(orderSheet.getUserPoint().getTotalPoint()).isEqualTo("0");
        assertThat(orderSheet.getCartShipPolicyNoList().size()).isEqualTo(1);

        assertThat(orderSheet.getDirectList()).isNullOrEmpty();
        assertThat(orderSheet.getTotalPrice()).isEqualTo(9900);
        assertThat(orderSheet.getTotalShipPrice()).isEqualTo(1000);
        assertThat(orderSheet.getTotalSalePriceDiscount()).isZero();

    }

    @Test
    public void 비회원이_APP에서_일반상품_주문서_요청() throws Exception {

        long mid = 0L;

        CartResponse orderSheet = orderSheetHelper.directOrder(
                OrderSheetRequest.builder()
                        .mid(mid)
                        .userAgentType(UserAgentType.APP).build());

        assertCommon(orderSheet, mid);

        assertThat(orderSheet.getExistsWonder()).isEqualTo("Y");
        assertThat(orderSheet.getOrderMemberExtInfo()).isEqualTo(null);
        assertThat(orderSheet.getCouponCartOrderGetDtoList()).isNotNull();
        assertThat(orderSheet.getDiscountOrderCardGetDtoList()).isNotNull();
        assertThat(orderSheet.isDisplayShipAddr()).isTrue();
        assertThat(orderSheet.getAdultLimitYn()).isEqualTo("N");
        assertThat(orderSheet.getLocalLiquorYn()).isEqualTo("N");
    }

    @Test
    public void 비회원이_PC에서_일반상품_주문서_요청() throws Exception {

        long mid = 0L;

        CartResponse orderSheet = orderSheetHelper.directOrder(
                OrderSheetRequest.builder()
                        .mid(mid).build());

        assertCommon(orderSheet, mid);

        assertThat(orderSheet.getExistsWonder()).isEqualTo("Y");
        assertThat(orderSheet.getOrderMemberExtInfo()).isEqualTo(null);
        assertThat(orderSheet.getCouponCartOrderGetDtoList()).isNotNull();
        assertThat(orderSheet.getDiscountOrderCardGetDtoList()).isNotNull();
        assertThat(orderSheet.isDisplayShipAddr()).isTrue();
        assertThat(orderSheet.getAdultLimitYn()).isEqualTo("N");
        assertThat(orderSheet.getLocalLiquorYn()).isEqualTo("N");
    }

    @Test
    public void 비회원이_MWEB_주문시_원더페이_결제_불가능() throws Exception {

        long mid = 0L;

        CartResponse orderSheet = orderSheetHelper.directOrder(
                OrderSheetRequest.builder()
                        .mid(mid)
                        .userAgentType(UserAgentType.MWEB).build());

        assertCommon(orderSheet, mid);

        assertThat(orderSheet.getExistsWonder()).isEqualTo("Y");
        assertThat(orderSheet.getOrderMemberExtInfo()).isEqualTo(null);
        assertThat(orderSheet.getCouponCartOrderGetDtoList()).isNotNull();
        assertThat(orderSheet.getDiscountOrderCardGetDtoList()).isNotNull();
        assertThat(orderSheet.isDisplayShipAddr()).isTrue();
        assertThat(orderSheet.getAdultLimitYn()).isEqualTo("N");
        assertThat(orderSheet.getLocalLiquorYn()).isEqualTo("N");
    }

    @Test
    public void 비회원으로_주문시_포인트_사용_불가() throws Exception {

        long mid = 0L;

        CartResponse orderSheet = orderSheetHelper.directOrder(
                OrderSheetRequest.builder()
                        .mid(mid).build());

        assertCommon(orderSheet, mid);

        assertThat(orderSheet.getIsPoint()).isEqualTo("0");
        assertThat(orderSheet.getUserPoint()).isEqualTo(UserPoint.create("0","0","0","0"));
    }

    @Test(expected = CartValidationException.class)
    public void 비회원이_전통주_구매시_예외발생() throws Exception {

        long mid = 0L;

        ProductBuilder traditionalAlcohol = ProductFixture.traditionalAlcoholProducts();

        CartResponse orderSheet = orderSheetHelper.directOrder(
                OrderSheetRequest.builder()
                        .mid(mid)
                        .requestItem(traditionalAlcohol)
                        .build());
    }

    private void assertCommon(CartResponse orderSheet, long mid){
        assertThat(orderSheet.getUser().getMid()).isEqualTo(mid);
        assertThat(orderSheet.getUser().isMemberOrderTrue()).isFalse();
        assertThat(orderSheet.getUser().isRefundAccountBankOnly()).isTrue();
    }
}
