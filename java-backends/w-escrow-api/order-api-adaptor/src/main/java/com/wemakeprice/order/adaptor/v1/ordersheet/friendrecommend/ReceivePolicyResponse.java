package com.wemakeprice.order.adaptor.v1.ordersheet.friendrecommend;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReceivePolicyResponse {

    @Schema(description = "구매 적립률", required = true)
    private int purchaseAccumulateRate;

    @Schema(description = "추천 참여 여부", required = true)
    private String recommendReceiveYn;

    public static ReceivePolicyResponse fail() {
        ReceivePolicyResponse response = new ReceivePolicyResponse();
        response.setRecommendReceiveYn("N");
        return response;
    }
}

