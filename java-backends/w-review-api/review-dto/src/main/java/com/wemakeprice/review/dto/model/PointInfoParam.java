package com.wemakeprice.review.dto.model;

import lombok.Data;

/**
 * 포인트 정보 전달 용도.
 */
@Data
public class PointInfoParam {

    private Review review;

    private long attachSeq = 0L;
}
