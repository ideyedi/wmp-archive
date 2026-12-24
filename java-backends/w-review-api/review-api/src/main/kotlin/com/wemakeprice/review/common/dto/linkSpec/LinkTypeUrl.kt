package com.wemakeprice.review.common.dto.linkSpec

import com.fasterxml.jackson.annotation.JsonInclude
import com.wemakeprice.review.common.enums.ApiLinkType
import io.swagger.annotations.ApiModelProperty

/**
 * @see http://internal.example.com/pages/viewpage.action?pageId=68485950#id-%EB%B0%B0%EC%86%A12.0%EB%A7%81%ED%81%AC%EC%8A%A4%ED%8C%A9-LinkType:URL
 * type : URL
 * link : url
 * explain : 외부 브라우저를 통한 URL 로 링크
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
data class LinkTypeUrl(
        @ApiModelProperty(notes = "'URL' 로 고정됨", required = true)
        override val type: ApiLinkType = ApiLinkType.URL,

        @ApiModelProperty(notes = "외부 브라우저로 호출될 URL (full url)", required = true)
        override var value: String,

        @ApiModelProperty(notes = "텍스트에 링크를 걸 경우 텍스트 문자열", required = false)
        var label: String? = null,

        @ApiModelProperty(notes = "링크이미지 full url", required = false)
        override var imgUrl: String? = null,

        @ApiModelProperty(notes = "링크이미지 width", required = false)
        var imgWidth: Int? = null,

        @ApiModelProperty(notes = "링크이미지 height", required = false)
        var imgHeight: Int? = null,

        @ApiModelProperty(notes = "링크이미지 alt", required = false)
        var imgAlt: String? = null,

        @ApiModelProperty(notes = "부가정보", required = false)
        var option: Any? = null
) : LinkType