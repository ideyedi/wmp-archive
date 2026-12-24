package com.wemakeprice.review.lib

object StringUtil {
    private const val ASTERISK = '*'
    private const val NICKNAME_MAX_LENGTH = 6

    fun replaceOptTitle(optTitle: String) = optTitle.replace("|", ",")

    fun checkOverNickName(nickName: String? = null): String =
            if (nickName.isNullOrBlank()) ""
            else if (nickName.last() != ASTERISK) {
                var lengthContainKorean = 0
                for (c in nickName.toCharArray()) {
                    if (lengthContainKorean > NICKNAME_MAX_LENGTH * 2) continue

                    if (c in 'ㄱ'..'ㅣ' || c in '가'..'힣') lengthContainKorean += 2
                    else lengthContainKorean++

                }
                if (lengthContainKorean > (NICKNAME_MAX_LENGTH * 2)) {
                    nickName.substring(0, NICKNAME_MAX_LENGTH - 1) + "..."
                } else {
                    nickName
                }
            } else {
                nickName
            }
}

fun String.mustTrim(): String = if (this.isBlank()) "" else this.trim()