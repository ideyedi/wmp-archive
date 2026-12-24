package com.wemakeprice.review.dao.wmp_review.entity.custom

import java.io.Serializable
import javax.persistence.Column
import javax.persistence.Entity
import javax.persistence.Id

@Entity
data class UserRankingResult(
        @Id
        @Column(name = "m_id")
        var mId: Long,

        @Column(name = "ranking")
        var ranking: Long,

        @Column(name = "profile_image_uri")
        var profileImageUri: String,

        @Column(name = "user_name")
        var userName: String,

        @Column(name = "user_status")
        var userStatus: String,

        @Column(name = "review_count")
        var reviewCount: Long,

        @Column(name = "helpful_count")
        var helpfulCount: Long
) : Serializable