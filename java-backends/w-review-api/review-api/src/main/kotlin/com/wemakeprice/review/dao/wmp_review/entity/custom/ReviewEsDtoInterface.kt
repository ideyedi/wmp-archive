package com.wemakeprice.review.dao.wmp_review.entity.custom

import java.math.BigInteger

interface ReviewEsDtoInterface {
    val reviewSeq: BigInteger
    val prodNo: BigInteger
    val prodNm: String
    val optTitle: String
    val reviewMId: Long
    val content: String
    val reviewContent: String
    val regDate: String
    val modifyDate: String
    val nickname: String
    val profileImageUri: String
    val attachCount: Int
    val attachVodCount: Int
    val blindYn: String
    val delYn: String
    val exposureYn: String
    val adult: Int
    val exposeReview: Int
    val topicSeqs: String
    val topicNames: String
    val wmpReview: Int
    val gcateCds: String
    val categoryNames: String
}