package com.wemakeprice.review.lib

import com.wemakeprice.review.common.constants.BUCKET_NAME
import com.wemakeprice.review.common.constants.BUCKET_NAME_DEV
import com.wemakeprice.review.common.constants.Env
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.env.Environment
import org.springframework.stereotype.Component
import java.time.LocalDateTime

@Component
class AwsS3VodUtil {

    @Value("\${review.api.vodCdnDomain}")
    private lateinit var vodCdnDomain: String

    fun getBucketName(env: Environment): String {
        return when {
            env.activeProfiles.contains(Env.LOCAL) -> BUCKET_NAME_DEV
            env.activeProfiles.contains(Env.DEV)   -> BUCKET_NAME_DEV
            env.activeProfiles.contains(Env.QA)    -> BUCKET_NAME_DEV
            env.activeProfiles.contains(Env.STG)   -> BUCKET_NAME_DEV
            else                                   -> BUCKET_NAME
        }
    }

    fun getObjectKey(env: Environment, filename: String): String {
        val nowDT = LocalDateTime.now()
        return "${String.format("%04d%02d", nowDT.year, nowDT.monthValue)}/${String.format("%02d", nowDT.dayOfMonth)}" +
               "/${String.format("%02d", nowDT.hour)}/" + filename
    }

    fun getSrcUrl(objectKey: String): String {
        return "$vodCdnDomain/$objectKey"
    }
}