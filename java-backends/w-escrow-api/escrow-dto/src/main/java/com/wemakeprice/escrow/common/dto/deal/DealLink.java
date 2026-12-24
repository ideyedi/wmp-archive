package com.wemakeprice.escrow.common.dto.deal;

import com.wemakeprice.escrow.common.dto.ad.Option;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@ToString
@Setter
@Getter
public class DealLink {

    private String type; // 링크 유형 (LIVE_DEAL: 레거시 딜, DEAL: 배송2.0, PROD: 배송2.0 상품)
    private String value; // 딜/상품 번호
    private Option option;
}
