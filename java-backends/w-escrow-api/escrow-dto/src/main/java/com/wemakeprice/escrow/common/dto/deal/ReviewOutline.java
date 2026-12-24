package com.wemakeprice.escrow.common.dto.deal;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@ToString
@Setter
@Getter
public class ReviewOutline {

    private Long reviewSeq; // 리뷰 번호
    private Long prodNo; // 상품 아이디
    private String review; // 리뷰 내용
}
