package com.wemakeprice.review.lib

import java.math.BigInteger

object ListUtil {
    fun toListString(list: List<BigInteger>): List<String> {
        return mutableListOf<String>().apply {
            list.forEach {
                add(it.toString())
            }
        }
    }

    fun toListBigInteger(list: List<String>): List<BigInteger> {
        return mutableListOf<BigInteger>().apply {
            list.forEach {
                add(it.toBigInteger())
            }
        }
    }
}