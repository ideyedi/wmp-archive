package com.wemakeprice.review.dao.wmp_review.entity.custom

import java.io.Serializable
import javax.persistence.Entity
import javax.persistence.Id

interface SurveyQuestionMappedCateCd {
    val questionSeq: Long
    val name: String
    val typeCd: String
    val inputTypeCd: String
    val cateCd: String
    val priority: Long
}

interface SurveyQuestionAttribute {
    val questionSeq: Long
    val name: String
    val managedName: String
    val typeCd: String
    val inputTypeCd: String
    val inputTypeText: String
    val objectiveValues: String
    val subjectiveValues: String
    val useYn: String
    val priority: Long
}

interface SurveyQuestionAttributeWithAnswerCount : SurveyQuestionAttribute {
    val minimumAnswerCount: Long
}

@Entity
data class SurveyQuestionAttributeEntity(
        @Id
        override val questionSeq: Long,
        override val name: String,
        override val managedName: String,
        override val typeCd: String,
        override val inputTypeCd: String,
        override val inputTypeText: String,
        override val objectiveValues: String,
        override val subjectiveValues: String,
        override val useYn: String,
        override val priority: Long
) : Serializable, SurveyQuestionAttribute