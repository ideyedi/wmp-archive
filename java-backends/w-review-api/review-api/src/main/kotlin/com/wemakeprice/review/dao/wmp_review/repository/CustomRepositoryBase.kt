package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.lib.QueryUtil

open class CustomRepositoryBase {
    fun className(): String? = this::class.simpleName

    fun queryId(id: String) = "/* ${QueryUtil.Constants.hintPrefix} ${className()}.$id */"
}