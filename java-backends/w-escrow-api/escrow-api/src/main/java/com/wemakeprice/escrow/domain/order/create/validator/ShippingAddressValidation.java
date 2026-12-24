package com.wemakeprice.escrow.domain.order.create.validator;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.regex.Pattern;

@Getter
@Builder
public class ShippingAddressValidation {

    private String address;
    private String zipcode;

    public String getAddress() {
        if (address.contains("(")) {
            return address.substring(0, address.indexOf("(")).trim();
        } else {
            return address;
        }
    }

    private boolean isNotEnglishAddress() {
        return !Pattern.matches("^[a-zA-Z0-9]*$", address);
    }

    /**
     * 검증 조건
     * 1. 지번과 도로명 주소, 우편번호가 모두 입력 된 경우
     * 2. 우편번호가 5자리인 경우 (도로명 주소= 5자리)
     * 3. 영어 주소가 아닌 경우 (숫자 또는 알파벳으로 주소가 시작)
     * 4. 주소가 대한민국 행정 구역명으로 시작하는 경우 (서울, 부산, 대구, 인천, 광주, 대전, 울산, 세종, 경기, 강원, 충청, 전라, 경상, 제주)
     */
    public boolean isTarget() {
        return StringUtils.isNotEmpty(address)
                && zipcode.length() == 5
                && isNotEnglishAddress()
                && Region.inRegion(address);
    }
}

@Getter
@AllArgsConstructor
enum Region {
    SEOUL("서울"),
    BUSAN("부산"),
    DAEGU("대구"),
    INCHEON("인천"),
    GWANGJU("광주"),
    DAEJEON("대전"),
    ULSAN("울산"),
    SEJONG("세종"),
    JEJU("제주"),
    GG("경기"),
    GW("강원"),
    CC("충청"),
    JL("전라"),
    GS("경상");

    private String name;

    public static boolean inRegion(String address) {
        return Arrays.stream(Region.values()).anyMatch(r -> address.indexOf(r.getName()) == 0);
    }
}