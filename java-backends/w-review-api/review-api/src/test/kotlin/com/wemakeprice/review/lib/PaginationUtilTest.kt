package com.wemakeprice.review.lib

import com.wemakeprice.review.core.exception.ReviewExceptionAbstract
import org.junit.Test
import org.springframework.http.HttpStatus
import kotlin.test.assertEquals

class PaginationUtilTest {
    @Test
    fun `페이징 허용되지 않은 값 테스트`() {
        try {
            PaginationUtil.createPagination(0, 10, 10, 163)
        } catch (e: ReviewExceptionAbstract) {
            assertEquals(HttpStatus.BAD_REQUEST, e.httpStatus)
            assertEquals(6103, e.code)
            assertEquals("허용되는 범위가 아닙니다.", e.message)
        }
        try {
            PaginationUtil.createPagination(-1, 10, 10, 163)
        } catch (e: ReviewExceptionAbstract) {
            assertEquals(HttpStatus.BAD_REQUEST, e.httpStatus)
            assertEquals(6103, e.code)
            assertEquals("허용되는 범위가 아닙니다.", e.message)
        }
        try {
            PaginationUtil.createPagination(1, 0, 10, 163)
        } catch (e: ReviewExceptionAbstract) {
            assertEquals(HttpStatus.BAD_REQUEST, e.httpStatus)
            assertEquals(6103, e.code)
            assertEquals("허용되는 범위가 아닙니다.", e.message)
        }
        try {
            PaginationUtil.createPagination(1, -1, 10, 163)
        } catch (e: ReviewExceptionAbstract) {
            assertEquals(HttpStatus.BAD_REQUEST, e.httpStatus)
            assertEquals(6103, e.code)
            assertEquals("허용되는 범위가 아닙니다.", e.message)
        }
        try {
            PaginationUtil.createPagination(1, 10, 0, 163)
        } catch (e: ReviewExceptionAbstract) {
            assertEquals(HttpStatus.BAD_REQUEST, e.httpStatus)
            assertEquals(6103, e.code)
            assertEquals("허용되는 범위가 아닙니다.", e.message)
        }
        try {
            PaginationUtil.createPagination(1, 10, -1, 163)
        } catch (e: ReviewExceptionAbstract) {
            assertEquals(HttpStatus.BAD_REQUEST, e.httpStatus)
            assertEquals(6103, e.code)
            assertEquals("허용되는 범위가 아닙니다.", e.message)
        }
        try {
            PaginationUtil.createPagination(1, 10, 10, -1)
        } catch (e: ReviewExceptionAbstract) {
            assertEquals(HttpStatus.BAD_REQUEST, e.httpStatus)
            assertEquals(6103, e.code)
            assertEquals("허용되는 범위가 아닙니다.", e.message)
        }
        try {
            PaginationUtil.createPagination(17, 10, 10, 163)
        } catch (e: ReviewExceptionAbstract) {
            assertEquals(HttpStatus.BAD_REQUEST, e.httpStatus)
            assertEquals(6103, e.code)
            assertEquals("허용되는 범위가 아닙니다.", e.message)
        }
        try {
            PaginationUtil.createPagination(1, 10, 10, 0)
        } catch (e: ReviewExceptionAbstract) {
            assertEquals(HttpStatus.BAD_REQUEST, e.httpStatus)
            assertEquals(6103, e.code)
            assertEquals("허용되는 범위가 아닙니다.", e.message)
        }
    }

    @Test
    fun `페이징 테스트1`() {
        PaginationUtil.createPagination(1, 10, 10, 163).also {
            assertEquals(1, it.blockStart)
            assertEquals(10, it.blockEnd)
            assertEquals(1, it.page)
            assertEquals(10, it.limit)
            assertEquals(163, it.totalCount)
            assertEquals(17, it.totalPage)
        }
    }

    @Test
    fun `페이징 테스트2`() {
        PaginationUtil.createPagination(5, 10, 10, 163).also {
            assertEquals(1, it.blockStart)
            assertEquals(10, it.blockEnd)
            assertEquals(5, it.page)
            assertEquals(10, it.limit)
            assertEquals(163, it.totalCount)
            assertEquals(17, it.totalPage)
        }
    }

    @Test
    fun `페이징 테스트3`() {
        PaginationUtil.createPagination(14, 10, 10, 163).also {
            assertEquals(11, it.blockStart)
            assertEquals(17, it.blockEnd)
            assertEquals(14, it.page)
            assertEquals(10, it.limit)
            assertEquals(163, it.totalCount)
            assertEquals(17, it.totalPage)
        }
    }

    @Test
    fun `페이징 테스트4`() {
        PaginationUtil.createPagination(162, 1, 1, 163).also {
            assertEquals(162, it.blockStart)
            assertEquals(162, it.blockEnd)
            assertEquals(162, it.page)
            assertEquals(1, it.limit)
            assertEquals(163, it.totalCount)
            assertEquals(163, it.totalPage)
        }
    }

    @Test
    fun `페이징 테스트5`() {
        PaginationUtil.createPagination(162, 10, 10, 1635).also {
            assertEquals(161, it.blockStart)
            assertEquals(164, it.blockEnd)
            assertEquals(162, it.page)
            assertEquals(10, it.limit)
            assertEquals(1635, it.totalCount)
            assertEquals(164, it.totalPage)
        }
    }

    @Test
    fun `페이징 테스트6`() {
        PaginationUtil.createPagination(4, 20, 5, 163).also {
            assertEquals(1, it.blockStart)
            assertEquals(5, it.blockEnd)
            assertEquals(4, it.page)
            assertEquals(20, it.limit)
            assertEquals(163, it.totalCount)
            assertEquals(9, it.totalPage)
        }
    }

    @Test
    fun `페이징 테스트7`() {
        PaginationUtil.createPagination(7, 20, 5, 163).also {
            assertEquals(6, it.blockStart)
            assertEquals(9, it.blockEnd)
            assertEquals(7, it.page)
            assertEquals(20, it.limit)
            assertEquals(163, it.totalCount)
            assertEquals(9, it.totalPage)
        }
    }

    @Test
    fun `페이징 테스트8`() {
        PaginationUtil.createPagination(9, 20, 5, 163).also {
            assertEquals(6, it.blockStart)
            assertEquals(9, it.blockEnd)
            assertEquals(9, it.page)
            assertEquals(20, it.limit)
            assertEquals(163, it.totalCount)
            assertEquals(9, it.totalPage)
        }
    }

    @Test
    fun `페이징 테스트9`() {
        PaginationUtil.createPagination(3, 21, 5, 163).also {
            assertEquals(1, it.blockStart)
            assertEquals(5, it.blockEnd)
            assertEquals(3, it.page)
            assertEquals(21, it.limit)
            assertEquals(163, it.totalCount)
            assertEquals(8, it.totalPage)
        }
    }

    @Test
    fun `페이징 테스트10`() {
        PaginationUtil.createPagination(8, 21, 5, 163).also {
            assertEquals(6, it.blockStart)
            assertEquals(8, it.blockEnd)
            assertEquals(8, it.page)
            assertEquals(21, it.limit)
            assertEquals(163, it.totalCount)
            assertEquals(8, it.totalPage)
        }
    }

    @Test
    fun `페이징 테스트11`() {
        PaginationUtil.createPagination(6, 6, 7, 163).also {
            assertEquals(1, it.blockStart)
            assertEquals(7, it.blockEnd)
            assertEquals(6, it.page)
            assertEquals(6, it.limit)
            assertEquals(163, it.totalCount)
            assertEquals(28, it.totalPage)
        }
    }

    @Test
    fun `페이징 테스트12`() {
        PaginationUtil.createPagination(9, 6, 7, 163).also {
            assertEquals(8, it.blockStart)
            assertEquals(14, it.blockEnd)
            assertEquals(9, it.page)
            assertEquals(6, it.limit)
            assertEquals(163, it.totalCount)
            assertEquals(28, it.totalPage)
        }
    }

    @Test
    fun `페이징 테스트13`() {
        PaginationUtil.createPagination(22, 6, 7, 163).also {
            assertEquals(22, it.blockStart)
            assertEquals(28, it.blockEnd)
            assertEquals(22, it.page)
            assertEquals(6, it.limit)
            assertEquals(163, it.totalCount)
            assertEquals(28, it.totalPage)
        }
    }

    @Test
    fun `페이징 테스트14`() {
        PaginationUtil.createPagination(21, 6, 7, 163).also {
            assertEquals(21, it.blockStart)
            assertEquals(28, it.blockEnd)
            assertEquals(21, it.page)
            assertEquals(6, it.limit)
            assertEquals(163, it.totalCount)
            assertEquals(28, it.totalPage)
        }
    }

    @Test
    fun `페이징 테스트15`() {
        PaginationUtil.createPagination(28, 6, 7, 163).also {
            assertEquals(28, it.blockStart)
            assertEquals(28, it.blockEnd)
            assertEquals(28, it.page)
            assertEquals(6, it.limit)
            assertEquals(163, it.totalCount)
            assertEquals(28, it.totalPage)
        }
    }
}