package com.wemakeprice.review.lib

object RegexUtil {
    val newLine = Regex("\n")
    val emailPattern = Regex("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,6}$")

    fun newLineToTag(text: String) = newLine.replace(text, "<br/>")
    fun isEmail(text: String) = emailPattern.matches(text.toUpperCase())
}