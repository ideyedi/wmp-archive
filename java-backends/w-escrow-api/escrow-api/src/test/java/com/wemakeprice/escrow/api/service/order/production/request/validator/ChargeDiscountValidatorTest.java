package com.wemakeprice.escrow.api.service.order.production.request.validator;


import com.wemakeprice.HttpRequestHelper;
import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequestBuilder;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.admin.PgKind;
import com.wemakeprice.escrow.common.dto.common.PaymentAttr;
import com.wemakeprice.escrow.common.dto.order.JoinNonuserParam;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.support.discount.charge.ChargeDiscountAdaptor;
import com.wemakeprice.escrow.support.discount.charge.dto.CardChargeDiscountInfo;
import org.assertj.core.util.Lists;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class ChargeDiscountValidatorTest {

    @InjectMocks
    private ChargeDiscountValidator chargeDiscountValidator;

    @Mock
    private ChargeDiscountAdaptor chargeDiscountAdaptor;

    @Before
    public void setup() {
        HttpRequestHelper.createWeMakePriceAppRequest();
    }

    @Test
    public void validate_실패_신용카드_상이() throws Exception {
        Payment payment = aPayment();
        payment.setMethodCd("W111");

        OrderRequest request = OrderRequestBuilder.anOrderRequest().withPayment(payment).withPaymentParentMethod(ParentMethodCd.CARD).build();

        given(chargeDiscountAdaptor.getChargeDiscount(anyLong(), anyString())).willReturn(getCardChargeDiscountInfo());

        assertThatThrownBy(() -> chargeDiscountValidator.validate(request))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.NOT_DISCOUNT_USE.getMessage());
    }

    @Test
    public void validate_실패_결제수단() {
        Payment payment = aPayment();

        OrderRequest request = OrderRequestBuilder.anOrderRequest().withPayment(payment).withPaymentParentMethod(ParentMethodCd.VBANK).build();

        assertThatThrownBy(() -> chargeDiscountValidator.validate(request))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.NOT_DISCOUNT_USE.getMessage());
    }

    @Test
    public void validate_실패_pg() throws Exception {
        Payment payment = aPayment();
        payment.setPgKind(PgKind.KICC);

        OrderRequest request = OrderRequestBuilder.anOrderRequest().withPayment(payment).withPaymentParentMethod(ParentMethodCd.CARD).build();

        given(chargeDiscountAdaptor.getChargeDiscount(anyLong(), anyString())).willReturn(getCardChargeDiscountInfo());
        assertThatThrownBy(() -> chargeDiscountValidator.validate(request))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.NOT_DISCOUNT_USE.getMessage());
    }

    @Test
    public void validate_실패_비회원() {
        JoinNonuserParam joinNonuserParam = new JoinNonuserParam();
        joinNonuserParam.setUserStatus("Y");
        joinNonuserParam.setRealNameCertificateType(0);

        OrderRequest request = OrderRequestBuilder.anOrderRequest()
                .withPayment(aPayment())
                .withJoinNonuserParam(joinNonuserParam)
                .build();

        assertThatThrownBy(() -> chargeDiscountValidator.validate(request))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.NOT_DISCOUNT_USE.getMessage());
    }

    @Test
    public void validate_실패_mid() throws Exception {
        Payment payment = aPayment();
        payment.setPgMid("12311");

        OrderRequest request = OrderRequestBuilder.anOrderRequest().withPayment(payment).withPaymentParentMethod(ParentMethodCd.CARD).build();

        given(chargeDiscountAdaptor.getChargeDiscount(anyLong(), anyString())).willReturn(getCardChargeDiscountInfo());

        assertThatThrownBy(() -> chargeDiscountValidator.validate(request))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.NOT_DISCOUNT_USE.getMessage());
    }

    @Test
    public void validate_정상() throws Exception {
        OrderRequest request = OrderRequestBuilder.anOrderRequest().withPayment(aPayment()).withPaymentParentMethod(ParentMethodCd.CARD).build();

        given(chargeDiscountAdaptor.getChargeDiscount(anyLong(), anyString())).willReturn(getCardChargeDiscountInfo());
        chargeDiscountValidator.validate(request);
    }

    private Optional<List<CardChargeDiscountInfo>> getCardChargeDiscountInfo() {
        List<CardChargeDiscountInfo> cardChargeDiscountInfoList = Lists.newArrayList();

        cardChargeDiscountInfoList.add(CardChargeDiscountInfo.create("PRICE", 100, "W010", "KB국민카드", "INICIS", "wmp0000021", 0, 0));
        cardChargeDiscountInfoList.add(CardChargeDiscountInfo.create("RATE", 50, "W130", "신한카드", "INICIS", "wmp0000021", 0, 0));

        return Optional.of(cardChargeDiscountInfoList);
    }

    private Payment aPayment() {
        Payment payment = new Payment();
        payment.setParentMethodCd(ParentMethodCd.CARD);
        payment.setAttr(PaymentAttr.CHARGE_DISCOUNT.name());
        payment.setDirectChannelId("1000181");
        payment.setMethodCd("W010");
        payment.setPgKind(PgKind.INICIS);
        payment.setPgMid("wmp0000021");

        return payment;
    }
}