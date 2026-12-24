package com.wemakeprice.review.api.util;

public class PointUtils {

    private PointUtils() {
        throw new AssertionError("Could not create an instance.");
    }

    /**
     * 전체 평점 합계와 전체 개수를 입력하면 실사용 평점을 반환한다.
     * 합계는 orderSatisfaction + shipSatisfaction 이다
     */
    public static float calcTotalPointLong(Long totalPoint, Integer totalCount) {
        if (totalCount == null || totalCount == 0) {
            return (float) 0.0;
        }
        totalPoint = totalPoint == null ? 0 : totalPoint;
        return (float) Math.round((float) totalPoint / totalCount / 2 * 10) / 10;
    }

    public static float calcTotalPoint(Integer totalPoint, Integer totalCount) {
        return calcTotalPointLong((long) totalPoint, totalCount);
    }
}
