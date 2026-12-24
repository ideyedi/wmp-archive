package com.wemakeprice.review.api.mypage

import com.wemakeprice.review.api.mypage.dto.ReviewStatusOrdersInfo
import com.wemakeprice.review.common.enums.ReviewStatusOrders
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.core.exception.ReviewHaveNotRequireParameterException
import com.wemakeprice.review.core.exception.ReviewTooMuchParameterException
import com.wemakeprice.review.dao.wmp_review.repository.TbViewOrderShippingInfoRepository
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.ValidatorUtil
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.math.BigInteger

@Transactional(transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
               propagation = Propagation.REQUIRES_NEW,
               readOnly = true)
@Service
class MypageService(
        private val tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository,
        private val validatorUtil: ValidatorUtil
) {
    private val maxOrderOptNoSearchCount = 100L

    fun getReviewStatusMypage(mId: Long, orderOptNos: List<BigInteger>): List<ReviewStatusOrdersInfo> {
        validatorUtil.validateMIdOrThrowException(mId)

        if (orderOptNos.isEmpty()) {
            throw ReviewHaveNotRequireParameterException()
        }
        if (orderOptNos.size > maxOrderOptNoSearchCount) {
            throw ReviewTooMuchParameterException()
        }

        return getReviewStatus(mId, orderOptNos)
    }

    fun getReviewStatus(mId: Long, orderOptNos: List<BigInteger>): List<ReviewStatusOrdersInfo> {
        val orderOptNosDistinct = orderOptNos.distinct()
        val orderOptNosWithReviews = tbViewOrderShippingInfoRepository.searchUserWritableReviewByOrderOptNos(mId,
                                                                                                             orderOptNosDistinct)

        return mutableListOf<ReviewStatusOrdersInfo>().apply {
            orderOptNos.forEach upperLoop@{ orderOptNo ->
                var status = ReviewStatusOrders.UNABLE_TO_WRITE

                orderOptNosWithReviews.forEach {
                    if (it.orderOptNo == orderOptNo) {
                        status = if (null != it.reviewSeq) {
                            if (it.delYn == YnFlag.Const.Y || it.exposureYn == YnFlag.Const.N) {
                                ReviewStatusOrders.DELETED_REVIEW
                            } else {
                                ReviewStatusOrders.WRITTEN
                            }
                        } else {
                            ReviewStatusOrders.WRITABLE
                        }
                        add(ReviewStatusOrdersInfo(orderOptNo, status, it.reviewSeq))
                        return@upperLoop
                    }
                }
                add(ReviewStatusOrdersInfo(orderOptNo, status))
            }
        }
    }
}
