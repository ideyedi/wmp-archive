package com.wemakeprice.escrow.api.service.friendrecommend;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

@ToString
@Getter
public class FriendRecommendOrderRequest {

    private final Long mid;
    private final Long purchaseNo;

    @Builder
    private FriendRecommendOrderRequest(Long mid, Long purchaseNo) {
        this.mid = mid;
        this.purchaseNo = purchaseNo;
    }
}
