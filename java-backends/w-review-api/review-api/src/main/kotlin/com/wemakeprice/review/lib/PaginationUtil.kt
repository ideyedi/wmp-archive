package com.wemakeprice.review.lib

import com.wemakeprice.review.common.dto.Pagination
import com.wemakeprice.review.core.exception.ReviewNotValidRangeException
import kotlin.math.max
import kotlin.math.min

object PaginationUtil {
    fun getOffsetByPage(page: Long, limit: Long) = max((page - 1) * limit, 0)

    /**
     * 페이지 생성
     *
     * @param page 현재 페이지
     * @param limit 화면당 보여줄 게시물 개수
     * @param pageCount 화면당 보여줄 페이지 개수
     * @param totalCount 전체 게시물 개수
     */
    fun createPagination(page: Long, limit: Long, pageCount: Long, totalCount: Long) =
            Unit.also {
                if (page <= 0 || limit <= 0 || pageCount <= 0 || totalCount < 0) {
                    throw ReviewNotValidRangeException()
                }
            }.let {
                if (totalCount == 0L) {
                    return@let Pagination(
                            blockStart = 1,
                            blockEnd = 1,
                            page = 1,
                            limit = limit,
                            totalCount = 0,
                            totalPage = 0
                    )
                }

                ((page / pageCount) * pageCount).let { startBlock ->
                    val totalPage = (totalCount / limit) + if (totalCount % limit == 0L) {
                        0
                    } else {
                        1
                    }

                    if (page > totalPage) {
                        throw ReviewNotValidRangeException()
                    }

                    Pagination(
                            blockStart = min(startBlock + 1, page),
                            blockEnd = min(startBlock + if (pageCount == 1L) {
                                0
                            } else {
                                pageCount
                            }, totalPage),
                            page = page,
                            limit = limit,
                            totalCount = totalCount,
                            totalPage = totalPage
                    )
                }
            }
}