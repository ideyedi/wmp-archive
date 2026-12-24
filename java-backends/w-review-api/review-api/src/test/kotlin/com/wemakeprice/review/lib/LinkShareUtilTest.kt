package com.wemakeprice.review.lib

import com.wemakeprice.review.common.constants.Env
import org.junit.Test
import org.junit.runner.RunWith
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.junit4.SpringRunner
import kotlin.test.assertEquals

@RunWith(SpringRunner::class)
@SpringBootTest
class LinkShareUtilTest {
    @Autowired
    private lateinit var linkShareUtil: LinkShareUtil

    @Test
    fun `도메인용 환경정보 추가 getEnvUrl 함수가 정상 처리 되어야 한다`() {

        linkShareUtil.getEnvUrl(Env.LOCAL).run {
            assertEquals("-local", this)
        }
        linkShareUtil.getEnvUrl(Env.DEV).run {
            assertEquals("-dev", this)
        }
        linkShareUtil.getEnvUrl(Env.QA).run {
            assertEquals("-qa", this)
        }
        linkShareUtil.getEnvUrl(Env.STG).run {
            assertEquals("-stg", this)
        }
        linkShareUtil.getEnvUrl(Env.PROD).run {
            assertEquals("", this)
        }
    }
}