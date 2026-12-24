package com.wemakeprice.review.common

import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.lib.TestV4
import org.junit.Test
import org.junit.experimental.categories.Category
import org.springframework.beans.factory.annotation.Autowired
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@Category(TestV4::class)
class HtmlParseUtilTest : ReviewTestAbstract() {
    @Autowired
    private lateinit var ogTagService: OgTagService

    @Test
    fun `og 태그 파싱 - 위메프`() {
        val uri = "https://internal.example.com"

        ogTagService.getOgTagInfo(uri).also {
            assertEquals(uri, it.uri)
            assertNotNull(it.imageUri)
            assertNotNull(it.title)
            assertNotNull(it.description)
        }
    }

    @Test
    fun `og 태그 파싱 - 없는 주소`() {
        val uri = "http://not.found.url"

        ogTagService.getOgTagInfo(uri).also {
            assertEquals(uri, it.uri)
            assertEquals("", it.imageUri)
            assertEquals("", it.title)
            assertEquals("", it.description)
        }
    }

    @Test
    fun `og 태그 파싱 - 빈 URL`() {
        val uri = ""

        ogTagService.getOgTagInfo(uri).also {
            assertEquals(uri, it.uri)
            assertEquals("", it.imageUri)
            assertEquals("", it.title)
            assertEquals("", it.description)
        }
    }
}
