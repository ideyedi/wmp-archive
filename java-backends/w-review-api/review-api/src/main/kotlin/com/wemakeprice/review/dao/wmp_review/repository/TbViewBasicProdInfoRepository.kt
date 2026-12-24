package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.common.constants.RestrictionDivision
import com.wemakeprice.review.common.constants.RestrictionKind
import com.wemakeprice.review.common.db.SqlQueryWithEm
import com.wemakeprice.review.dao.wmp_review.entity.TbViewBasicProdInfo
import com.wemakeprice.review.dao.wmp_review.entity.custom.BasicProdInfo
import com.wemakeprice.review.lib.QueryUtil
import com.wemakeprice.review.lib.QueryUtil.Constants.hintPrefix
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.math.BigInteger
import javax.persistence.QueryHint

@Repository
interface TbViewBasicProdInfoRepository : JpaRepository<TbViewBasicProdInfo, BigInteger>,
                                          TbViewBasicProdInfoEmRepository {

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "${QueryUtil.Constants.hintPrefix} TbViewBasicProdInfoRepository.findByProdNo")])
    fun findByProdNo(prodNo: BigInteger): TbViewBasicProdInfo?
}

interface TbViewBasicProdInfoEmRepository {
    fun searchByProdNo(prodNo: BigInteger): BasicProdInfo?
    fun searchByProdNoSns(prodNo: BigInteger): BasicProdInfo?
    fun searchProdNoIn(prodNos: List<BigInteger>): List<BasicProdInfo>
    fun isExposeReview(prodNo: BigInteger): Boolean
    fun isExposeReviewWithParentProd(prodNo: BigInteger): Boolean
}

@Repository
class TbViewBasicProdInfoEmRepositoryImpl(
        private val sqlQueryWithEm: SqlQueryWithEm
) : TbViewBasicProdInfoEmRepository {
    private fun getSelectFrom(queryId: String) =
            """
                /* $hintPrefix $queryId */
                SELECT tvbpi.prod_no AS prodNo,
                       tvbpi.prod_nm AS prodNm,
                       tvbpi.dcate_cd AS dcateCd,
                       tvbpi.company_id AS companyId,
                       tvbpi.brand_no AS brandNo,
                       tvbpi.prod_status AS prodStatus,
                       tvbpi.sale_status AS saleStatus,
                       tvbpi.sale_price AS salePrice,
                       tvbpi.sale_start_dt AS saleStartDt,
                       tvbpi.sale_end_dt AS saleEndDt,
                       tvbpi.disp_yn AS dispYn,
                       tvbpi.adult_limit_yn AS adultLimitYn,
                       tvbpi.review_disp AS reviewDisp,
                       tvbpi.option_id AS optionId,
                       tvbpi.deal_id AS dealId,
                       tvbpi.special_price_type_seq AS specialPriceTypeSeq,
                       tvbpi.main_img_chg_dt AS mainImgChgDt,
                       tvbpi.reg_dt AS regDt,
                       tvbpi.chg_dt AS chgDt,
                       ${QueryUtil.Constants.isExposeReview} AS isExposeReview
                FROM tb_view_basic_prod_info tvbpi
                    LEFT JOIN tb_view_mng_restriction_info tvmri
                        ON tvmri.cate_cd = tvbpi.dcate_cd
                        AND tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                        AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}'
            """.trimIndent()

    private fun getSelectFromSns(queryId: String) =
            """
                /* $hintPrefix $queryId */
                SELECT tvbpi.prod_no AS prodNo,
                       tvbpi.prod_nm AS prodNm,
                       tvbpi.dcate_cd AS dcateCd,
                       tvbpi.company_id AS companyId,
                       tvbpi.brand_no AS brandNo,
                       tvbpi.prod_status AS prodStatus,
                       tvbpi.sale_status AS saleStatus,
                       tvbpi.sale_price AS salePrice,
                       tvbpi.sale_start_dt AS saleStartDt,
                       tvbpi.sale_end_dt AS saleEndDt,
                       tvbpi.disp_yn AS dispYn,
                       tvbpi.adult_limit_yn AS adultLimitYn,
                       tvbpi.review_disp AS reviewDisp,
                       tvbpi.option_id AS optionId,
                       tvbpi.deal_id AS dealId,
                       tvbpi.special_price_type_seq AS specialPriceTypeSeq,
                       tvbpi.main_img_chg_dt AS mainImgChgDt,
                       tvbpi.reg_dt AS regDt,
                       tvbpi.chg_dt AS chgDt,
                       ${QueryUtil.Constants.isExposeReviewSns} AS isExposeReview
                FROM tb_view_basic_prod_info tvbpi
                    LEFT JOIN tb_view_mng_restriction_info tvmri
                        ON tvmri.cate_cd = tvbpi.dcate_cd
                        AND tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                        AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}'
            """.trimIndent()

    override fun searchByProdNo(prodNo: BigInteger): BasicProdInfo? =
            """
                ${getSelectFrom("TbViewBasicProdInfoEmRepository.findByProdNoIncludeExpose")}
                WHERE tvbpi.prod_no = :prodNo
                """.trimIndent()
                    .let {
                        sqlQueryWithEm.selectOne(
                                it,
                                mapOf("prodNo" to prodNo),
                                BasicProdInfo::class.java
                        )
                    }

    override fun searchByProdNoSns(prodNo: BigInteger): BasicProdInfo? =
            """
                ${getSelectFromSns("TbViewBasicProdInfoEmRepository.findByProdNoIncludeExpose")}
                WHERE tvbpi.prod_no = :prodNo
                """.trimIndent()
                    .let {
                        sqlQueryWithEm.selectOne(
                                it,
                                mapOf("prodNo" to prodNo),
                                BasicProdInfo::class.java
                        )
                    }


    override fun searchProdNoIn(prodNos: List<BigInteger>): List<BasicProdInfo> =
            if (prodNos.isEmpty()) {
                listOf()
            } else {
                """
                    ${getSelectFrom("TbViewBasicProdInfoEmRepository.findByProdNoInIncludeExpose")}
                    WHERE tvbpi.prod_no IN :prodNos""".trimIndent()
                        .let {
                            sqlQueryWithEm.select(
                                    it,
                                    mapOf("prodNos" to prodNos),
                                    BasicProdInfo::class.java
                            )
                        }
            }

    override fun isExposeReview(prodNo: BigInteger): Boolean =
            """
                SELECT ${QueryUtil.Constants.isExposeReview} AS isExposeReview
                FROM tb_view_basic_prod_info tvbpi
                    LEFT JOIN tb_view_mng_restriction_info tvmri
                        ON tvmri.cate_cd = tvbpi.dcate_cd
                        AND tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                        AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}'
                WHERE tvbpi.prod_no = :prodNo
            """.trimIndent()
                    .let {
                        sqlQueryWithEm.selectOne(
                                it,
                                mapOf("prodNo" to prodNo)
                        )?.let { result ->
                            (result as BigInteger) > 0.toBigInteger()
                        }
                        ?: true
                    }

    override fun isExposeReviewWithParentProd(prodNo: BigInteger): Boolean =
            """
                SELECT IF(SUM(${QueryUtil.Constants.isExposeReviewSns}) = 0, 0, 1) AS isExposeReview
                FROM tb_view_basic_prod_info tvbpi
                INNER JOIN (${QueryUtil.Constants.selectProdWithParentProd}) prod_list on tvbpi.prod_no = prod_list.prod_no
                    LEFT JOIN tb_view_mng_restriction_info tvmri
                        ON tvmri.cate_cd = tvbpi.dcate_cd
                        AND tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                        AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}'
            """.trimIndent()
                    .let {
                        sqlQueryWithEm.selectOne(
                                it,
                                mapOf("prodNo" to prodNo)
                        )?.let { result ->
                            (result as BigInteger) > 0.toBigInteger()
                        }
                        ?: true
                    }
}