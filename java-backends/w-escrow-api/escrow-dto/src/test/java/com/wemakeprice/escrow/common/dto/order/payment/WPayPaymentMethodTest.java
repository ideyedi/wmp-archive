package com.wemakeprice.escrow.common.dto.order.payment;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;


public class WPayPaymentMethodTest {
    @Test
    public void testCreateEvent() {
        //given
        String type = "TOSS";
        String name = "토스";

        WPayPaymentMethod paymentMethod = WPayPaymentMethod.builder()
                .type(type)
                .name(name)
                .build();

        //when
        //then
        assertThat(paymentMethod).isNotNull();

        assertThat(paymentMethod.getType()).isEqualTo(type);
        assertThat(paymentMethod.getName()).isEqualTo(name);

        assertThat(paymentMethod.isActiveEvent()).isFalse();

        assertThat(paymentMethod.getEventName()).isNullOrEmpty();
        assertThat(paymentMethod.getMobileImgUrl()).isNullOrEmpty();
        assertThat(paymentMethod.getActiveMobileImgUrl()).isNullOrEmpty();
    }

    @Test
    public void testUpdateEvent() {
        //given
        String type = "TOSS";
        String name = "토스";

        WPayPaymentMethod tossPayment = WPayPaymentMethod.builder()
                .type(type)
                .name(name)
                .build();

        WPayEvent tossEvent = new WPayEvent();
        tossEvent.setEventType(type);
        tossEvent.setEventName("토스 10% 페이백");
        tossEvent.setMobileImgUrl("http://toss.com/event1.jpg");
        tossEvent.setActiveMobileImgUrl("http://toss.com/event2.jpg");

        //when
        WPayPaymentMethod result = tossPayment.applyEvent(tossEvent);

        //then
        assertThat(result).isNotNull();

        assertThat(result.getType()).isEqualTo(type);
        assertThat(result.getName()).isEqualTo(name);

        assertThat(result.isActiveEvent()).isTrue();

        assertThat(result.getEventName()).isEqualTo(tossEvent.getEventName());
        assertThat(result.getMobileImgUrl()).isEqualTo(tossEvent.getMobileImgUrl());
        assertThat(result.getActiveMobileImgUrl()).isEqualTo(tossEvent.getActiveMobileImgUrl());
    }
}