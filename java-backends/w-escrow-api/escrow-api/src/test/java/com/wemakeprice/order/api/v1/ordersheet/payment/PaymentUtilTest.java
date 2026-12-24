package com.wemakeprice.order.api.v1.ordersheet.payment;

import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.UserClassifyType;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;


public class PaymentUtilTest {

    @Test
    public void 앱_일반회원_일때_위메프페이_포함() {
        //given
        UserAgentType userAgentType = UserAgentType.APP;
        long mid = 1L;
        UserClassifyType userClassifyType = UserClassifyType.NORMAL;

        //when
        boolean includeWonder = PaymentUtil.includeWonder(userAgentType, mid, userClassifyType);


        //then
        assertThat(includeWonder).isEqualTo(true);
    }


    @Test
    public void 앱_비지니스회원_일때_위메프페이_포함하지_않음() {
        //given
        UserAgentType userAgentType = UserAgentType.APP;
        long mid = 1L;
        UserClassifyType userClassifyType = UserClassifyType.BUSINESS;

        //when
        boolean includeWonder = PaymentUtil.includeWonder(userAgentType, mid, userClassifyType);


        //then
        assertThat(includeWonder).isEqualTo(false);
    }

    @Test
    public void 앱_비회원_일때_위메프페이_포함하지_않음() {
        //given
        UserAgentType userAgentType = UserAgentType.APP;
        long mid = 0L;
        UserClassifyType userClassifyType = UserClassifyType.NORMAL;

        //when
        boolean includeWonder = PaymentUtil.includeWonder(userAgentType, mid, userClassifyType);


        //then
        assertThat(includeWonder).isEqualTo(false);
    }

    @Test
    public void 모바일웹_일반회원_일때_위메프페이_포함() {
        //given
        UserAgentType userAgentType = UserAgentType.MWEB;
        long mid = 1L;
        UserClassifyType userClassifyType = UserClassifyType.NORMAL;

        //when
        boolean includeWonder = PaymentUtil.includeWonder(userAgentType, mid, userClassifyType);


        //then
        assertThat(includeWonder).isEqualTo(true);
    }

    @Test
    public void 모바일웹_비지니스회원_일때_위메프페이_포함하지_않음() {
        //given
        UserAgentType userAgentType = UserAgentType.MWEB;
        long mid = 1L;
        UserClassifyType userClassifyType = UserClassifyType.BUSINESS;

        //when
        boolean includeWonder = PaymentUtil.includeWonder(userAgentType, mid, userClassifyType);


        //then
        assertThat(includeWonder).isEqualTo(false);
    }

    @Test
    public void 모바일웹_비회원_일때_위메프페이_포함하지_않음() {
        //given
        UserAgentType userAgentType = UserAgentType.MWEB;
        long mid = 0L;
        UserClassifyType userClassifyType = UserClassifyType.NORMAL;

        //when
        boolean includeWonder = PaymentUtil.includeWonder(userAgentType, mid, userClassifyType);


        //then
        assertThat(includeWonder).isEqualTo(false);
    }


    @Test
    public void PC는_위메프페이_포함하지_않음() {
        //given
        UserAgentType userAgentType = UserAgentType.PC;
        long mid = 1L;
        UserClassifyType userClassifyType = UserClassifyType.NORMAL;

        //when
        boolean includeWonder = PaymentUtil.includeWonder(userAgentType, mid, userClassifyType);


        //then
        assertThat(includeWonder).isEqualTo(false);
    }
}