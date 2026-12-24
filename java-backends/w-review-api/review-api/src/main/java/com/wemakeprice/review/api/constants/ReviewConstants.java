package com.wemakeprice.review.api.constants;

public class ReviewConstants {

    private ReviewConstants() {
        throw new AssertionError("Could not create an instance.");
    }

    /**
     * 구매후기 평점만 노출일 경우 상품 API 에서 넘어오는 reviewDispYn 값.
     */
    public static final String REVIEW_ONLY_POINT_VIEW_CODE = "P";

    public static final String BOOL_FLAG_Y = "Y";
    public static final String BOOL_FLAG_N = "N";
}
