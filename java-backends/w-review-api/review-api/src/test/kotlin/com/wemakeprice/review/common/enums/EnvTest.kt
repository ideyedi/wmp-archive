package com.wemakeprice.review.common.enums

import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.common.constants.Env
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.core.env.Environment
import kotlin.test.assertEquals

class EnvTest: ReviewTestAbstract() {
    @Autowired
    lateinit var env: Environment

    @Test
    fun `getEnv`() {
        assertEquals(Env.LOCAL, Env.getEnv(env), "env")
    }
}