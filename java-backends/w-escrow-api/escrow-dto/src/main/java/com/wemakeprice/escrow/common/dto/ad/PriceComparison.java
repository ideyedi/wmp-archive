package com.wemakeprice.escrow.common.dto.ad;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@ToString
@Setter
@Getter
public class PriceComparison {

    private String epMinPrice; // 가격
    private String epChannelNm; // 가격 비교 사이트
    private String epInfo; // 기준일
    private String epMinPriceUnit; // 금액 단위
    private String epComparisonText;
}
