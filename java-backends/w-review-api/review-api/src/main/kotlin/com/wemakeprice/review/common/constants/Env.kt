package com.wemakeprice.review.common.constants

import org.springframework.core.env.Environment

object Env {
    const val LOCAL: String = "local"
    const val DEV: String = "dev"
    const val QA: String = "qa"
    const val STG: String = "stg"
    const val PERF: String = "perf"
    const val PROD: String = "prod"

    fun getEnv(env: Environment): String =
            when {
                env.activeProfiles.contains(LOCAL)   -> LOCAL
                env.activeProfiles.contains(DEV)     -> DEV
                env.activeProfiles.contains(QA)      -> QA
                env.activeProfiles.contains(STG)
                || env.activeProfiles.contains(PERF) -> STG
                else                                 -> PROD
            }
}