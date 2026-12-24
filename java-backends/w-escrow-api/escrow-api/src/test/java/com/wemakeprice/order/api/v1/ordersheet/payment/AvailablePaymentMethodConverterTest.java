package com.wemakeprice.order.api.v1.ordersheet.payment;

import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.admin.PaymentMethod;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.AvailablePaymentMethodList;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class AvailablePaymentMethodConverterTest {
    @Test
    public void test() {
        //given
        List<PaymentMethod> paymentMethods = new ArrayList<>();
        AvailablePaymentMethodConverter converter = new AvailablePaymentMethodConverter(new CardFreeInterestConverter());

        PaymentMethod paymentMethod = new PaymentMethod();
        paymentMethod.setParentMethodCd(ParentMethodCd.CARD.getName());
        paymentMethod.setMethodCd("A");
        paymentMethod.setMethodNm("A-Name");
        paymentMethod.setWmpCardFree("5-5:5:5");
        paymentMethod.setParentDisplay("Y");

        paymentMethods.add(paymentMethod);

        //when
        AvailablePaymentMethodList availablePaymentMethodList = converter.convert(paymentMethods,true);

        //then
        assertThat(availablePaymentMethodList).isNotNull();
    }

}