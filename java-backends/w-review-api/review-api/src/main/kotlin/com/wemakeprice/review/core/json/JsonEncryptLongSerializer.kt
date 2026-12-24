package com.wemakeprice.review.core.json

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.JsonSerializer
import com.fasterxml.jackson.databind.SerializerProvider
import com.wemakeprice.review.lib.ReviewCryptoUtil

class JsonEncryptLongSerializer : JsonSerializer<Long>() {
    override fun serialize(value: Long?, gen: JsonGenerator?, serializers: SerializerProvider?) =
            gen!!.writeString(ReviewCryptoUtil.encrypt(value!!))
}