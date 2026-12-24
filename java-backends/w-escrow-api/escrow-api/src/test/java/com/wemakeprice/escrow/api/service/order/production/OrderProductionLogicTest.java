package com.wemakeprice.escrow.api.service.order.production;

import com.google.common.collect.Lists;
import com.wemakeprice.escrow.api.service.order.OrderStockService;
import com.wemakeprice.escrow.api.service.order.SafetyIssueService;
import com.wemakeprice.escrow.api.service.order.product.DataProcessService;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.admin.PgKind;
import com.wemakeprice.escrow.common.dto.order.PurchaseProdType;
import com.wemakeprice.escrow.common.dto.order.SafetyIssue;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.payment.EasyPaymentMethodCd;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.PaymentSeed;
import com.wemakeprice.escrow.common.dto.payment.PaymentStatus;
import com.wemakeprice.escrow.common.dto.pg.PgMobileSetAuth;
import com.wemakeprice.escrow.common.dto.pg.PgReturn;
import com.wemakeprice.escrow.common.dto.pg.PgSetAuth;
import com.wemakeprice.escrow.common.dto.ship.Shipping;
import com.wemakeprice.escrow.common.dto.ship.ShippingAddress;
import com.wemakeprice.green.crypto.CryptoService;
import com.wemakeprice.order.discount.coupon.CouponServiceAdaptor;
import com.wmp.point.dto.UsePointDTO;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.List;

import static com.wemakeprice.escrow.common.Constants.PG_RESULT_CODE_SUCCESS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class OrderProductionLogicTest {

    @InjectMocks
    OrderProductionLogic orderProductionLogic;

    @Mock
    SafetyIssueService safetyIssueService;

    @Mock
    OrderPointLogic orderPointLogic;

    @Mock
    DataProcessService dataProcessService;

    @Mock
    OrderStockService orderStockService;

    @Mock
    CryptoService cryptoService;

    @Mock
    private CouponServiceAdaptor couponServiceAdaptor;


    @Test
    public void setParentMethodPcTest() {
        // given
        String methodCd = "WPAY";

        Payment payment = new Payment();
        payment.setMethodCd(methodCd);
        payment.setParentMethodCd(ParentMethodCd.EASY);

        PgSetAuth pgSetAuth = new PgSetAuth();
        pgSetAuth.setMid(12131313);

        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setPayment(payment);
        paymentOrder.setPgSetAuth(pgSetAuth);

        // when
        paymentOrder.setParentMethod();

        // then
        assertThat(pgSetAuth.getMethodCd()).isEqualTo(methodCd);
    }

    @Test
    public void setParentMethodMobileTest() {
        // given
        String methodCd = "WPAY";

        Payment payment = new Payment();
        payment.setMethodCd(methodCd);
        payment.setParentMethodCd(ParentMethodCd.EASY);

        PgMobileSetAuth pgMobileSetAuth = new PgMobileSetAuth();
        pgMobileSetAuth.setMid(12131313);

        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setPayment(payment);
        paymentOrder.setPgMobileSetAuth(pgMobileSetAuth);

        // when
        paymentOrder.setParentMethod();

        // then
        assertThat(pgMobileSetAuth.getMethodCd()).isEqualTo(methodCd);
    }

    @Test
    public void setParentMethodPgSetAuthIsNull() {
        // given
        String methodCd = "WPAY";

        Payment payment = new Payment();
        payment.setMethodCd(methodCd);
        payment.setParentMethodCd(ParentMethodCd.EASY);

        PgSetAuth pgSetAuth = new PgSetAuth();

        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setPayment(payment);
        paymentOrder.setPgSetAuth(null);

        // when
        paymentOrder.setParentMethod();

        // then
        assertThat(pgSetAuth.getMethodCd()).isNull();
    }

    @Test
    public void setParentMethodPgMobileSetAuthIsNull() {
        // given
        String methodCd = "WPAY";

        Payment payment = new Payment();
        payment.setMethodCd(methodCd);
        payment.setParentMethodCd(ParentMethodCd.EASY);

        PgMobileSetAuth pgMobileSetAuth = new PgMobileSetAuth();

        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setPayment(payment);
        paymentOrder.setPgMobileSetAuth(null);

        // when
        paymentOrder.setParentMethod();

        // then
        assertThat(pgMobileSetAuth.getMethodCd()).isNull();
    }

    @Test
    public void createPaymentData_ParentMethodCdIsCARD() throws Exception {
        // given
        String pgMid = "pgMid";
        String pgTid = "pgTid";
        String cardNo = "1111";
        String cardInterestYn = "Y";
        String cardQuota = "12";
        String cardApprovalNo = "112";
        String bizMallNo = "011-22-333";
        String receiveMessage = "receiveMessage";

        Payment payment = new Payment();
        payment.setParentMethodCd(ParentMethodCd.CARD);

        PgReturn pgReturn = new PgReturn();
        pgReturn.setReceiveCd(PG_RESULT_CODE_SUCCESS);
        pgReturn.setReceiveMessage(receiveMessage);
        pgReturn.setPgKind(PgKind.INICIS);
        pgReturn.setPgMid(pgMid);
        pgReturn.setPgTid(pgTid);
        pgReturn.setCardNo(cardNo);
        pgReturn.setCardQuota(cardQuota);
        pgReturn.setCardInterestYn(cardInterestYn);
        pgReturn.setBizMallNo(bizMallNo);
        pgReturn.setCardApprovalNo(cardApprovalNo);

        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setPayment(payment);
        paymentOrder.setPaymentSeed(new PaymentSeed());
        paymentOrder.setPgReturn(pgReturn);


        // when
        orderProductionLogic.createPaymentData(toOrderRequest(paymentOrder, new PurchaseProdType()), new UsePointDTO());

        // then
        assertThat(payment.getChgDt()).isNotEmpty();
        assertThat(payment.getCompletedDt()).isNotEmpty();
        assertThat(payment.getComment()).isEqualTo(receiveMessage);
        assertThat(payment.getPgKind()).isEqualTo(PgKind.INICIS);
        assertThat(payment.getPaymentStatus()).isEqualTo(PaymentStatus.F3);
        assertThat(payment.getReceiveCd()).isEqualTo(PG_RESULT_CODE_SUCCESS);
        assertThat(payment.getPgMid()).isEqualTo(pgMid);
        assertThat(payment.getPgTid()).isEqualTo(pgTid);
        assertThat(payment.getPgBizNo()).isEqualTo(bizMallNo);
        assertThat(payment.getApprovalNo()).isEqualTo(cardApprovalNo);
        assertThat(payment.getCardNo()).isEqualTo(cardNo);
        assertThat(payment.getCardInterestYn()).isEqualTo(cardInterestYn);
        assertThat(payment.getCardQuota()).isEqualTo(Integer.parseInt(cardQuota));
        assertThat(paymentOrder.getPaymentSeed().getPaymentStatus()).isEqualTo(PaymentStatus.F3);
    }

    private OrderRequest toOrderRequest(PaymentOrder paymentOrder, PurchaseProdType purchaseProdType) {
        OrderRequest orderRequest = new OrderRequest();
        orderRequest.setPaymentOrder(paymentOrder);
        orderRequest.setPurchaseProdType(new PurchaseProdType());
        return orderRequest;
    }

    @Test
    public void createPaymentData_ParentMethodCdIsNONE() throws Exception {
        // given
        String pgMid = "pgMid";
        String pgTid = "pgTid";
        String cardApprovalNo = "112";
        String bizMallNo = "011-22-333";
        String receiveMessage = "receiveMessage";

        Payment payment = new Payment();
        payment.setParentMethodCd(ParentMethodCd.NONE);

        PgReturn pgReturn = new PgReturn();
        pgReturn.setReceiveCd(PG_RESULT_CODE_SUCCESS);
        pgReturn.setReceiveMessage(receiveMessage);
        pgReturn.setPgKind(PgKind.INICIS);
        pgReturn.setPgMid(pgMid);
        pgReturn.setPgTid(pgTid);
        pgReturn.setBizMallNo(bizMallNo);
        pgReturn.setCardApprovalNo(cardApprovalNo);

        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setPayment(payment);
        paymentOrder.setPaymentSeed(new PaymentSeed());
        paymentOrder.setPgReturn(pgReturn);

        // when
        orderProductionLogic.createPaymentData(toOrderRequest(paymentOrder, new PurchaseProdType()), new UsePointDTO());

        // then
        assertThat(payment.getChgDt()).isNotEmpty();
        assertThat(payment.getCompletedDt()).isNotEmpty();
        assertThat(payment.getComment()).isEqualTo(receiveMessage);
        assertThat(payment.getPgKind()).isEqualTo(PgKind.NONE);
        assertThat(payment.getPaymentStatus()).isEqualTo(PaymentStatus.F3);
        assertThat(payment.getReceiveCd()).isEqualTo(PG_RESULT_CODE_SUCCESS);
        assertThat(payment.getPgMid()).isEqualTo(pgMid);
        assertThat(payment.getPgTid()).isEqualTo(pgTid);
        assertThat(payment.getPgBizNo()).isEqualTo(bizMallNo);
        assertThat(payment.getApprovalNo()).isEqualTo(cardApprovalNo);
        assertThat(paymentOrder.getPaymentSeed().getPaymentStatus()).isEqualTo(PaymentStatus.F3);
    }

    @Test
    public void createPaymentData_ParentMethodCdIsPhone() throws Exception {
        // given
        String pgMid = "pgMid";
        String pgTid = "pgTid";
        String cardApprovalNo = "112";
        String bizMallNo = "011-22-333";
        String mobileVanCd = "VNDN";
        String mobilePayTelecom = "SKT";
        String mobilePayCellphoneNo = "010-1111-2222";
        String receiveMessage = "receiveMessage";

        Payment payment = new Payment();
        payment.setParentMethodCd(ParentMethodCd.PHONE);

        PgReturn pgReturn = new PgReturn();
        pgReturn.setReceiveCd(PG_RESULT_CODE_SUCCESS);
        pgReturn.setReceiveMessage(receiveMessage);
        pgReturn.setPgKind(PgKind.INICIS);
        pgReturn.setPgMid(pgMid);
        pgReturn.setPgTid(pgTid);
        pgReturn.setMobileVanCd(mobileVanCd);
        pgReturn.setMobilePayTelecom(mobilePayTelecom);
        pgReturn.setMobilePayCellphoneNo(mobilePayCellphoneNo);
        pgReturn.setBizMallNo(bizMallNo);
        pgReturn.setCardApprovalNo(cardApprovalNo);

        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setPayment(payment);
        paymentOrder.setPaymentSeed(new PaymentSeed());
        paymentOrder.setPgReturn(pgReturn);

        // when
        orderProductionLogic.createPaymentData(toOrderRequest(paymentOrder, new PurchaseProdType()), new UsePointDTO());

        // then
        assertThat(payment.getPaymentStatus()).isEqualTo(PaymentStatus.F3);
        assertThat(payment.getCompletedDt()).isNotEmpty();
        assertThat(payment.getChgDt()).isNotEmpty();
        assertThat(payment.getComment()).isEqualTo(receiveMessage);
        assertThat(payment.getPgKind()).isEqualTo(PgKind.INICIS);
        assertThat(payment.getReceiveCd()).isEqualTo(PG_RESULT_CODE_SUCCESS);
        assertThat(payment.getPgMid()).isEqualTo(pgMid);
        assertThat(payment.getPgTid()).isEqualTo(pgTid);
        assertThat(payment.getPgBizNo()).isEqualTo(bizMallNo);
        assertThat(payment.getApprovalNo()).isEqualTo(cardApprovalNo);
        assertThat(payment.getMobileCorp()).isEqualTo(mobilePayTelecom);
        assertThat(payment.getMobileNo()).isEqualTo(cryptoService.encryptMobile(mobilePayCellphoneNo));
        assertThat(payment.getMobileVanCd()).isEqualTo(mobileVanCd);
        assertThat(paymentOrder.getPaymentSeed().getPaymentStatus()).isEqualTo(PaymentStatus.F3);
    }

    @Test
    public void createPaymentData_ParentMethodCdIsFREE() throws Exception {
        // given
        String pgMid = "pgMid";
        String pgTid = "pgTid";
        String cardApprovalNo = "112";
        String bizMallNo = "011-22-333";

        Payment payment = new Payment();
        payment.setParentMethodCd(ParentMethodCd.FREE);

        PgReturn pgReturn = new PgReturn();
        pgReturn.setReceiveCd(PG_RESULT_CODE_SUCCESS);
        pgReturn.setPgKind(PgKind.INICIS);
        pgReturn.setPgMid(pgMid);
        pgReturn.setPgTid(pgTid);
        pgReturn.setBizMallNo(bizMallNo);
        pgReturn.setCardApprovalNo(cardApprovalNo);

        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setPayment(payment);
        paymentOrder.setPaymentSeed(new PaymentSeed());
        paymentOrder.setPgReturn(pgReturn);

        // when
        orderProductionLogic.createPaymentData(toOrderRequest(paymentOrder, new PurchaseProdType()), new UsePointDTO());

        // then
        assertThat(payment.getPaymentStatus()).isEqualTo(PaymentStatus.F3);
        assertThat(payment.getCompletedDt()).isNotEmpty();
        assertThat(payment.getChgDt()).isNotEmpty();
        assertThat(payment.getPgKind()).isEqualTo(PgKind.NONE);
        assertThat(payment.getReceiveCd()).isEqualTo(PG_RESULT_CODE_SUCCESS);
        assertThat(payment.getPgMid()).isEqualTo(pgMid);
        assertThat(payment.getPgTid()).isEmpty();
        assertThat(payment.getPgOid()).isEmpty();
        assertThat(payment.getPgBizNo()).isEqualTo(bizMallNo);
        assertThat(payment.getApprovalNo()).isEqualTo(cardApprovalNo);
        assertThat(paymentOrder.getPaymentSeed().getPaymentStatus()).isEqualTo(PaymentStatus.F3);
        assertThat(pgReturn.getReceiveMessage()).isEqualTo("0원결제");
    }

    @Test
    public void createPaymentData_ParentMethodCdIsEASY() throws Exception {
        // given
        String pgMid = "pgMid";
        String pgTid = "pgTid";
        String cardApprovalNo = "112";
        String bizMallNo = "011-22-333";
        String easyMethodCd = "CARD";
        ;
        String easyMethodDeatilCd = "W130";
        String receiveMessage = "receiveMessage";

        Payment payment = new Payment();
        payment.setParentMethodCd(ParentMethodCd.EASY);
        payment.setMethodCd(Constants.WDPY);

        PgReturn pgReturn = new PgReturn();
        pgReturn.setReceiveCd(PG_RESULT_CODE_SUCCESS);
        pgReturn.setReceiveMessage(receiveMessage);
        pgReturn.setPgKind(PgKind.INICIS);
        pgReturn.setPgMid(pgMid);
        pgReturn.setPgTid(pgTid);
        pgReturn.setBizMallNo(bizMallNo);
        pgReturn.setEasyMethodCd(easyMethodCd);
        pgReturn.setCardApprovalNo(cardApprovalNo);
        pgReturn.setEasyMethodDetailCd(easyMethodDeatilCd);

        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setPayment(payment);
        paymentOrder.setPaymentSeed(new PaymentSeed());
        paymentOrder.setPgReturn(pgReturn);

        // when
        orderProductionLogic.createPaymentData(toOrderRequest(paymentOrder, new PurchaseProdType()), new UsePointDTO());

        // then
        assertThat(payment.getEasyMethodCd()).isEqualTo(easyMethodCd);
        assertThat(payment.getEasyMethodDetailCd()).isEqualTo(easyMethodDeatilCd);
        assertThat(payment.getPaymentStatus()).isEqualTo(PaymentStatus.F3);
        assertThat(payment.getCompletedDt()).isNotEmpty();
        assertThat(payment.getChgDt()).isNotEmpty();
        assertThat(payment.getComment()).isEqualTo(receiveMessage);
        assertThat(payment.getPgKind()).isEqualTo(PgKind.INICIS);
        assertThat(payment.getReceiveCd()).isEqualTo(PG_RESULT_CODE_SUCCESS);
        assertThat(payment.getPgMid()).isEqualTo(pgMid);
        assertThat(payment.getPgTid()).isEqualTo(pgTid);
        assertThat(payment.getPgBizNo()).isEqualTo(bizMallNo);
        assertThat(payment.getApprovalNo()).isEqualTo(cardApprovalNo);
        assertThat(paymentOrder.getPaymentSeed().getPaymentStatus()).isEqualTo(PaymentStatus.F3);
    }

    @Test
    public void createPaymentData_ParentMethodCdIsVBANK() throws Exception {
        // given
        String pgOid = "pgOid";
        String pgMid = "pgMid";
        String pgTid = "pgTid";
        String cardApprovalNo = "112";
        String vbankReceivedNo = "112-222-33333";
        String vbankDepositorNm = "미래에셋";
        String vbankRemitterNm = "위메프";
        String receiveMessage = "receiveMessage";

        Payment payment = new Payment();
        payment.setParentMethodCd(ParentMethodCd.VBANK);

        PgReturn pgReturn = new PgReturn();
        pgReturn.setReceiveCd(PG_RESULT_CODE_SUCCESS);
        pgReturn.setReceiveMessage(receiveMessage);
        pgReturn.setPgKind(PgKind.INICIS);
        pgReturn.setPgOid(pgOid);
        pgReturn.setPgMid(pgMid);
        pgReturn.setPgTid(pgTid);
        pgReturn.setCardApprovalNo(cardApprovalNo);
        pgReturn.setVbankReceivedNo(vbankReceivedNo);
        pgReturn.setVbankDepositorNm(vbankDepositorNm);
        pgReturn.setVbankRemitterNm(vbankRemitterNm);

        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setPayment(payment);
        paymentOrder.setPaymentSeed(new PaymentSeed());
        paymentOrder.setPgReturn(pgReturn);

        // when
        orderProductionLogic.createPaymentData(toOrderRequest(paymentOrder, new PurchaseProdType()), new UsePointDTO());

        // then
        assertThat(payment.getPaymentStatus()).isEqualTo(PaymentStatus.F2);
        assertThat(payment.getPaymentStatus()).isEqualTo(PaymentStatus.F2);
        assertThat(payment.getReceiveCd()).isEqualTo(PG_RESULT_CODE_SUCCESS);
        assertThat(payment.getPgKind()).isEqualTo(PgKind.INICIS);
        assertThat(payment.getComment()).isEqualTo(receiveMessage);
        assertThat(payment.getPgOid()).isEqualTo(pgOid);
        assertThat(payment.getPgMid()).isEqualTo(pgMid);
        assertThat(payment.getPgTid()).isEqualTo(pgTid);
        assertThat(payment.getApprovalNo()).isEqualTo(cardApprovalNo);
        assertThat(payment.getVbankNo()).isEqualTo(vbankReceivedNo);
        assertThat(payment.getVbankDepositorNm()).isEqualTo(vbankDepositorNm);
        assertThat(payment.getVbankRemitterNm()).isEqualTo(vbankRemitterNm);
    }

    @Test
    public void createPaymentData_UsePointDTO_NotEmpty() throws Exception {
        // given
        String seq = "1111";
        String cashUsedPrice = "500";
        String freeUsedPrice = "1000";
        String receiveMessage = "receiveMessage";

        Payment payment = new Payment();
        payment.setParentMethodCd(ParentMethodCd.EASY);
        payment.setMethodCd(Constants.WDPY);

        UsePointDTO usePointDTO = new UsePointDTO();
        usePointDTO.setSeq(seq);
        usePointDTO.setCashUsedPrice(cashUsedPrice);
        usePointDTO.setFreeUsedPrice(freeUsedPrice);

        PgReturn pgReturn = new PgReturn();
        pgReturn.setReceiveCd(PG_RESULT_CODE_SUCCESS);
        pgReturn.setReceiveMessage(receiveMessage);

        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setPayment(payment);
        paymentOrder.setPaymentSeed(new PaymentSeed());
        paymentOrder.setPgReturn(pgReturn);

        // when
        orderProductionLogic.createPaymentData(toOrderRequest(paymentOrder, new PurchaseProdType()), usePointDTO);

        // then
        assertThat(payment.getPointHistoryNo()).isEqualTo(seq);
        assertThat(payment.getComment()).isEqualTo(receiveMessage);
        assertThat(paymentOrder.getPaymentSeed().getPaidPointAmount()).isEqualTo(Long.parseLong(cashUsedPrice));
        assertThat(paymentOrder.getPaymentSeed().getFreePointAmount()).isEqualTo(Long.parseLong(freeUsedPrice));
    }

    @Test
    public void createPaymentData_PG_Result_Not_SuccessCd() throws Exception {
        // given
        String receivedCd = "pgTid necessary";
        String receiveMessage = "Bad Request";

        Payment payment = new Payment();
        payment.setParentMethodCd(ParentMethodCd.EASY);
        payment.setMethodCd(Constants.WDPY);

        PgReturn pgReturn = new PgReturn();
        pgReturn.setReceiveCd("400");
        pgReturn.setReceiveCd(receivedCd);
        pgReturn.setReceiveMessage(receiveMessage);

        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setPayment(payment);
        paymentOrder.setPaymentSeed(new PaymentSeed());
        paymentOrder.setPgReturn(pgReturn);

        // when
        orderProductionLogic.createPaymentData(toOrderRequest(paymentOrder, new PurchaseProdType()), new UsePointDTO());

        // then
        assertThat(paymentOrder.getPaymentSeed().getPaymentStatus()).isEqualTo(PaymentStatus.F4);
        assertThat(payment.getPaymentStatus()).isEqualTo(PaymentStatus.F4);
        assertThat(payment.getComment()).isEqualTo(receiveMessage);
        assertThat(payment.getReceiveCd()).isEqualTo(receivedCd);
    }

    @Test
    public void createPaymentDataMethodCdNotWPAY() throws Exception {
        // given
        String methodCd = "INICIS";
        String PaymentMethod = "EASY";

        Payment payment = new Payment();
        payment.setParentMethodCd(ParentMethodCd.EASY);
        payment.setMethodCd(methodCd);

        UsePointDTO usePointDTO = new UsePointDTO();
        usePointDTO.setSeq("1111");
        usePointDTO.setCashUsedPrice("20000");
        usePointDTO.setFreeUsedPrice("30000");

        PgReturn pgReturn = new PgReturn();
        pgReturn.setReceiveCd(PG_RESULT_CODE_SUCCESS);

        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setPayment(payment);
        paymentOrder.setPaymentSeed(new PaymentSeed());
        paymentOrder.setPgReturn(pgReturn);

        // when
        orderProductionLogic.createPaymentData(toOrderRequest(paymentOrder, new PurchaseProdType()), usePointDTO);

        // then
        assertThat(payment.getMethodCd()).isEqualTo(methodCd);
    }

    @Test
    public void setParentMethodPc_NotEASY() {
        // given
        String methodCd = "WPAY";

        Payment payment = new Payment();
        payment.setMethodCd(methodCd);
        payment.setParentMethodCd(ParentMethodCd.CARD);

        PgSetAuth pgSetAuth = new PgSetAuth();
        pgSetAuth.setMid(12131313);

        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setPayment(payment);
        paymentOrder.setPgSetAuth(pgSetAuth);

        // when
        paymentOrder.setParentMethod();

        // then
        assertThat(pgSetAuth.getMethodCd()).isNull();
    }

    @Test
    public void setParentMethodMobile_NotEASY() {
        // given
        String methodCd = "WPAY";

        Payment payment = new Payment();
        payment.setMethodCd(methodCd);
        payment.setParentMethodCd(ParentMethodCd.CARD);

        PgMobileSetAuth pgMobileSetAuth = new PgMobileSetAuth();
        pgMobileSetAuth.setMid(12131313);

        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setPayment(payment);
        paymentOrder.setPgMobileSetAuth(pgMobileSetAuth);

        // when
        paymentOrder.setParentMethod();

        // then
        assertThat(pgMobileSetAuth.getMethodCd()).isNull();
    }

    @Test
    public void setParentMethodMobile_MethodCd_WPKO() {
        // given
        String methodCd = EasyPaymentMethodCd.WPKO.name();

        Payment payment = new Payment();
        payment.setMethodCd(methodCd);
        payment.setParentMethodCd(ParentMethodCd.CARD);

        PgMobileSetAuth pgMobileSetAuth = new PgMobileSetAuth();
        pgMobileSetAuth.setMid(12131313);
        pgMobileSetAuth.setMethodCd("QPAY");

        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setPayment(payment);
        paymentOrder.setPgMobileSetAuth(pgMobileSetAuth);

        // when
        paymentOrder.setParentMethod();

        // then
        assertThat(pgMobileSetAuth.getMethodCd()).isEqualTo("QPAY");
    }

    @Test
    public void setSafetyIssue() {
        // given
        long purchaseNo = 10L;
        long shipAddrNo = 123L;
        long bundleNo = 1L;
        String phone = "123-222-3333";

        Shipping shipping = new Shipping();
        shipping.setShipAddrNo(shipAddrNo);

        ShippingAddress shippingAddress = new ShippingAddress();
        shippingAddress.setPhone(phone);

        Bundle bundle = new Bundle();
        bundle.setBundleNo(bundleNo);
        bundle.setShipping(shipping);
        bundle.setShippingAddress(shippingAddress);

        List<Bundle> bundles = Lists.newArrayList();
        bundles.add(bundle);

        SafetyIssue safetyIssue = new SafetyIssue();
        safetyIssue.setPurchaseNo(purchaseNo);
        safetyIssue.setShipAddrNo(shipAddrNo);
        safetyIssue.setBundleNo(bundleNo);
        safetyIssue.setRequestPhone(phone);

        // when
        orderProductionLogic.setSafetyIssue(purchaseNo, bundles);

        // then
        verify(safetyIssueService).createSafetyIssue(safetyIssue);
    }

    @Test
    public void setSafetyIssue_bundlesEmpty() {
        // given
        long purchaseNo = 10L;
        long shipAddrNo = 123L;
        long bundleNo = 1L;
        String phone = "123-222-3333";

        SafetyIssue safetyIssue = new SafetyIssue();
        safetyIssue.setPurchaseNo(purchaseNo);
        safetyIssue.setShipAddrNo(shipAddrNo);
        safetyIssue.setBundleNo(bundleNo);
        safetyIssue.setRequestPhone(phone);

        // when
        orderProductionLogic.setSafetyIssue(purchaseNo, Lists.newArrayList());

        // then
        verify(safetyIssueService, never()).createSafetyIssue(safetyIssue);
    }

    @Test
    public void setParentMethodPc_MethodCd_WPKO() {
        // given
        String methodCd = EasyPaymentMethodCd.WPKO.name();

        Payment payment = new Payment();
        payment.setMethodCd(methodCd);
        payment.setParentMethodCd(ParentMethodCd.EASY);

        PgSetAuth pgSetAuth = new PgSetAuth();
        pgSetAuth.setMid(12131313);
        pgSetAuth.setMethodCd(null);

        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setPayment(payment);
        paymentOrder.setPgSetAuth(pgSetAuth);

        // when
        paymentOrder.setParentMethod();

        // then
        assertThat(pgSetAuth.getMethodCd()).isEqualTo("QPAY");
    }
}