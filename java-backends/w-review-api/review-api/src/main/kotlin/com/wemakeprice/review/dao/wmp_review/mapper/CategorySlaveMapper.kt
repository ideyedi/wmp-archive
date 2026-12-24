package com.wemakeprice.review.dao.wmp_review.mapper

import com.wemakeprice.review.api.category.v4.dto.DetailCategory
import com.wemakeprice.review.api.config.db.annotation.SlaveConnection

@SlaveConnection
interface CategorySlaveMapper {
    fun selectDetailCategoryList(dcateCd: List<Long>): List<DetailCategory>
}