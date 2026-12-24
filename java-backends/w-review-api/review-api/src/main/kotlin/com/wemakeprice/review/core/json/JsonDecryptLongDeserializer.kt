package com.wemakeprice.review.core.json

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonDeserializer
import com.wemakeprice.review.lib.ReviewCryptoUtil

class JsonDecryptLongDeserializer : JsonDeserializer<Long>() {
    override fun deserialize(p: JsonParser?, ctxt: DeserializationContext?) =
            ReviewCryptoUtil.decrypt(p!!.text).toLong()
}