package com.wemakeprice.review.common.dto

import com.fasterxml.jackson.annotation.JsonProperty

class WkmsCommonInfo {
    @JsonProperty("USER_INFO_SECRET_KEY")
    var USER_INFO_SECRET_KEY: String? = null

    @JsonProperty("UNITED_LOGIN_COOKIE_KEY")
    var UNITED_LOGIN_COOKIE_KEY: String? = null

    @JsonProperty("UNITED_LOGIN_COOKIE_IV")
    var UNITED_LOGIN_COOKIE_IV: String? = null

    @JsonProperty("BANK_ACCOUNT_KEY")
    var BANK_ACCOUNT_KEY: String? = null

    @JsonProperty("SSN_KEY")
    var SSN_KEY: String? = null

    @JsonProperty("DRIVER_LICENSE_KEY")
    var DRIVER_LICENSE_KEY: String? = null

    @JsonProperty("PASSPORT_NO_KEY")
    var PASSPORT_NO_KEY: String? = null

    @JsonProperty("CREDIT_NO_KEY")
    var CREDIT_NO_KEY: String? = null

    @JsonProperty("PHONE_KEY")
    var PHONE_KEY: String? = null

    @JsonProperty("PHONE_KEY_IV")
    var PHONE_KEY_IV: String? = null

    @JsonProperty("EMAIL_KEY")
    var EMAIL_KEY: String? = null

    @JsonProperty("EMAIL_KEY_IV")
    var EMAIL_KEY_IV: String? = null

    @JsonProperty("TOKEN_KEY")
    var TOKEN_KEY: String? = null

    @JsonProperty("TOKEN_KEY_IV")
    var TOKEN_KEY_IV: String? = null

    @JsonProperty("THIRD_GRADE_KEY")
    var THIRD_GRADE_KEY: String? = null

    @JsonProperty("THIRD_GRADE_KEY_IV")
    var THIRD_GRADE_KEY_IV: String? = null

    @JsonProperty("ETC_KEY")
    var ETC_KEY: String? = null

    @JsonProperty("ETC_KEY_IV")
    var ETC_KEY_IV: String? = null
}