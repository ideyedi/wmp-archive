package com.wemakeprice.order.adaptor.v1.ordersheet.friendrecommend;

import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpHeaders;

@Getter
@Setter
public class ReceivePolicyRequest {

    @Schema(description = "wmp-mid", required = true)
    private Long mid;

    @Schema(description = "딜/상품 번호", required = true)
    private Long dealProdNo;

    @Schema(description = "딜/상품 구분 (딜: D, 상품: P)", required = true)
    private String dealProdClassification;

    public static ReceivePolicyRequest create(Long mid, Long dealProdNo, String dealProdClassification) {
        ReceivePolicyRequest request = new ReceivePolicyRequest();
        request.setMid(mid);
        request.setDealProdNo(dealProdNo);
        request.setDealProdClassification(dealProdClassification);
        return request;
    }

    public String createQueryString() {
        return "?dealProdNo=" + this.dealProdNo + "&dealProdClassification=" + this.dealProdClassification;
    }

    public HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.add(WmpHeaderKey.MID, String.valueOf(this.mid));
        return headers;
    }
}

