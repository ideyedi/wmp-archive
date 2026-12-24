package com.wemakeprice.review.lib

object OptionUtil {
    fun makeOptTitle(sopt1Val: String?, sopt2Val: String?,
                     topt1Title: String?, topt1Val: String?, topt2Title: String?, topt2Val: String?,
                     isIncludeTextOption: Boolean
    ): String {
        return mutableListOf<String>().let { result ->
            val joinString = ", "

            if (!sopt1Val.isNullOrEmpty()) result.add(sopt1Val)
            if (!sopt2Val.isNullOrEmpty()) result.add(sopt2Val.replace(" | ", joinString))

            // 텍스트 옵션을 포함하는 경우.
            if (isIncludeTextOption) {
                if (!topt1Title.isNullOrEmpty()) result.add("$topt1Title : $topt1Val")
                if (!topt2Title.isNullOrEmpty()) result.add("$topt2Title : $topt2Val")
            }

            result.joinToString(joinString).trim()
        }
    }

    fun makeOptTitleByOptVal(opt1Val: String?,
                       opt2Val: String?,
                       opt3Val: String?,
                       opt4Val: String?,
                       opt5Val: String?
    ): String {
        val pipeLine = " | "

        return listOf(opt1Val, opt2Val, opt3Val, opt4Val, opt5Val).filter {
            ! it.isNullOrEmpty()
        }.run {
            java.lang.String.join(pipeLine, this) ?: ""
        }
    }
}