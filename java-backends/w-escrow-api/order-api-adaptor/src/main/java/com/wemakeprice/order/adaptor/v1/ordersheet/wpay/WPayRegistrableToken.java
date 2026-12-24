package com.wemakeprice.order.adaptor.v1.ordersheet.wpay;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class WPayRegistrableToken {
    /**
     * 결제수단
     */
    private String payMthd;

    /**
     * 하위 결제수단 (신한카드:CCLG / 신한은행:088)
     */
    private String payCd;

    /**
     * 화면에 노출할 명
     */
    private String showNm;

    /**
     * 해당 결제수단의 등록 이벤트 메시지
     */
    private String evntMsg;

    /**
     * 노출 순서
     */
    private Integer showStep;

    /**
     * 결제수단 이미지
     */
    private String minImgUrl;

    /**
     * 카드사 포인트 사용 가능 유무
     */
    private String cardPointUse;

    /**
     * 현금 영수증 선택 가능 유무
     */
    private String cashReceiptAvailable;

    /**
     * 토큰 타입 (2020.11.10 카카오뱅크 카드 연동으로 추가)
     */
    private String tokenType;
}
