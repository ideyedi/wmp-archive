package com.wemakeprice.review.dao.wmp_review.entity.custom

import org.hibernate.annotations.Immutable
import java.io.Serializable
import java.math.BigInteger
import java.util.*
import javax.persistence.Column
import javax.persistence.Entity
import javax.persistence.Id

@Entity
@Immutable
data class ReviewSns(
        @Id
        @Column(name = "review_seq")
        var reviewSeq: BigInteger = 0.toBigInteger(),

        @Column(name = "prod_no")
        var productNo: BigInteger = 0.toBigInteger(),

        @Column(name = "order_opt_no")
        var orderOptNo: BigInteger = 0.toBigInteger(),

        @Column(name = "prod_nm")
        var productName: String = "",

        @Column(name = "opt_title")
        var optionName: String = "",

        @Column(name = "review_m_id")
        var mId: Long = 0,

        @Column(name = "blind_yn")
        var blindYn: String = "",

        @Column(name = "experience_group_yn")
        var experienceGroupYn: String = "",

        @Column(name = "order_satisfaction")
        var satisfaction: Int = 0,

        @Column(name = "is_adult")
        var isAdult: Boolean = true,

        @Column(name = "is_expose_review")
        var isExposeReview: Boolean = true,

        @Column(name = "review_content")
        var review10Content: String = "",

        @Column(name = "content")
        var review20Content: String? = null,

        @Column(name = "helpful_count")
        var helpfulCount: Long = 0,

        @Column(name = "reg_date")
        var reviewDate: Date = Date(),

        @Column(name = "expose_name_yn")
        var exposeNameYn: String? = null,

        @Column(name = "nickname")
        var nickname: String? = null,

        @Column(name = "profile_image_uri")
        var profileImageUri: String? = null,

        @Column(name = "user_name")
        var userName: String = "",

        @Column(name = "user_status")
        var userStatus: String = "",

        @Transient
        @Column(name = "is_best")
        var isBest: Boolean? = null
) : Serializable {
    companion object {
        val serialVersionUID = -2517851941873251690L;
    }

    fun getContent() =
            if (review20Content.isNullOrEmpty()) {
                review10Content
            } else {
                review20Content!!
            }
}