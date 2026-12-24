package com.wemakeprice.api.order.helper.create.fixture;

import com.wemakeprice.api.order.helper.create.TestOrderRequest;
import com.wemakeprice.escrow.common.dto.cart.CartResponse;

/**
 * https://internal.example.com/deal/600011672
 * 여기에 테스트할 수 있는 상품이 많아서 참고함.
 */
public class TestOrderRequestFixture {
    /**
     * Env : PC
     * 배송 : 택배배송
     * 배송비 : 유료
     * 결제 : 무통장, 우리은행
     *
     * @return
     */
    public static TestOrderRequest createVBankWB(CartResponse orderSheet) {
        TestOrderRequest.TestOrderRequestBuilder orderRequestBuilder = TestOrderRequest.anOrderRequest(orderSheet);
        return orderRequestBuilder
                .payment(PaymentFixture.vBank())
                .bundles(BundleFixture.from(orderSheet))
                .build();
    }

    /**
     * Env : PC
     * 배송 : 무료배송
     * 결제 : 없음
     * 차등여부 : N
     *
     * @return
     */
    public static TestOrderRequest createNoPayment(CartResponse orderSheet) {
        TestOrderRequest.TestOrderRequestBuilder orderRequestBuilder = TestOrderRequest.anOrderRequest(orderSheet);
        return orderRequestBuilder
                .payment(PaymentFixture.free())
                .bundles(BundleFixture.from(orderSheet))
                .build();
    }


    /**
     * Env : PC
     * 배송 : 일반
     * 결제 : 신용카드
     *
     * @return
     */
    public static TestOrderRequest createCard(CartResponse orderSheet) {
        TestOrderRequest.TestOrderRequestBuilder orderRequestBuilder = TestOrderRequest.anOrderRequest(orderSheet);
        return orderRequestBuilder
                .payment(PaymentFixture.card())
                .pgSetAuth(PgSetAuthFixture.successAtInicis())
                .bundles(BundleFixture.from(orderSheet))
                .build();
    }

    /**
     * Env : PC
     * 배송 : 일반
     * 결제 : 휴대폰결제, KT
     *
     * @return
     */
    public static TestOrderRequest createPhoneKT(CartResponse orderSheet) {
        TestOrderRequest.TestOrderRequestBuilder orderRequestBuilder = TestOrderRequest.anOrderRequest(orderSheet);
        return orderRequestBuilder
                .payment(PaymentFixture.phone())
                .pgSetAuth(PgSetAuthFixture.successAtKICC())
                .bundles(BundleFixture.from(orderSheet))
                .build();
    }

    public static TestOrderRequest createVBankWBForETicket(CartResponse orderSheet) {
        TestOrderRequest.TestOrderRequestBuilder orderRequestBuilder = TestOrderRequest.anOrderRequest(orderSheet);
        return orderRequestBuilder
                .payment(PaymentFixture.vBank())
                .shippingAddress(ShippingAddressFixture.safetyNoUseN())
                .bundles(BundleFixture.from(orderSheet))
                .build();
    }
}
