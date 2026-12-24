package com.wemakeprice.review.common

import com.wemakeprice.green.util.WmpImagePathUtils
import com.wemakeprice.green.util.config.ImageType
import com.wemakeprice.review.api.user.dto.UserWritableProduct
import com.wemakeprice.review.dao.wmp_review.entity.TbViewOrderShippingInfo
import com.wemakeprice.review.dao.wmp_review.entity.custom.PreViewOrderShippingInfo
import com.wemakeprice.review.dao.wmp_review.repository.TbViewBasicProdInfoRepository
import com.wemakeprice.review.lib.OptionUtil
import org.springframework.core.env.Environment
import org.springframework.stereotype.Component
import java.math.BigInteger

@Component
class UserDtoConverter(
        private val env: Environment,
        private val tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository
) {
    fun convertProductEntityToDto(tbViewOrderShippingInfos: List<TbViewOrderShippingInfo>): List<UserWritableProduct> {
        val tbViewBasicProdInfoMap = tbViewOrderShippingInfos.map { userWritableProduct ->
            userWritableProduct.prodNo
        }.let { productNos ->
            getTbViewBasicProdInfoMap(productNos)
        }

        return tbViewOrderShippingInfos.map { tbViewOrderShippingInfo ->
            UserWritableProduct.makeFromTbViewOrderShippingInfo(
                    tbViewOrderShippingInfo,
                    tbViewBasicProdInfoMap[tbViewOrderShippingInfo.prodNo]?.let { tbViewBasicProdInfo ->
                        WmpImagePathUtils.getImagePath(tbViewBasicProdInfo.prodNo.toLong(),
                                                       env.activeProfiles[0],
                                                       ImageType.PRODUCT_MAIN_SMALL)
                    } ?: "",
                    OptionUtil.makeOptTitle(
                            tbViewOrderShippingInfo.sopt1Val,
                            tbViewOrderShippingInfo.sopt2Val,
                            tbViewOrderShippingInfo.topt1Title,
                            tbViewOrderShippingInfo.topt1Val,
                            tbViewOrderShippingInfo.topt1Title,
                            tbViewOrderShippingInfo.topt2Val,
                            isIncludeTextOption = false
                    )
            )
        }
    }

    fun convertProductEntityToDtoWithExposeReview(tbViewOrderShippingInfos: List<PreViewOrderShippingInfo>): List<UserWritableProduct> {
        val tbViewBasicProdInfoMap = tbViewOrderShippingInfos.map { userWritableProduct ->
            userWritableProduct.prodNo
        }.let { productNos ->
            getTbViewBasicProdInfoMap(productNos)
        }

        return tbViewOrderShippingInfos.map { tbViewOrderShippingInfo ->
            UserWritableProduct.makeFromTbViewOrderShippingInfo(
                    PreViewOrderShippingInfo.toEntity(tbViewOrderShippingInfo),
                    tbViewBasicProdInfoMap[tbViewOrderShippingInfo.prodNo]?.let { tbViewBasicProdInfo ->
                        WmpImagePathUtils.getImagePath(tbViewBasicProdInfo.prodNo.toLong(),
                                                       env.activeProfiles[0],
                                                       ImageType.PRODUCT_MAIN_SMALL)
                    } ?: "",
                    OptionUtil.makeOptTitle(
                            tbViewOrderShippingInfo.sopt1Val,
                            tbViewOrderShippingInfo.sopt2Val,
                            tbViewOrderShippingInfo.topt1Title,
                            tbViewOrderShippingInfo.topt1Val,
                            tbViewOrderShippingInfo.topt1Title,
                            tbViewOrderShippingInfo.topt2Val,
                            isIncludeTextOption = false
                    ),
                    isExposeReview = tbViewOrderShippingInfo.isExposeReview
            )
        }
    }

    fun convertProductEntityToThumbnail(tbViewOrderShippingInfos: List<TbViewOrderShippingInfo>): List<String> {
        return tbViewOrderShippingInfos.map { userWritableProduct ->
            WmpImagePathUtils.getImagePath(userWritableProduct.prodNo.toLong(),
                                           env.activeProfiles[0],
                                           ImageType.PRODUCT_MAIN_SMALL)
        }
    }

    private fun getTbViewBasicProdInfoMap(productNos: List<BigInteger>) =
            tbViewBasicProdInfoRepository.searchProdNoIn(productNos)
                    .associateBy { tbViewBasicProdInfo ->
                        tbViewBasicProdInfo.prodNo
                    }
}