package com.wemakeprice.escrow.common.dto.review;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class ReviewValidRequest {
    private long mid;
    private long prodNo;
    private long optNo;

    public static ReviewValidRequest create(long mid, long prodNo, long optNo) {
        ReviewValidRequest reviewValidRequest = new ReviewValidRequest();
        reviewValidRequest.setMid(mid);
        reviewValidRequest.setProdNo(prodNo);
        reviewValidRequest.setOptNo(optNo);

        return reviewValidRequest;
    }
}
