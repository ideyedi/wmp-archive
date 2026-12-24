package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.common.constants.RestrictionDivision
import com.wemakeprice.review.common.constants.RestrictionKind
import com.wemakeprice.review.common.constants.ShippingCode
import com.wemakeprice.review.common.db.SqlQueryWithEm
import com.wemakeprice.review.dao.wmp_review.entity.TbViewOrderShippingInfo
import com.wemakeprice.review.dao.wmp_review.entity.custom.OrderOptNoWithReview
import com.wemakeprice.review.dao.wmp_review.entity.custom.PreViewOrderShippingInfo
import com.wemakeprice.review.enums.OrderType
import com.wemakeprice.review.enums.ReviewChannel
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.QueryUtil
import com.wemakeprice.review.lib.QueryUtil.Constants.hintPrefix
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.math.BigInteger
import java.util.*
import javax.persistence.QueryHint

@Repository
interface TbViewOrderShippingInfoRepository : JpaRepository<TbViewOrderShippingInfo, BigInteger>,
                                              TbViewOrderShippingInfoEmRepository {
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbViewOrderShippingInfoRepository.findByOrderOptNo")])
    fun findByOrderOptNo(orderOptNo: BigInteger?): TbViewOrderShippingInfo?

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbViewOrderShippingInfoRepository.findByOrderOptNoAndOrderMId")])
    fun findByOrderOptNoAndOrderMId(orderOptNo: BigInteger?, mId: Long): TbViewOrderShippingInfo?
}

interface TbViewOrderShippingInfoEmRepository {
    fun searchUserWritableProductByLastOrderOptNo(mId: Long, lastOrderOptNo: Long, limit: Long
    ): List<TbViewOrderShippingInfo>

    fun searchUserWritableProductByLastOrderOptNoAndOrderDt(mId: Long,
                                                            lastOrderOptNo: Long,
                                                            startDate: Date,
                                                            endDate: Date,
                                                            limit: Long
    ): List<PreViewOrderShippingInfo>

    fun searchUserWritableProductByOffset(mId: Long, offset: Long, limit: Long): List<TbViewOrderShippingInfo>

    fun searchUserWritableReviewByOrderOptNos(mId: Long, orderOptNos: List<BigInteger>): List<OrderOptNoWithReview>

    fun searchUserWritableProductByOrderDtAndOffset(mId: Long,
                                                    startDate: Date,
                                                    endDate: Date,
                                                    offset: Long,
                                                    limit: Long
    ): List<TbViewOrderShippingInfo>

    /**
     * Vertical
     */
    fun searchUserWritableProductByLastOrderOptNoAndReviewChannel(
            mId: Long, lastOrderOptNo: Long, limit: Long, reviewChannel: ReviewChannel
    ): List<TbViewOrderShippingInfo>

    fun searchUserWritableProductByOffsetAndReviewChannel(mId: Long,
                                                          offset: Long,
                                                          limit: Long,
                                                          reviewChannel: ReviewChannel
    ): List<TbViewOrderShippingInfo>

    fun countWritableReviewByMIdAndReviewChannel(mId: Long, reviewChannel: ReviewChannel): Long
}

@Repository
class TbViewOrderShippingInfoEmRepositoryImpl(
        private val sqlQueryWithEm: SqlQueryWithEm
) : TbViewOrderShippingInfoEmRepository {
    private fun getSelectFrom(queryId: String) =
            """
                /* $hintPrefix $queryId */
                SELECT tvosi.*
                FROM tb_view_order_shipping_info tvosi
                    LEFT JOIN tb_review tr ON tvosi.order_opt_no = tr.order_opt_no
                   """.trimIndent()

    private fun getSelectFromWithExposeReview(queryId: String) =
            """
                /* $hintPrefix $queryId */
                SELECT 
                    tvosi.*,
                    ${QueryUtil.Constants.isExposeReviewSns} AS isExposeReview
                FROM tb_view_order_shipping_info tvosi
                    INNER JOIN tb_view_basic_prod_info tvbpi ON tvbpi.prod_no = tvosi.prod_no
                    LEFT JOIN tb_review tr ON tvosi.order_opt_no = tr.order_opt_no
                    LEFT JOIN tb_view_mng_restriction_info tvmri
                        ON tvmri.cate_cd = tvbpi.dcate_cd
                        AND tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                        AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}'
                   """.trimIndent()

    override fun searchUserWritableProductByLastOrderOptNo(mId: Long,
                                                           lastOrderOptNo: Long,
                                                           limit: Long
    ): List<TbViewOrderShippingInfo> {
        val params = mutableMapOf(
                "mId" to mId,
                "limit" to limit
        )

        val lastNoClause = if (lastOrderOptNo >= 0) {
            params["lastOrderOptNo"] = lastOrderOptNo

            """AND (tvosi.order_dt < (SELECT order_dt FROM tb_view_order_shipping_info WHERE order_opt_no = :lastOrderOptNo)
                    OR (tvosi.order_dt = (SELECT order_dt FROM tb_view_order_shipping_info WHERE order_opt_no = :lastOrderOptNo)
                        AND tvosi.order_opt_no < :lastOrderOptNo
                    )
                )
            """.trimIndent()
        } else {
            ""
        }

        val query = """
            ${getSelectFrom("TbViewOrderShippingInfoEmRepository.searchUserWritableProductByLastSeq")}
            WHERE tr.order_opt_no IS NULL
                AND tvosi.order_m_id = :mId
                AND (tvosi.unreceived_reply_yn IS NULL OR tvosi.unreceived_reply_yn = '${YnFlag.Const.Y}')
                AND tvosi.claim_in_progress_yn = '${YnFlag.Const.N}'
                AND tvosi.shipping_code = '${ShippingCode.COMPLETE}'
                AND tvosi.order_opt_qty > tvosi.claim_opt_qty
                $lastNoClause
            ORDER BY tvosi.order_dt DESC, tvosi.order_opt_no DESC
            LIMIT :limit
                """.trimIndent()

        return sqlQueryWithEm.select(query, params, TbViewOrderShippingInfo::class.java)
    }

    override fun searchUserWritableProductByLastOrderOptNoAndOrderDt(mId: Long,
                                                                     lastOrderOptNo: Long,
                                                                     startDate: Date,
                                                                     endDate: Date,
                                                                     limit: Long
    ): List<PreViewOrderShippingInfo> {
        val params = mutableMapOf(
                "mId" to mId,
                "startDate" to startDate,
                "endDate" to endDate,
                "limit" to limit
        )

        val lastNoClause = if (lastOrderOptNo >= 0) {
            params["lastOrderOptNo"] = lastOrderOptNo

            """AND (tvosi.order_dt < (SELECT order_dt FROM tb_view_order_shipping_info WHERE order_opt_no = :lastOrderOptNo)
                    OR (tvosi.order_dt = (SELECT order_dt FROM tb_view_order_shipping_info WHERE order_opt_no = :lastOrderOptNo)
                        AND tvosi.order_opt_no < :lastOrderOptNo
                    )
                )
            """.trimIndent()
        } else {
            ""
        }

        val query = """
            ${getSelectFromWithExposeReview("TbViewOrderShippingInfoEmRepository.searchUserWritableProductByLastSeq")}
            WHERE tr.order_opt_no IS NULL
                AND tvosi.order_m_id = :mId
                AND (tvosi.unreceived_reply_yn IS NULL OR tvosi.unreceived_reply_yn = '${YnFlag.Const.Y}')
                AND tvosi.claim_in_progress_yn = '${YnFlag.Const.N}'
                AND tvosi.shipping_code = '${ShippingCode.COMPLETE}'
                AND tvosi.order_opt_qty > tvosi.claim_opt_qty
                AND tvosi.order_dt >= :startDate
                AND tvosi.order_dt <= :endDate
                $lastNoClause
            ORDER BY tvosi.order_opt_no DESC
            LIMIT :limit
                """.trimIndent()

        return sqlQueryWithEm.select(query, params, PreViewOrderShippingInfo::class.java)
    }

    override fun searchUserWritableProductByOffset(mId: Long,
                                                   offset: Long,
                                                   limit: Long
    ): List<TbViewOrderShippingInfo> =
            """
            ${getSelectFrom("TbViewOrderShippingInfoEmRepository.searchUserWritableProductByOffset")}
            WHERE tr.order_opt_no IS NULL
                AND tvosi.order_m_id = :mId
                AND (tvosi.unreceived_reply_yn IS NULL OR tvosi.unreceived_reply_yn = '${YnFlag.Const.Y}')
                AND tvosi.claim_in_progress_yn = '${YnFlag.Const.N}'
                AND tvosi.shipping_code = '${ShippingCode.COMPLETE}'
                AND tvosi.order_opt_qty > tvosi.claim_opt_qty
            ORDER BY tvosi.order_dt DESC, tvosi.order_opt_no DESC
            LIMIT :offset, :limit
                """.trimIndent().let {
                sqlQueryWithEm.select(
                        it,
                        mapOf(
                                "mId" to mId,
                                "offset" to offset,
                                "limit" to limit
                        ),
                        TbViewOrderShippingInfo::class.java
                )
            }

    override fun searchUserWritableReviewByOrderOptNos(mId: Long,
                                                       orderOptNos: List<BigInteger>
    ): List<OrderOptNoWithReview> {
        val params = mutableMapOf(
                "mId" to mId,
                "orderOptNos" to orderOptNos
        )

        val query = """
                /* $hintPrefix TbViewOrderShippingInfoEmRepository.searchUserWritableReviewByOrderOptNos */
            SELECT 
                tvosi.order_opt_no AS orderOptNo, 
                tr.review_seq AS reviewSeq,
                tr.del_yn AS delYn,
                tr.exposure_yn AS exposureYn
            FROM tb_view_order_shipping_info tvosi
                LEFT JOIN tb_review tr ON tvosi.order_opt_no = tr.order_opt_no
            WHERE tvosi.order_m_id = :mId
                AND (tvosi.unreceived_reply_yn IS NULL OR tvosi.unreceived_reply_yn = '${YnFlag.Const.Y}')
                AND tvosi.claim_in_progress_yn = '${YnFlag.Const.N}'
                AND tvosi.shipping_code = '${ShippingCode.COMPLETE}'
                AND tvosi.order_opt_qty > tvosi.claim_opt_qty
                AND tvosi.order_opt_no IN (:orderOptNos)
                """.trimIndent()

        return sqlQueryWithEm.select(query, params, OrderOptNoWithReview::class.java)
    }

    override fun searchUserWritableProductByOrderDtAndOffset(mId: Long,
                                                             startDate: Date,
                                                             endDate: Date,
                                                             offset: Long,
                                                             limit: Long
    ): List<TbViewOrderShippingInfo> =
            """
            ${getSelectFrom("TbViewOrderShippingInfoEmRepository.searchUserWritableProductByOffset")}
            WHERE tr.order_opt_no IS NULL
                AND tvosi.order_m_id = :mId
                AND (tvosi.unreceived_reply_yn IS NULL OR tvosi.unreceived_reply_yn = '${YnFlag.Const.Y}')
                AND tvosi.claim_in_progress_yn = '${YnFlag.Const.N}'
                AND tvosi.shipping_code = '${ShippingCode.COMPLETE}'
                AND tvosi.order_opt_qty > tvosi.claim_opt_qty
                AND tvosi.order_dt >= :startDate
                AND tvosi.order_dt <= :endDate
            ORDER BY tvosi.order_dt DESC, tvosi.order_opt_no DESC
            LIMIT :offset, :limit
                """.trimIndent().let {
                sqlQueryWithEm.select(
                        it,
                        mapOf(
                                "mId" to mId,
                                "startDate" to startDate,
                                "endDate" to endDate,
                                "offset" to offset,
                                "limit" to limit
                        ),
                        TbViewOrderShippingInfo::class.java
                )
            }

    /**
     * Vertical
     */
    override fun searchUserWritableProductByLastOrderOptNoAndReviewChannel(mId: Long,
                                                                           lastOrderOptNo: Long,
                                                                           limit: Long,
                                                                           reviewChannel: ReviewChannel
    ): List<TbViewOrderShippingInfo> {
        val params = mutableMapOf(
                "mId" to mId,
                "limit" to limit,
                "orderType" to OrderType.from(reviewChannel).map { orderType -> orderType.constant }
        )

        val lastNoClause = if (lastOrderOptNo >= 0) {
            params["lastOrderOptNo"] = lastOrderOptNo

            """AND (tvosi.order_dt < (SELECT order_dt FROM tb_view_order_shipping_info WHERE order_opt_no = :lastOrderOptNo)
                    OR (tvosi.order_dt = (SELECT order_dt FROM tb_view_order_shipping_info WHERE order_opt_no = :lastOrderOptNo)
                        AND tvosi.order_opt_no < :lastOrderOptNo
                    )
                )
            """.trimIndent()
        } else {
            ""
        }

        val query = """
            ${getSelectFrom("TbViewOrderShippingInfoEmRepository.searchUserWritableProductByLastSeq")}
            WHERE tr.order_opt_no IS NULL
                AND tvosi.order_m_id = :mId
                AND (tvosi.unreceived_reply_yn IS NULL OR tvosi.unreceived_reply_yn = '${YnFlag.Const.Y}')
                AND tvosi.claim_in_progress_yn = '${YnFlag.Const.N}'
                AND tvosi.shipping_code = '${ShippingCode.COMPLETE}'
                AND tvosi.order_opt_qty > tvosi.claim_opt_qty
                $lastNoClause
                AND COALESCE(tvosi.order_type, '${OrderType.Constants.NORMAL}') IN (:orderType)
            ORDER BY tvosi.order_dt DESC, tvosi.order_opt_no DESC
            LIMIT :limit
                """.trimIndent()

        return sqlQueryWithEm.select(query, params, TbViewOrderShippingInfo::class.java)
    }

    override fun searchUserWritableProductByOffsetAndReviewChannel(mId: Long,
                                                                   offset: Long,
                                                                   limit: Long,
                                                                   reviewChannel: ReviewChannel
    ): List<TbViewOrderShippingInfo> =
            """
            ${getSelectFrom("TbViewOrderShippingInfoEmRepository.searchUserWritableProductByOffset")}
            WHERE tr.order_opt_no IS NULL
                AND tvosi.order_m_id = :mId
                AND (tvosi.unreceived_reply_yn IS NULL OR tvosi.unreceived_reply_yn = '${YnFlag.Const.Y}')
                AND tvosi.claim_in_progress_yn = '${YnFlag.Const.N}'
                AND tvosi.shipping_code = '${ShippingCode.COMPLETE}'
                AND tvosi.order_opt_qty > tvosi.claim_opt_qty
                AND COALESCE(tvosi.order_type, '${OrderType.Constants.NORMAL}') IN (:orderType)
            ORDER BY tvosi.order_dt DESC, tvosi.order_opt_no DESC
            LIMIT :offset, :limit
                """.trimIndent().let {
                sqlQueryWithEm.select(
                        it,
                        mapOf(
                                "mId" to mId,
                                "offset" to offset,
                                "limit" to limit,
                                "orderType" to OrderType.from(reviewChannel).map { orderType -> orderType.constant }
                        ),
                        TbViewOrderShippingInfo::class.java
                )
            }

    override fun countWritableReviewByMIdAndReviewChannel(mId: Long, reviewChannel: ReviewChannel): Long {
        return """
            /* $hintPrefix TbViewOrderShippingInfoEmRepository.countWritableReviewByMIdAndReviewChannel */
             SELECT COUNT(1)
                    FROM tb_view_order_shipping_info tvosi
                        LEFT OUTER JOIN tb_review tr
                            ON tvosi.order_opt_no = tr.order_opt_no 
                    WHERE tr.order_opt_no IS NULL
                        AND (tvosi.unreceived_reply_yn IS NULL OR tvosi.unreceived_reply_yn = '${YnFlag.Const.Y}')
                        AND tvosi.shipping_code = '${ShippingCode.COMPLETE}'
                        AND tvosi.claim_in_progress_yn = '${YnFlag.Const.N}'
                        AND tvosi.order_opt_qty > tvosi.claim_opt_qty
                        AND tvosi.order_m_id = :mId
                        AND COALESCE(tvosi.order_type, '${OrderType.Constants.NORMAL}') IN (:orderType)
        """.trimIndent().let {
            (sqlQueryWithEm.selectOne(
                    it,
                    mapOf("mId" to mId,
                          "orderType" to OrderType.from(reviewChannel).map { orderType -> orderType.constant })
            ) as BigInteger).toLong()
        }
    }
}