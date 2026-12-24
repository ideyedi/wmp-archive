package com.wemakeprice.review.common.enums

/**
 * @see http://internal.example.com/pages/viewpage.action?pageId=68485950#id-%EB%B0%B0%EC%86%A12.0%EB%A7%81%ED%81%AC%EC%8A%A4%ED%8C%A9-%EB%A7%81%ED%81%AC%ED%83%80%EC%9E%85%EB%AA%A9%EB%A1%9D
 * 구현된 link type 만 명시한다.
 */
enum class ApiLinkType(val type: String) {
    URL(Const.URL),
    HIST_WEBVIEW(Const.HIST_WEBVIEW),
    FULL_WEBVIEW(Const.FULL_WEBVIEW),
    PROD(Const.PROD);

    object Const {
        const val URL = "URL"
        const val HIST_WEBVIEW = "HIST_WEBVIEW"
        const val FULL_WEBVIEW = "FULL_WEBVIEW"
        const val PROD = "PROD"
    }
}