package com.wemakeprice.review.dao.wmp_review.entity.custom

import javax.persistence.Column
import javax.persistence.Entity
import javax.persistence.Id

@Entity
data class PreSatisfactionRate(
        @Id
        @Column(name = "score5")
        var score5: Int = 0,

        @Column(name = "score4")
        var score4: Int = 0,

        @Column(name = "score3")
        var score3: Int = 0,

        @Column(name = "score2")
        var score2: Int = 0,

        @Column(name = "score1")
        var score1: Int = 0
)