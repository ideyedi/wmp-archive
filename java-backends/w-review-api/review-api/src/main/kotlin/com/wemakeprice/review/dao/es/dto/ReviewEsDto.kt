package com.wemakeprice.review.dao.es.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.dao.wmp_review.entity.custom.ReviewEsDtoInterface
import lombok.ToString
import java.math.BigInteger

@ToString
class ReviewEsDto(
        val id: BigInteger,
        val document: ReviewEsDtoWithoutId
)

@ToString
class ReviewEsDtoWithoutId {
    constructor()

    constructor(esReviews: ReviewEsDtoInterface) {
        reviewSeq = esReviews.reviewSeq
        prodNo = esReviews.prodNo
        prodNm = esReviews.prodNm
        optTitle = esReviews.optTitle
        reviewMId = esReviews.reviewMId!!
        content = esReviews.content
        reviewContent = esReviews.reviewContent
        regDate = esReviews.regDate
        modifyDate = esReviews.modifyDate
        nickname = esReviews.nickname
        profileImageUri = esReviews.profileImageUri
        attachCount = esReviews.attachCount
        attachVodCount = esReviews.attachVodCount
        blindYn = esReviews.blindYn
        delYn = esReviews.delYn
        exposureYn = esReviews.exposureYn
        isExposeReview = esReviews.exposeReview
        isAdult = esReviews.adult
        // TODO : topicSeqs, topicNames는 채널리뷰에 사용 -> 철수함에 따라 삭제 확인 필요
        topicSeqs = esReviews.topicSeqs?.split(",")
        topicNames = esReviews.topicNames?.split(",")
        gcateCds = esReviews.gcateCds?.split(",")
        categoryNames = esReviews.categoryNames?.split(",")
        // PROD_NO == 0 인경우 채널리뷰의 대댓글을 뜻한다.(PROD_NO가 없는경우)
        wmpReview = esReviews.wmpReview

    }

    @JsonProperty(value = "review_seq")
    lateinit var reviewSeq: BigInteger

    @JsonProperty(value = "prod_no")
    lateinit var prodNo: BigInteger

    @JsonProperty(value = "prod_nm")
    var prodNm: String? = null

    @JsonProperty(value = "opt_title")
    var optTitle: String? = null

    @JsonProperty(value = "review_m_id")
    var reviewMId: Long = 0

    @JsonProperty(value = "review_content")
    var reviewContent: String? = null

    @JsonProperty(value = "content")
    var content: String? = null

    @JsonProperty(value = "reg_date")
    lateinit var regDate: String

    @JsonProperty(value = "modify_date")
    lateinit var modifyDate: String

    @JsonProperty(value = "nickname")
    lateinit var nickname: String

    @JsonProperty(value = "profile_image_uri")
    var profileImageUri: String? = null

    @JsonProperty(value = "attach_count")
    var attachCount: Int = 0

    @JsonProperty(value = "attach_vod_count")
    var attachVodCount: Int = 0

    @JsonProperty(value = "blind_yn")
    lateinit var blindYn: String

    @JsonProperty(value = "del_yn")
    lateinit var delYn: String

    @JsonProperty(value = "exposure_yn")
    lateinit var exposureYn: String

    @JsonProperty(value = "is_adult")
    var isAdult: Int = 0

    @JsonProperty(value = "is_expose_review")
    var isExposeReview: Int? = null

    @JsonProperty(value = "topic_seqs")
    var topicSeqs: List<String>? = null

    @JsonProperty(value = "topic_names")
    var topicNames: List<String>? = null

    @JsonProperty(value = "wmp_review")
    var wmpReview: Int = 0

    @JsonProperty(value = "category_names")
    var categoryNames: List<String>? = null

    @JsonProperty(value = "gcate_cds")
    var gcateCds: List<String>? = null
}