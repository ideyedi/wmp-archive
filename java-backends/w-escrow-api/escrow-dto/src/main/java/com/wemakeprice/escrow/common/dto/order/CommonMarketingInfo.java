package com.wemakeprice.escrow.common.dto.order;

import com.wemakeprice.escrow.common.Constants;
import lombok.Data;

import java.util.List;

/**
 * 공통 마케팅 정보용
 * front에서만 사용중
 */
@Data
public class CommonMarketingInfo {

    private String marketingName;       // 마케팅스크립트 이름(ex:facebook)
    private String contentType;         // 상품/딜 구분
    private String currency;            // 통화(KRW)
    private List<String> prodNos;       // 상품 번호s
    private List itemPrice;             // 단품 가격s(옵션기준)
    private long totPrice;              // 총 구매 금액(상품)
    private int totProdQty;             // 구매개수(상품)
    private int totOptQty;              // 구매개수(옵션)

    /** facebook 기본 값 */
    public void initFaceBook() {
        this.marketingName = Constants.FACEBOOK;
        this.contentType = "product";
        this.currency = "KRW";
    }
}
