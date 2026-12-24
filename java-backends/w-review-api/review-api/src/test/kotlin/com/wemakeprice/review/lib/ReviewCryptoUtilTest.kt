package com.wemakeprice.review.lib

import org.junit.Test
import kotlin.test.assertEquals

class ReviewCryptoUtilTest {
    @Test
    fun `암호화 복호화 테스트`() {
        val testLongVal = 18321952L
        val testStringVal = "testUserText"
        val encryptedLongStr = "MTgzMjE5NTI="
        val encryptedStringStr = "dGVzdFVzZXJUZXh0"

        ReviewCryptoUtil.encrypt(testLongVal).also {
            assertEquals(encryptedLongStr, it)
        }

        ReviewCryptoUtil.encrypt(testLongVal.toString()).also {
            assertEquals(encryptedLongStr, it)
        }

        ReviewCryptoUtil.decrypt(encryptedLongStr).also {
            assertEquals(testLongVal.toString(), it)
        }

        ReviewCryptoUtil.encrypt(testStringVal).also {
            assertEquals(encryptedStringStr, it)
        }

        ReviewCryptoUtil.decrypt(encryptedStringStr).also {
            assertEquals(testStringVal, it)
        }
    }
}