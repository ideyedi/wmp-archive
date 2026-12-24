package com.wemakeprice.review.common.dto

import com.fasterxml.jackson.annotation.JsonProperty

data class WkmsInfo(
        @get:JsonProperty("wmp_review")
        val wmpReview: Accounts = Accounts(),
        @get:JsonProperty("wmp_public")
        val wmpPublic: Accounts = Accounts(),
        @get:JsonProperty("wsin")
        val wsin: Accounts = Accounts(),
        @get:JsonProperty("aws")
        val aws: AwsCredentials = AwsCredentials(),
        @get:JsonProperty("review_ep")
        val reviewEp: MongoAccount = MongoAccount(),
        @get:JsonProperty("es")
        val elasticSearch: Account = Account()
)

data class Accounts(
        val master: Account = Account(),
        val slave: Account = Account()
)

data class Account(
        val username: String = "",
        val password: String = ""
)

data class AwsCredentials(
        @get:JsonProperty("access-key")
        val accessKey: String = "",
        @get:JsonProperty("secret-key")
        val secretKey: String = "",
        @get:JsonProperty("region")
        val region: String = ""
)

data class MongoAccount(
        val username: String = "",
        val password: String = "",
        @get:JsonProperty("admin-db")
        val adminDb: String = ""
)