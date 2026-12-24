package com.wemakeprice.order.discount.paymentmethod;

import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.PaymentMethodDto;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import java.util.HashSet;
import java.util.Set;
import org.junit.Test;

import static org.junit.Assert.*;

public class PaymentMethodDtoTest {

    @Test
    public void testEmptyPaymentMethodCreate() {

        PaymentMethodDto emptyPaymentMethod = PaymentMethodDto.create();
        assertEquals(PaymentMethodDto.DEFAULT_PAYMENT_METHOD_NM, emptyPaymentMethod.getPaymentMethodNm());
    }

    @Test
    public void testPaymentMethodCreate() {

        CouponDiscount couponDiscount = CouponDiscount.builder()
            .parentMethodCd("TEST")
            .paymentMethod("TPAY")
            .paymentMethodNm("테스트 쿠폰할인")
            .build();

        PaymentMethodDto paymentMethod = PaymentMethodDto.create(couponDiscount);
        assertEquals(paymentMethod.getParentMethodCd(), couponDiscount.getParentMethodCd());
        assertEquals(paymentMethod.getPaymentMethodCd(), couponDiscount.getPaymentMethod());
        assertEquals(paymentMethod.getPaymentMethodNm(), couponDiscount.getPaymentMethodNm());
    }

    @Test
    public void testPaymentMethodEquals() {

        CouponDiscount couponDiscount1 = CouponDiscount.builder()
            .parentMethodCd("TEST")
            .paymentMethod("TPAY")
            .paymentMethodNm("Test_CouponDiscount1")
            .build();
        couponDiscount1.setWpayYn("Y");

        CouponDiscount couponDiscount2 = CouponDiscount.builder()
            .parentMethodCd("TEST")
            .paymentMethod("TPAY")
            .paymentMethodNm("Test_CouponDiscount2")
            .build();
        couponDiscount2.setWpayYn("Y");

        CouponDiscount couponDiscount3 = CouponDiscount.builder()
            .parentMethodCd("WPAY")
            .paymentMethod("T001")
            .paymentMethodNm("Test_CouponDiscount3")
            .build();
        couponDiscount3.setWpayYn("Y");

        CouponDiscount couponDiscount4 = CouponDiscount.builder()
            .parentMethodCd("WPAY")
            .paymentMethod("T001")
            .paymentMethodNm("Test_CouponDiscount4")
            .build();

        PaymentMethodDto couponPaymentMethod1 = PaymentMethodDto.create(couponDiscount1);
        PaymentMethodDto couponPaymentMethod2 = PaymentMethodDto.create(couponDiscount2);
        PaymentMethodDto couponPaymentMethod3 = PaymentMethodDto.create(couponDiscount3);
        PaymentMethodDto couponPaymentMethod4 = PaymentMethodDto.create(couponDiscount4);

        assertEquals(couponPaymentMethod1, couponPaymentMethod2);
        assertNotEquals(couponPaymentMethod1, couponPaymentMethod3);
        assertNotEquals(couponPaymentMethod3, couponPaymentMethod4);
    }

    @Test
    public void testPaymentMethodHashCode() {

        CouponDiscount couponDiscount1 = CouponDiscount.builder()
            .parentMethodCd("TEST")
            .paymentMethod("TPAY")
            .paymentMethodNm("Test_CouponDiscount1")
            .build();
        couponDiscount1.setWpayYn("Y");

        CouponDiscount couponDiscount2 = CouponDiscount.builder()
            .parentMethodCd("TEST")
            .paymentMethod("TPAY")
            .paymentMethodNm("Test_CouponDiscount2")
            .build();
        couponDiscount2.setWpayYn("Y");

        CouponDiscount couponDiscount3 = CouponDiscount.builder()
            .parentMethodCd("WPAY")
            .paymentMethod("T001")
            .paymentMethodNm("Test_CouponDiscount3")
            .build();
        couponDiscount3.setWpayYn("Y");

        CouponDiscount couponDiscount4 = CouponDiscount.builder()
            .parentMethodCd("WPAY")
            .paymentMethod("T001")
            .paymentMethodNm("Test_CouponDiscount4")
            .build();

        Set<PaymentMethodDto> paymentMethodDtos = new HashSet<>();
        paymentMethodDtos.add(PaymentMethodDto.create(couponDiscount1));
        paymentMethodDtos.add(PaymentMethodDto.create(couponDiscount2));
        paymentMethodDtos.add(PaymentMethodDto.create(couponDiscount3));
        paymentMethodDtos.add(PaymentMethodDto.create(couponDiscount4));

        assertEquals(3, paymentMethodDtos.size());
    }

    @Test
    public void testAvailable() {

        CouponDiscount couponDiscount1 = CouponDiscount.builder()
            .parentMethodCd("")
            .paymentMethod("")
            .paymentMethodNm("Test_CouponDiscount1")
            .build();

        CouponDiscount couponDiscount2 = CouponDiscount.builder()
            .parentMethodCd("TEST")
            .paymentMethod("TPAY")
            .paymentMethodNm("Test_CouponDiscount1")
            .build();

        CouponDiscount couponDiscount3 = CouponDiscount.builder()
            .parentMethodCd("TEST")
            .paymentMethod("TPAY")
            .paymentMethodNm("Test_CouponDiscount1")
            .build();
        couponDiscount3.setWpayYn("Y");

        CouponDiscount couponDiscount4 = CouponDiscount.builder()
            .parentMethodCd("TEST")
            .paymentMethod("TPAY")
            .paymentMethodNm("Test_CouponDiscount1")
            .build();
        couponDiscount4.setWpayYn("Y");

        PaymentMethodDto paymentMethod1 = PaymentMethodDto.create();
        PaymentMethodDto paymentMethod2 = PaymentMethodDto.create(couponDiscount1);
        PaymentMethodDto paymentMethod3 = PaymentMethodDto.create(couponDiscount2);
        PaymentMethodDto paymentMethod4 = PaymentMethodDto.create(couponDiscount3);
        PaymentMethodDto paymentMethod5 = PaymentMethodDto.create(couponDiscount4);

        assertTrue(paymentMethod1.available(couponDiscount1));
        assertTrue(paymentMethod2.available(couponDiscount1));
        assertTrue(paymentMethod3.available(couponDiscount1));
        assertTrue(paymentMethod3.available(couponDiscount2));
        assertTrue(paymentMethod4.available(couponDiscount1));
        assertTrue(paymentMethod4.available(couponDiscount2));
        assertTrue(paymentMethod4.available(couponDiscount3));
        assertTrue(paymentMethod4.available(couponDiscount4));
        assertTrue(paymentMethod5.available(couponDiscount1));
        assertTrue(paymentMethod5.available(couponDiscount2));
        assertTrue(paymentMethod5.available(couponDiscount3));
        assertTrue(paymentMethod5.available(couponDiscount4));

        assertFalse(paymentMethod1.available(couponDiscount2));
        assertFalse(paymentMethod1.available(couponDiscount3));
        assertFalse(paymentMethod1.available(couponDiscount4));
        assertFalse(paymentMethod2.available(couponDiscount2));
        assertFalse(paymentMethod2.available(couponDiscount3));
        assertFalse(paymentMethod2.available(couponDiscount4));
        assertFalse(paymentMethod3.available(couponDiscount3));
        assertFalse(paymentMethod3.available(couponDiscount4));

    }
}
