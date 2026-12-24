package com.wemakeprice.escrow.domain.order.create.validator;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ShippingAddressValidationTest {

    @Test
    public void isEmptyAddress() {
        ShippingAddressValidation validation = ShippingAddressValidation.builder()
                .address("").build();
        assertThat(validation.isTarget()).isFalse();
    }

    @Test
    public void isJibunAddress() {
        ShippingAddressValidation validation = ShippingAddressValidation.builder()
                .address("충북 청주시 흥덕구 봉명2동").zipcode("361-830").build();
        assertThat(validation.isTarget()).isFalse();
    }

    @Test
    public void isEnglishAddress1() {
        ShippingAddressValidation validation = ShippingAddressValidation.builder()
                .address("8 Maebong 4-gil, Deokjin-gu,").zipcode("12345").build();
        assertThat(validation.isTarget()).isFalse();
    }

    @Test
    public void isEnglishAddress2() {
        ShippingAddressValidation validation = ShippingAddressValidation.builder()
                .address("Maebong 4-gil, Deokjin-gu,").zipcode("12345").build();
        assertThat(validation.isTarget()).isFalse();
    }

    @Test
    public void isNotRegion() {
        ShippingAddressValidation validation = ShippingAddressValidation.builder()
                .address("개성시 개성면").zipcode("12345").build();
        assertThat(validation.isTarget()).isFalse();
    }

    @Test
    public void isTarget1() {
        ShippingAddressValidation validation = ShippingAddressValidation.builder()
                .address("경상북도 울진군 죽변면").zipcode("12345").build();
        assertThat(validation.isTarget()).isTrue();
    }

    @Test
    public void isTarget2() {
        ShippingAddressValidation validation = ShippingAddressValidation.builder()
                .address("서울특별시 동대문구 한천로11길 10-1").zipcode("12345").build();
        assertThat(validation.isTarget()).isTrue();
    }

    @Test
    public void isTarget3() {
        ShippingAddressValidation validation = ShippingAddressValidation.builder()
                .address("경기도 광명시 안양천로").zipcode("12345").build();
        assertThat(validation.isTarget()).isTrue();
    }

    @Test
    public void getAddress() {
        ShippingAddressValidation validation = ShippingAddressValidation.builder()
                .address("서울특별시 강남구 테헤란로 625 (삼성동)").zipcode("12345").build();
        assertThat(validation.getAddress()).isEqualTo("서울특별시 강남구 테헤란로 625");
    }
}