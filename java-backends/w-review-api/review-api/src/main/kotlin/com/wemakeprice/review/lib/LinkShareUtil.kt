package com.wemakeprice.review.lib

import com.wemakeprice.review.common.constants.Env
import com.wemakeprice.review.common.dto.linkSpec.LinkTypeUrl
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.math.BigInteger

@Component
class LinkShareUtil(
        @Value("\${spring.profiles.active}") private val activeProfile: String
) {
    fun getLinkShareProfile(mIdEncoded: String): LinkTypeUrl {
        getEnvUrl(activeProfile).let {
            return LinkTypeUrl(value = "https://mw${it}.internal.example.com/share/review/home/${mIdEncoded}")
        }
    }

    fun getLinkShareReview(mIdEncoded: String, reviewSeq: BigInteger): LinkTypeUrl {
        getEnvUrl(activeProfile).let {
            return LinkTypeUrl(value = "https://mw${it}.internal.example.com/share/review/feed/${mIdEncoded}/${reviewSeq}"
            )
        }
    }

    fun getEnvUrl(profile: String): String {
        when {
            profile.contains(Env.LOCAL)   -> Env.LOCAL
            profile.contains(Env.DEV)     -> Env.DEV
            profile.contains(Env.QA)      -> Env.QA
            profile.contains(Env.STG)
            || profile.contains(Env.PERF) -> Env.STG
            else                          -> Env.PROD
        }.let {
            var envUrl = ""

            if (Env.PROD != it) {
                envUrl = "-$it"
            }
            return envUrl
        }
    }
}