package com.wemakeprice.review.lib

import com.wemakeprice.review.common.dto.RateItem
import com.wemakeprice.review.common.enums.Review20ViewScoreType
import com.wemakeprice.review.dao.wmp_review.entity.custom.PreSatisfactionRate

object ProductUtil {
    private fun getSatisfactionText(score: Int) = "${score}점"

    fun convertSatisfactionRate(preSatisfactionRate: PreSatisfactionRate) =
            preSatisfactionRate.let {
                var remainder = 100 - (it.score1 + it.score2 + it.score3 + it.score4 + it.score5)

                val getSumRemainderScore = fun(score: Int) = if (score == 0) {
                    score
                } else {
                    (score + remainder).also {
                        remainder = 0
                    }
                }

                listOf(RateItem(itemName = getSatisfactionText(5), percentage = getSumRemainderScore(it.score5)),
                       RateItem(itemName = getSatisfactionText(4), percentage = getSumRemainderScore(it.score4)),
                       RateItem(itemName = getSatisfactionText(3), percentage = getSumRemainderScore(it.score3)),
                       RateItem(itemName = getSatisfactionText(2), percentage = getSumRemainderScore(it.score2)),
                       RateItem(itemName = getSatisfactionText(1), percentage = getSumRemainderScore(it.score1))
                )
            }

    fun getSatisfactionInCondition(viewScoreType: Review20ViewScoreType) =
            mutableListOf<Int>().apply {
                if (viewScoreType == Review20ViewScoreType.TOTAL) {
                    Review20ViewScoreType.values().forEach { scoreType ->
                        if (scoreType == Review20ViewScoreType.TOTAL) {
                            return@forEach
                        }
                        add(scoreType.satisfaction)
                    }
                } else {
                    add(viewScoreType.satisfaction)
                }
            }
}