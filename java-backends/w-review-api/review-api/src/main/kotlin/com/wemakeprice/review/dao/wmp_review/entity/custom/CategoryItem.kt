package com.wemakeprice.review.dao.wmp_review.entity.custom

import java.io.Serializable
import javax.persistence.Entity
import javax.persistence.Id

interface CategoryItem {
        val lcateCd: Long
        val mcateCd: Long
        val scateCd: Long?
        val dcateCd: Long?
        val cateNm: String
        val hasSameQuestion: Boolean
}

@Entity
data class CategoryItemEntity(
        override val lcateCd: Long,
        override val mcateCd: Long,
        override val scateCd: Long?,
        override val dcateCd: Long?,
        @Id
        override val cateNm: String,
        override val hasSameQuestion: Boolean
) : Serializable, CategoryItem