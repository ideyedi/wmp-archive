package com.wemakeprice.review.api.user.v4.dto

import com.fasterxml.jackson.annotation.JsonProperty

data class StoreInfoList(
        @get:JsonProperty("stores")
        val stores: List<StoreInfo> = listOf()
)

data class StoreInfo(
        @get:JsonProperty("type")
        val type: String = "",

        @get:JsonProperty("key")
        val key: String = "",

        @get:JsonProperty("name")
        val name: String = "",

        @get:JsonProperty("introduction")
        val introduction: String = "",

        @get:JsonProperty("link")
        val link: LinkInfo = LinkInfo()
)

data class LinkInfo(
        @get:JsonProperty("type")
        val type: String = "",

        @get:JsonProperty("value")
        val value: String = "",

        @get:JsonProperty("label")
        val label: String = "",

        @get:JsonProperty("imgUrl")
        val imgUrl: String = "",

        @get:JsonProperty("imgWidth")
        val imgWidth: String = "",

        @get:JsonProperty("imgHeight")
        val imgHeight: String = "",

        @get:JsonProperty("imgAlt")
        val imgAlt: String = ""
)
