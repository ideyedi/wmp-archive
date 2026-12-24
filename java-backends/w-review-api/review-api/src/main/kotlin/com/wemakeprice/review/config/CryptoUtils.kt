package com.wemakeprice.review.config

import com.wemakeprice.green.util.WmpCryptoUtils
import com.wemakeprice.review.common.dto.WkmsCommonInfo
import org.apache.commons.codec.binary.Base64
import org.springframework.stereotype.Component
import javax.annotation.PostConstruct
import javax.crypto.spec.SecretKeySpec

@Component
class CryptoUtils(
        private val wkmsCommonInfo: WkmsCommonInfo
) {
    private var ETC_KEY: SecretKeySpec? = null
    private var ETC_KEY_IV: ByteArray? = null

    @PostConstruct
    fun init() {
        ETC_KEY = SecretKeySpec(wkmsCommonInfo.ETC_KEY!!.toByteArray(), "AES")
        ETC_KEY_IV = Base64.decodeBase64(wkmsCommonInfo.ETC_KEY_IV)
    }

    fun decryptEtc(encryptEtc: String): String {
        return WmpCryptoUtils.decrypt(encryptEtc, ETC_KEY, ETC_KEY_IV)
    }

    fun encryptEtc(encrypt: String): String {
        return WmpCryptoUtils.encrypt(encrypt, ETC_KEY, ETC_KEY_IV)
    }
}