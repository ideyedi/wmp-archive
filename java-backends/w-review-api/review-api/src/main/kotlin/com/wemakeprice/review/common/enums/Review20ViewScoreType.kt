package com.wemakeprice.review.common.enums

/**
 * FIXME. 클래스명 명명 요망. 현재 mybatis 충돌로 인해 이상한 이름을 지었음
 */
enum class Review20ViewScoreType(val satisfaction: Int) {
    TOTAL(0),
    SCORE1(1),
    SCORE2(2),
    SCORE3(3),
    SCORE4(4),
    SCORE5(5);
}