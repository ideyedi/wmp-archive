package com.wemakeprice.api.order.ordersheet;

import com.wemakeprice.api.order.AbstractIntegrationTest;
import com.wemakeprice.api.order.helper.ProductBuilder;
import com.wemakeprice.api.order.helper.ProductFixture;
import com.wemakeprice.api.order.helper.cart.TestCartHelper;
import com.wemakeprice.api.order.helper.ordersheet.OrderSheetRequest;
import com.wemakeprice.api.order.helper.ordersheet.TestOrderSheetHelper;
import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.service.order.OrderSheetService;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartResponse;
import com.wemakeprice.escrow.common.dto.cart.ProdCartSave;
import com.wemakeprice.green.web.client.header.UserAgentType;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static com.wemakeprice.escrow.common.Constants.CONDITION_TYPE_A;
import static com.wemakeprice.escrow.common.Constants.CONDITION_TYPE_B;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class OrderSheet_User_IntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private OrderSheetService orderSheetService;

    @Autowired
    private TestCartHelper cart;

    @Autowired
    private TestOrderSheetHelper orderSheetHelper;

    private long mid = 1000001545L;

    @Test
    public void 회원이_PC에서_일반상품_주문서_요청() throws Exception {
        CartResponse orderSheet = orderSheetHelper.directOrder(
                OrderSheetRequest.builder()
                        .mid(mid).build());

        assertCommon(orderSheet, mid);

        assertThat(orderSheet.getExistsWonder()).isEqualTo("Y");
        assertThat(orderSheet.getOrderMemberExtInfo()).isNotNull();
        assertThat(orderSheet.getCouponCartOrderGetDtoList()).isNotNull();
        assertThat(orderSheet.getDiscountOrderCardGetDtoList()).isNotNull();
        assertThat(orderSheet.isDisplayShipAddr()).isTrue();
        assertThat(orderSheet.getAdultLimitYn()).isEqualTo("N");
        assertThat(orderSheet.getLocalLiquorYn()).isEqualTo("N");
    }

    @Test
    public void 회원이_APP에서_일반상품_주문서_요청() throws Exception {
        CartResponse orderSheet = orderSheetHelper.directOrder(
                OrderSheetRequest.builder()
                        .mid(mid)
                        .userAgentType(UserAgentType.APP).build());

        assertCommon(orderSheet, mid);

        assertThat(orderSheet.getExistsWonder()).isEqualTo("N");
        assertThat(orderSheet.getOrderMemberExtInfo()).isNotNull();
        assertThat(orderSheet.getCouponCartOrderGetDtoList()).isNotNull();
        assertThat(orderSheet.getDiscountOrderCardGetDtoList()).isNotNull();
        assertThat(orderSheet.isDisplayShipAddr()).isTrue();
        assertThat(orderSheet.getAdultLimitYn()).isEqualTo("N");
        assertThat(orderSheet.getLocalLiquorYn()).isEqualTo("N");
    }

    @Test
    public void 회원이_PC에서_지역상품_주문서_요청() throws Exception {
        ProductBuilder localProduct = ProductFixture.localProducts();

        CartResponse orderSheet = orderSheetHelper.directOrder(
                OrderSheetRequest.builder()
                        .mid(mid)
                        .requestItem(localProduct)
                        .build());

        assertCommon(orderSheet, mid);

        assertThat(orderSheet.getExistsWonder()).isEqualTo("Y");
        assertThat(orderSheet.getOrderMemberExtInfo()).isNull();
        // 지역상품 주문시 장바구니쿠폰, 카드사즉시할인 제한
        assertThat(orderSheet.getCouponCartOrderGetDtoList()).isNull();
        assertThat(orderSheet.getDiscountOrderCardGetDtoList()).isNull();

        assertThat(orderSheet.isDisplayShipAddr()).isFalse();
        assertThat(orderSheet.getAdultLimitYn()).isEqualTo("N");
        assertThat(orderSheet.getLocalLiquorYn()).isEqualTo("N");
    }

    @Test
    public void 회원이_PC에서_전통주_주문서_요청() throws Exception {
        ProductBuilder traditionalAlcohol = ProductFixture.traditionalAlcoholProducts();

        CartResponse orderSheet = orderSheetHelper.directOrder(
                OrderSheetRequest.builder()
                        .mid(mid)
                        .requestItem(traditionalAlcohol)
                        .build());

        assertCommon(orderSheet, mid);

        assertThat(orderSheet.getExistsWonder()).isEqualTo("Y");
        assertThat(orderSheet.getOrderMemberExtInfo()).isNotNull();
        assertThat(orderSheet.getCouponCartOrderGetDtoList()).isNotNull();
        assertThat(orderSheet.getDiscountOrderCardGetDtoList()).isNotNull();
        assertThat(orderSheet.isDisplayShipAddr()).isTrue();
        assertThat(orderSheet.getAdultLimitYn()).isEqualTo("N");
        assertThat(orderSheet.getLocalLiquorYn()).isEqualTo("Y");
    }

    @Test
    public void 회원이_PC에서_본인인증상품_주문서_요청() throws Exception {
        ProductBuilder certificationProduct = ProductFixture.certificationProducts();

        CartResponse orderSheet = orderSheetHelper.directOrder(
                OrderSheetRequest.builder()
                        .mid(mid)
                        .requestItem(certificationProduct)
                        .build());

        assertCommon(orderSheet, mid);

        assertThat(orderSheet.getExistsWonder()).isEqualTo("Y");
        assertThat(orderSheet.getOrderMemberExtInfo()).isNotNull();
        assertThat(orderSheet.getCouponCartOrderGetDtoList()).isNotNull();
        assertThat(orderSheet.getDiscountOrderCardGetDtoList()).isNotNull();
        assertThat(orderSheet.isDisplayShipAddr()).isTrue();
        assertThat(orderSheet.getAdultLimitYn()).isEqualTo("N");
        assertThat(orderSheet.getLocalLiquorYn()).isEqualTo("N");
    }

    @Test
    public void 회원이_MWEB_주문시_원더페이_결제_가능() throws Exception {
        CartResponse orderSheet = orderSheetHelper.directOrder(
                OrderSheetRequest.builder()
                        .mid(mid)
                        .userAgentType(UserAgentType.MWEB).build());

        assertCommon(orderSheet, mid);

        assertThat(orderSheet.getExistsWonder()).isEqualTo("N");
        assertThat(orderSheet.getOrderMemberExtInfo()).isNotNull();
        assertThat(orderSheet.getCouponCartOrderGetDtoList()).isNotNull();
        assertThat(orderSheet.getDiscountOrderCardGetDtoList()).isNotNull();
        assertThat(orderSheet.isDisplayShipAddr()).isTrue();
        assertThat(orderSheet.getAdultLimitYn()).isEqualTo("N");
        assertThat(orderSheet.getLocalLiquorYn()).isEqualTo("N");
    }

    @Test
    public void 회원이_모바일_주문시_결제수단_혜택문구_리스트_표시() throws Exception {
        CartResponse orderSheetApp = orderSheetHelper.directOrder(
                OrderSheetRequest.builder()
                        .mid(mid)
                        .userAgentType(UserAgentType.APP).build());

        CartResponse orderSheetMweb = orderSheetHelper.directOrder(
                OrderSheetRequest.builder()
                        .mid(mid)
                        .userAgentType(UserAgentType.MWEB).build());

        assertCommon(orderSheetApp, mid);
        assertCommon(orderSheetMweb, mid);

        assertThat(orderSheetApp.getPaymentAdvantageList().get(0).getPlatform()).isEqualTo("MOBILE");
        assertThat(orderSheetMweb.getPaymentAdvantageList().get(0).getPlatform()).isEqualTo("MOBILE");
    }

    @Test
    public void 제3자_제공동의_리스트_확인() throws Exception {
        CartResponse orderSheetA = orderSheetHelper.directOrder(
                OrderSheetRequest.builder()
                        .mid(mid).build());

        ProductBuilder internationalProduct = ProductFixture.internationalProducts();
        CartResponse orderSheetB = orderSheetHelper.directOrder(
                OrderSheetRequest.builder()
                        .mid(mid)
                        .requestItem(internationalProduct).build());

        assertCommon(orderSheetA, mid);
        assertCommon(orderSheetB, mid);

        //위탁이고 일반일 경우엔 타입 A
        assertThat(orderSheetA.getConditionsList().get(0).getShowType()).isEqualTo(CONDITION_TYPE_A);
        //위탁이고 해외배송일 경우엔 타입 B
        assertThat(orderSheetB.getConditionsList().get(0).getShowType()).isEqualTo(CONDITION_TYPE_B);
    }

    @Test
    public void NPU_RPU_전용상품_포함시_무통장_결제_제외() throws Exception {
        ProductBuilder NPURPUProduct = ProductFixture.npuRpuProducts();

        CartResponse orderSheet = orderSheetHelper.directOrder(
                OrderSheetRequest.builder()
                        .mid(mid)
                        .requestItem(NPURPUProduct)
                        .build());

        assertCommon(orderSheet, mid);

        assertThat(orderSheet.getExceptVBankYn()).isEqualTo("Y");

        assertThat(orderSheet.getExistsWonder()).isEqualTo("Y");
        assertThat(orderSheet.getOrderMemberExtInfo()).isNotNull();
        assertThat(orderSheet.getCouponCartOrderGetDtoList()).isNotNull();
        assertThat(orderSheet.getDiscountOrderCardGetDtoList()).isNotNull();
        assertThat(orderSheet.isDisplayShipAddr()).isTrue();
        assertThat(orderSheet.getAdultLimitYn()).isEqualTo("N");
        assertThat(orderSheet.getLocalLiquorYn()).isEqualTo("N");
    }

    @Test
    public void IOS결제시_휴대폰결제_제외() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("wmp-user-agent","WeMaP/4.9.8 (iPhone; iOS 9.3; Scale/3.00)");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        CartResponse orderSheet = orderSheetHelper.directOrder(
                OrderSheetRequest.builder()
                        .mid(mid)
                        .appOsVersion("9.3")
                        .userAgentType(UserAgentType.APP)
                        .build());

        assertCommon(orderSheet, mid);

        assertThat(orderSheet.getExistsIos()).isEqualTo("N");

        assertThat(orderSheet.getExistsWonder()).isEqualTo("N");
        assertThat(orderSheet.getOrderMemberExtInfo()).isNotNull();
        assertThat(orderSheet.getCouponCartOrderGetDtoList()).isNotNull();
        assertThat(orderSheet.getDiscountOrderCardGetDtoList()).isNotNull();
        assertThat(orderSheet.isDisplayShipAddr()).isTrue();
        assertThat(orderSheet.getAdultLimitYn()).isEqualTo("N");
        assertThat(orderSheet.getLocalLiquorYn()).isEqualTo("N");
    }

    @Test
    public void 모바일주문시_위메프페이_이벤트_정보_노출() throws Exception {
        CartResponse orderSheet = orderSheetHelper.directOrder(
                OrderSheetRequest.builder()
                        .mid(mid)
                        .userAgentType(UserAgentType.MWEB).build());

        assertCommon(orderSheet, mid);

        assertThat(orderSheet.getWPayPaymentMethods()).isNotEmpty();
    }

    @Test
    public void 저장된_장바구니와_조회하는_장바구니가_다른경우_예외발생() throws Exception {
        OrderSheetRequest orderSheetRequest = OrderSheetRequest.builder()
            .mid(mid)
            .build();

        Cart newCart = orderSheetRequest.toCart(cart.directBuy(orderSheetRequest));
        newCart.setCartNo(newCart.getCartNo() + 1);

        assertThatThrownBy(() -> orderSheetService.selectOrderSheet(
                                    newCart,
                                    orderSheetRequest.getUserAgentType(),
                                    orderSheetRequest.getAppOsVersion(),
                                    orderSheetRequest.getAppName()))
            .isInstanceOf(CartValidationException.class)
            .hasMessage("고객님의 장바구니 번호가 없습니다. \n" + "확인 시 로그아웃 됩니다.");
    }

    @Test
    public void 주문상품이_없을때_예외발생() {
        OrderSheetRequest orderSheetRequest = OrderSheetRequest.builder()
            .mid(mid)
            .requestItem(ProductBuilder.builder().withProducts(new ProdCartSave()))
            .build();

        assertThatThrownBy(() -> orderSheetHelper.directOrder(orderSheetRequest))
            .isInstanceOf(CartValidationException.class)
            .hasMessage("상품을 선택해 주세요.");
    }

    @Test
    public void 회원이_14세미만인경우_예외발생() {
        OrderSheetRequest orderSheetRequest = OrderSheetRequest.builder()
            .mid(1000003640)
            .requestItem(ProductFixture.traditionalAlcoholProducts())
            .build();

        assertThatThrownBy(() -> orderSheetHelper.directOrder(orderSheetRequest))
            .isInstanceOf(CartValidationException.class)
            .hasMessage("만 14세 이상만 구매 가능합니다. 회원정보수정에서 본인인증을 해주세요.");
    }

    @Test
    public void 판매업체가_전통주_구입할경우_예외발생() {
        OrderSheetRequest orderSheetRequest = OrderSheetRequest.builder()
            .mid(2001)
            .requestItem(ProductFixture.traditionalAlcoholProducts())
            .build();

        assertThatThrownBy(() -> orderSheetHelper.directOrder(orderSheetRequest))
            .isInstanceOf(CartValidationException.class)
            .hasMessage("판매업체 회원은 전통주 상품을 구매할 수 없습니다.");
    }

    @Test
    public void 상품상태가_판매중지_품절일경우_예외발생() {
        OrderSheetRequest orderSheetRequest = OrderSheetRequest.builder()
            .mid(mid)
            .requestItem(ProductFixture.soldOutProducts())
            .build();

        assertThatThrownBy(() -> orderSheetHelper.directOrder(orderSheetRequest))
            .isInstanceOf(CartValidationException.class)
            .hasMessage("판매되지 않는 상품은 구매할 수 없으며, 선택 내역에서 삭제됩니다.");
    }

    @Test
    public void 상품상태가_판매종료일경우_예외발생() {
        OrderSheetRequest orderSheetRequest = OrderSheetRequest.builder()
            .mid(mid)
            .requestItem(ProductFixture.saleEndProducts())
            .build();

        assertThatThrownBy(() -> orderSheetHelper.directOrder(orderSheetRequest))
            .isInstanceOf(CartValidationException.class)
            .hasMessage("판매되지 않는 상품은 구매할 수 없으며, 선택 내역에서 삭제됩니다.");
    }

    private void assertCommon(CartResponse orderSheet, long mid){
        assertThat(orderSheet.getUser().getMid()).isEqualTo(mid);
        assertThat(orderSheet.getUser().isMemberOrderTrue()).isTrue();
        assertThat(orderSheet.getUser().isRefundAccountBankOnly()).isFalse();
    }
}
