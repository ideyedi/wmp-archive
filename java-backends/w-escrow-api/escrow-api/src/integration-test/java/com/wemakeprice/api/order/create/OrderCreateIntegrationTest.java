package com.wemakeprice.api.order.create;

import com.wemakeprice.api.order.AbstractIntegrationTest;
import com.wemakeprice.api.order.helper.ProductFixture;
import com.wemakeprice.api.order.helper.create.TestOrderCreateHelper;
import com.wemakeprice.api.order.helper.create.TestOrderRequest;
import com.wemakeprice.api.order.helper.create.assertion.BundlesAssert;
import com.wemakeprice.api.order.helper.create.assertion.OrderProdAssert;
import com.wemakeprice.api.order.helper.create.assertion.PaymentAssert;
import com.wemakeprice.api.order.helper.create.assertion.PaymentSeedAssert;
import com.wemakeprice.api.order.helper.create.assertion.PurchaseAssert;
import com.wemakeprice.api.order.helper.create.assertion.ShippingAssert;
import com.wemakeprice.api.order.helper.create.fixture.TestOrderRequestFixture;
import com.wemakeprice.api.order.helper.ordersheet.OrderSheetRequest;
import com.wemakeprice.api.order.helper.ordersheet.TestOrderSheetHelper;
import com.wemakeprice.escrow.api.mapper.order.OrderMapper;
import com.wemakeprice.escrow.common.dto.cart.CartResponse;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrderReturn;
import com.wemakeprice.escrow.common.dto.payment.PaymentStatus;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

public class OrderCreateIntegrationTest extends AbstractIntegrationTest {
    @Autowired
    private TestOrderSheetHelper orderSheetHelper;

    @Autowired
    private TestOrderCreateHelper orderCreateHelper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private PaymentAssert paymentAssert;
    @Autowired
    private PurchaseAssert purchaseAssert;
    @Autowired
    private PaymentSeedAssert paymentSeedAssert;
    @Autowired
    private ShippingAssert shippingAssert;
    @Autowired
    private BundlesAssert bundlesAssert;
    @Autowired
    private OrderProdAssert orderProdAssert;

    //상품 가격이 바뀌어 실패함
    @Ignore
    @Test
    public void testGetOrderSheet() throws Exception {
        //given
        CartResponse orderSheet = this.orderSheetHelper.directOrder(OrderSheetRequest.builder().build());
        TestOrderRequest.TestOrderRequestBuilder orderRequestBuilder = TestOrderRequest.anOrderRequest(orderSheet);
        TestOrderRequest orderRequest = orderRequestBuilder.build();

        //when
        PaymentOrderReturn result = orderCreateHelper.order(orderRequest);

        //then
        long mid = result.getMid();
        assertThat(mid).isEqualTo(orderRequest.getMid());

        Purchase savedPurchase = orderMapper.selectPurchaseNo(result.getPurchaseNo());
        assertThat(savedPurchase.getPointPaymentPrice()).isGreaterThan(orderRequest.getPayAmount());
        assertThat(savedPurchase.getPgPaymentPrice()).isEqualTo(0);

        Payment savedPayment = orderMapper.selectPayment(savedPurchase.getPaymentNo());
        assertThat(savedPayment.getPaymentStatus()).isEqualTo(PaymentStatus.F3);
    }

    @Test
    public void 일반상품_택배배송_배송비_유료_무통장입금() throws Exception {
        //given
        CartResponse orderSheet = this.orderSheetHelper.directOrder(OrderSheetRequest.builder()
                .requestItem(ProductFixture.twoDepthOption())
                .build());
        TestOrderRequest orderRequest = TestOrderRequestFixture.createVBankWB(orderSheet);


        //when
        PaymentOrderReturn result = orderCreateHelper.order(orderRequest);

        //then
        long mid = result.getMid();
        assertThat(mid).isEqualTo(orderRequest.getMid());

        purchaseAssert.isNotFreePayment(result.getPurchaseNo(), mid);
        paymentAssert.isVBank(result.getPaymentNo());
        paymentSeedAssert.isVBank(result.getPaymentNo());
        bundlesAssert.is_택배배송_유료_배송비선결제(
                result.getPurchaseNo(),
                mid,
                shippingAssert::is_파트너_택배배송_배송대기,
                orderProdAssert::isNormal);

        // 여긴 어떻게 검증하나..
        //stock_buy - buy_status=S3
        //stock_sell - remain_qty

        //cart_path_seed와 cart_path를 조회하는 부분이 없음. 테스트를 위해 추가해야할까?
        //cart_path_seed - order_yn='Y'
        //cart_path delete
    }

    @Test
    public void 무료상품_무료배송_결제없음() throws Exception {
        //given
        CartResponse orderSheet = this.orderSheetHelper.directOrder(OrderSheetRequest.builder()
                .requestItem(ProductFixture.freeOneDepthOption())
                .build());
        TestOrderRequest orderRequest = TestOrderRequestFixture.createNoPayment(orderSheet);

        //when
        PaymentOrderReturn result = orderCreateHelper.order(orderRequest);

        //then
        long mid = result.getMid();
        assertThat(mid).isEqualTo(orderRequest.getMid());

        purchaseAssert.isFreePayment(result.getPurchaseNo(), mid);
        paymentAssert.isFree(result.getPaymentNo());
        paymentSeedAssert.isFree(result.getPaymentNo());
        bundlesAssert.is_택배배송_무료(
                result.getPurchaseNo(),
                mid,
                shippingAssert::is_파트너_택배배송_결제완료,
                orderProdAssert::isNormal);

        // 여긴 어떻게 검증하나..
        //stock_buy - buy_status=S3
        //stock_sell - remain_qty

        //cart_path_seed와 cart_path를 조회하는 부분이 없음. 테스트를 위해 추가해야할까?
        //cart_path_seed - order_yn='Y'
        //cart_path delete
    }


    @Test
    public void E티켓_무료배송_무통장입금() throws Exception {
        //given
        CartResponse orderSheet = this.orderSheetHelper.directOrder(OrderSheetRequest.builder()
                .requestItem(ProductFixture.eTicketOption())
                .build());
        TestOrderRequest orderRequest = TestOrderRequestFixture.createVBankWBForETicket(orderSheet);

        //when
        PaymentOrderReturn result = orderCreateHelper.order(orderRequest);


        //then
        long mid = result.getMid();
        assertThat(mid).isEqualTo(orderRequest.getMid());

        purchaseAssert.isNotFreePaymentFreeDelivery(result.getPurchaseNo(), mid);
        paymentAssert.isVBank(result.getPaymentNo());
        paymentSeedAssert.isVBank(result.getPaymentNo());
        bundlesAssert.is_E티켓_무료(
                result.getPurchaseNo(),
                mid,
                shippingAssert::is_파트너_E티켓_배송대기,
                orderProdAssert::isNormal);

        // 여긴 어떻게 검증하나..
        //stock_buy - buy_status=S3
        //stock_sell - remain_qty

        //cart_path_seed와 cart_path를 조회하는 부분이 없음. 테스트를 위해 추가해야할까?
        //cart_path_seed - order_yn='Y'
        //cart_path delete
    }

    @Ignore
    @Test
    public void 일반상품_일반배송_신용카드() throws Exception {
        //given
        CartResponse orderSheet = this.orderSheetHelper.directOrder(OrderSheetRequest.builder()
                .requestItem(ProductFixture.noDepthOption())
                .build());
        TestOrderRequest orderRequest = TestOrderRequestFixture.createCard(orderSheet);

        //when
        PaymentOrderReturn result = orderCreateHelper.order(orderRequest);


        //then
        long mid = result.getMid();
        assertThat(mid).isEqualTo(orderRequest.getMid());
    }

    @Ignore
    @Test
    public void 전통주_일반배송_휴대폰결제() throws Exception {
        //given
        CartResponse orderSheet = this.orderSheetHelper.directOrder(OrderSheetRequest.builder()
                .requestItem(ProductFixture.freeOneDepthOption())
                .build());
        TestOrderRequest orderRequest = TestOrderRequestFixture.createPhoneKT(orderSheet);

        //when
        PaymentOrderReturn result = orderCreateHelper.order(orderRequest);

        //then
        long mid = result.getMid();
        assertThat(mid).isEqualTo(orderRequest.getMid());
    }
}
