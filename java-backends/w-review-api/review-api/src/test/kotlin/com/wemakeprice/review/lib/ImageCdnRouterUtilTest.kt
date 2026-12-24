package com.wemakeprice.review.lib

import org.junit.Test
import org.junit.runner.RunWith
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.junit4.SpringRunner
import kotlin.test.assertEquals

@RunWith(SpringRunner::class)
@SpringBootTest
class ImageCdnRouterUtilTest {
    @Autowired
    private lateinit var imageCdnRouteUtil: ImageCdnRouteUtil

    @Test
    fun `전달받은 숫자를 기반으로 cdn 서버가 바뀌어서 나와야 한다`() {
        assertEquals("https://internal.example.com", imageCdnRouteUtil.getCdnServer(0))
        assertEquals("https://internal.example.com", imageCdnRouteUtil.getCdnServer(1))
        assertEquals("https://internal.example.com", imageCdnRouteUtil.getCdnServer(2))
        assertEquals("https://internal.example.com", imageCdnRouteUtil.getCdnServer(3))
    }

    @Test
    fun `전달받은 숫자를 기반으로 cdn 리소스로 바뀌어서 나와야 한다`() {
        val domainAndPrefix = fun(serverNumber: Int) = "https://review-dev0${serverNumber}.internal.example.com/review"
        val getCdnAddress = fun(serverIndex: Int) =
                imageCdnRouteUtil.getCdnReviewImage("https://internal.example.com/review/efg?123x456",
                                                    serverIndex)

        assertEquals("${domainAndPrefix(1)}/efg?123x456", getCdnAddress(0))
        assertEquals("${domainAndPrefix(2)}/efg?123x456", getCdnAddress(1))
        assertEquals("${domainAndPrefix(3)}/efg?123x456", getCdnAddress(2))
        assertEquals("${domainAndPrefix(1)}/efg?123x456", getCdnAddress(3))
    }

    @Test
    fun `과거 주소도 전달받은 숫자를 기반으로 cdn 리소스로 바뀌어서 나와야 한다`() {
        val domainAndPrefix = fun(serverNumber: Int) = "https://review-dev0${serverNumber}.internal.example.com/review"
        val getCdnAddress = fun(serverIndex: Int) =
                imageCdnRouteUtil.getCdnReviewImage("https://internal.example.com/review/efg?123x456",
                                                    serverIndex)

        assertEquals("${domainAndPrefix(1)}/efg?123x456", getCdnAddress(0))
        assertEquals("${domainAndPrefix(2)}/efg?123x456", getCdnAddress(1))
        assertEquals("${domainAndPrefix(3)}/efg?123x456", getCdnAddress(2))
        assertEquals("${domainAndPrefix(1)}/efg?123x456", getCdnAddress(3))
    }

    @Test
    fun `프로필 이미지도 전달받은 숫자를 기반으로 cdn 리소스로 바뀌어서 나와야 한다`() {
        val domainAndPrefix = fun(serverNumber: Int) = "https://review-dev0${serverNumber}.internal.example.com/profile"
        val getCdnAddress = fun(serverIndex: Int) =
                imageCdnRouteUtil.getCdnProfileImage("https://internal.example.com/profile/efg?123x456",
                                                     serverIndex)

        assertEquals("${domainAndPrefix(1)}/efg?123x456", getCdnAddress(0))
        assertEquals("${domainAndPrefix(2)}/efg?123x456", getCdnAddress(1))
        assertEquals("${domainAndPrefix(3)}/efg?123x456", getCdnAddress(2))
        assertEquals("${domainAndPrefix(1)}/efg?123x456", getCdnAddress(3))
    }
}