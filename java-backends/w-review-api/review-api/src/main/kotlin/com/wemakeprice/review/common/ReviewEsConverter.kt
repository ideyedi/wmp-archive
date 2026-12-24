package com.wemakeprice.review.common

import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.lib.toLocalDateTime
import org.springframework.stereotype.Component
import java.time.format.DateTimeFormatter

@Component
class ReviewEsConverter {

    fun convertReviewEsMap(tbReview: TbReview): Map<String, Any> {
        var returnMap = mutableMapOf<String, Any>(
                "prod_no" to tbReview.prodNo,
                "prod_nm" to tbReview.prodNm,
                "opt_title" to tbReview.optTitle,
                "review_content" to tbReview.reviewContent,
                "review_m_id" to tbReview.reviewMId,
                "blind_yn" to tbReview.blindYn,
                "exposure_yn" to tbReview.exposureYn,
                "attach_count" to tbReview.attachCount,
                "del_yn" to tbReview.delYn,
                "attach_vod_count" to tbReview.attachVodCount,
                "reg_date" to tbReview.regDate.toLocalDateTime()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                        .toString(),
                "modify_date" to tbReview.modifyDate.toLocalDateTime()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                        .toString()
        )
        if (null != tbReview.content) {
            returnMap.put("content", tbReview.content!!)
        }

        return returnMap.toMap()
    }
}