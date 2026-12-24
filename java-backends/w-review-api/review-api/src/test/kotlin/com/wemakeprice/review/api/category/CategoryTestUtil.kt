package com.wemakeprice.review.api.category

import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.common.constants.RestrictionDivision
import com.wemakeprice.review.common.constants.ReviewExposeFlag
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.lib.toDate
import java.math.BigInteger
import java.time.LocalDateTime

class CategoryTestUtil(
        private val tbReviewRepository: TbReviewRepository,
        private val tbUserRepository: TbUserRepository,
        private val tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository,
        private val tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository,
        private val tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository,
        private val tbViewCategoryGroupLargeRepository: TbViewCategoryGroupLargeRepository,
        private val tbViewCategoryDivideRepository: TbViewCategoryDivideRepository,
        private val tbCategoryRepository: TbCategoryRepository,
        private val tbViewMngRestrictionInfoRepository: TbViewMngRestrictionInfoRepository
) {
    fun deleteAllData() {
        tbReviewRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbViewOrderShippingInfoRepository.deleteAllInBatch()
        tbViewCategoryGroupLargeRepository.deleteAllInBatch()
        tbViewCategoryDivideRepository.deleteAllInBatch()
        tbCategoryRepository.deleteAllInBatch()
        tbViewMngRestrictionInfoRepository.deleteAll()
    }

    fun saveCategoryReview(reviewerMId: Long, contents: String, reviewProdNo: BigInteger,
                           reviewOrderOptNo: BigInteger
    ): TbReview {
        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            mId = reviewerMId
        })
        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = reviewerMId
        })
        tbViewOrderShippingInfoRepository.save(DefaultObjectCreator.getTbViewOrderShippingInfo.apply {
            prodNo = reviewProdNo
            orderOptNo = reviewOrderOptNo
        })
        return tbReviewRepository.save(DefaultObjectCreator.getTbReview.apply {
            orderOptNo = reviewOrderOptNo
            reviewMId = reviewerMId
            reviewContent = contents
            prodNo = reviewProdNo
            regDate = LocalDateTime.now().toDate()
        })
    }

    fun saveProductCategory(reviewProdNo: BigInteger,
                            gCateCd: Long,
                            exposeReviewProd: String? = ReviewExposeFlag.Expose,
                            exposeReviewMngRestriction: String? = ReviewExposeFlag.ExposeLowerCase
    ) {
        val tbViewCategoryGroupLarge = DefaultObjectCreator.getTbViewCategoryGroupLarge.apply {
            gcateCd = gCateCd
        }

        tbCategoryRepository.save(DefaultObjectCreator.getTbCategory.apply {
            gcateCd = gCateCd
        })

        tbViewCategoryGroupLargeRepository.save(tbViewCategoryGroupLarge)

        val tbViewCategoryDivide = DefaultObjectCreator.getTbViewCategoryDivide.apply {
            lcateCd = tbViewCategoryGroupLarge.lcateCd
        }

        tbViewCategoryDivideRepository.save(tbViewCategoryDivide)
        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            prodNo = reviewProdNo
            dcateCd = tbViewCategoryDivide.dcateCd
            reviewDisp = exposeReviewProd
        })

        if (null != exposeReviewMngRestriction) {
            tbViewMngRestrictionInfoRepository.save(DefaultObjectCreator.getTbViewMngRestrictionInfo.apply {
                restrictionDivision = RestrictionDivision.REVIEW
                cateCd = tbViewCategoryDivide.dcateCd
                useYn = exposeReviewMngRestriction
            })
        }
    }

    fun saveMultiCategoryReview(count: Long, reviewerMId: Long, contents: String, reviewProdNo: BigInteger,
                                reviewOrderOptNo: BigInteger, gCateCd: Long
    ): List<TbReview> {
        saveProductCategory(reviewProdNo, gCateCd)
        return mutableListOf<TbReview>().apply {
            for (sortNo in 1..count) {
                add(saveCategoryReview(reviewerMId,
                                       contents,
                                       reviewProdNo,
                                       reviewOrderOptNo + sortNo.toBigInteger()))
            }
        }
    }

}