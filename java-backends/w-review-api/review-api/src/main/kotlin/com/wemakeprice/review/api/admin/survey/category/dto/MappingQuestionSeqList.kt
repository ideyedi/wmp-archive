package com.wemakeprice.review.api.admin.survey.category.dto

data class MappingQuestionSeqList(
        val productQuestionSeqs: List<Long>,
        val customerQuestionSeqs: List<Long>
)