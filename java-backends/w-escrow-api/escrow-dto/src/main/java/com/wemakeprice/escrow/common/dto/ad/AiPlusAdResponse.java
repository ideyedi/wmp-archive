package com.wemakeprice.escrow.common.dto.ad;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@ToString
@Setter
@Getter
public class AiPlusAdResponse {

    private Integer idx;
    private String text;
    private String adText; // 광고 표기 텍스트
    private String adToolTip; // 광고 툴팁 텍스트
    private String adBaseLogUrl; // 광고 로그 전송 url
    private int adLogTimeOut; // 광고 로그 전송 timeout
    private String scrollType; // 스크롤 유형 (V: 상하, H: 좌우)
    @JsonProperty("data")
    private List<CartRecommendDeal> deals; // 추천, 리스팅 api 호출 후 상품 정보 리스트

}
