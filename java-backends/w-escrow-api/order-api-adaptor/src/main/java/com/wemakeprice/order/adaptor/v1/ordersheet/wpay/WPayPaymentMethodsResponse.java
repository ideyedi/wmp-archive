package com.wemakeprice.order.adaptor.v1.ordersheet.wpay;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@ToString
public class WPayPaymentMethodsResponse {
    /**
     * 위메프 회원 ID
     */
    private String mid;

    /**
     * 결제수단이 모두 포함된 토큰
     */
    private List<WPayMyToken> orderByTokenList;

    /**
     * 쿠폰 종류
     */
    private List<WPayCpn> cpnList;

    /**
     * 원더포인트 가용 금액
     */
    private long wpntAt;

    /**
     * CI 확인 여부
     * 1) 위메프와 위메프페이 CI가 일치할 경우 → Y
     * 2) 위메프페이에 임시 CI로 존재할 경우 → Y
     * 3) 위메프페이에 CI가 존재하지 않을 경우 → Y
     * 4) 위메프에 CI가 존재하지 않을 경우 → Y
     */
    private String confirmedKeyYn;

    /**
     * CI
     */
    private String userKey;

    /**
     * 위메프 회원 성명
     */
    private String userName;

    /**
     * 위메프 회원 휴대폰번호
     */
    private String userPhone;

    /**
     * CI 유효성 여부 (임시 CI가 아닐경우 Y)
     */
    private String validKeyYn;
}
