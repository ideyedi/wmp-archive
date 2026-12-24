package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.common.constants.CatalogExposureUnitType
import com.wemakeprice.review.common.constants.RestrictionDivision
import com.wemakeprice.review.common.constants.RestrictionKind
import com.wemakeprice.review.common.db.SqlQueryWithEm
import com.wemakeprice.review.constants.UserStatus
import com.wemakeprice.review.dao.wmp_review.entity.TbReviewAttachFile
import com.wemakeprice.review.dao.wmp_review.entity.custom.PhotoReviewImageForProduct
import com.wemakeprice.review.enums.AttachType
import com.wemakeprice.review.enums.UpperYnFlag
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.PaginationUtil
import com.wemakeprice.review.lib.QueryUtil
import com.wemakeprice.review.lib.QueryUtil.Constants.hintPrefix
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.math.BigInteger
import javax.persistence.QueryHint

@Repository
interface TbReviewAttachFileRepository : JpaRepository<TbReviewAttachFile, BigInteger>, TbReviewAttachFileEmRepository {
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewAttachFileRepository.findByAttachSeq")])
    fun findByAttachSeq(attachSeq: BigInteger): TbReviewAttachFile?

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewAttachFileRepository.findTopByOrderByAttachSeqDesc")])
    fun findTopByOrderByAttachSeqDesc(): TbReviewAttachFile?

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewAttachFileRepository.findByReviewSeqAndDelYn")])
    fun findByReviewSeqAndDelYn(reviewSeq: BigInteger, delYn: String): List<TbReviewAttachFile>

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewAttachFileRepository.findByReviewSeqAndDelYnOrderBySortNo")])
    fun findByReviewSeqAndDelYnOrderBySortNo(reviewSeq: BigInteger, delYn: String): List<TbReviewAttachFile>

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewAttachFileRepository.findByReviewSeqOrderByAttachSeq")])
    fun findByReviewSeqOrderByAttachSeq(reviewSeq: BigInteger): List<TbReviewAttachFile>

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewAttachFileRepository.findByReviewSeqAndAttachSeqNotInAndDelYn")])
    fun findByReviewSeqAndAttachSeqNotInAndDelYn(reviewSeq: BigInteger,
                                                 attachSeq: List<BigInteger>,
                                                 delYn: String
    ): List<TbReviewAttachFile>

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewAttachFileRepository.findByReviewSeqInAndDelYn")])
    fun findByReviewSeqInAndDelYn(reviewSeq: List<BigInteger>, delYn: String): List<TbReviewAttachFile>

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewAttachFileRepository.findByReviewSeqInAndDelYnOrderBySortNo")])
    fun findByReviewSeqInAndDelYnOrderBySortNo(reviewSeq: List<BigInteger>, delYn: String): List<TbReviewAttachFile>

    @Query("""
        SELECT traf
        FROM TbReviewAttachFile traf
            LEFT JOIN TbReview tr ON traf.reviewSeq = tr.reviewSeq
        WHERE traf.delYn = '${YnFlag.Const.N}'
            AND traf.attachSeq IN :attachSeqList
            AND (traf.reviewSeq = 0
                OR tr.reviewMId = :mId)
    """)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewAttachFileRepository.findInAttachFileByMId")])
    fun findInAttachFileByMId(mId: Long, attachSeqList: List<BigInteger>): List<TbReviewAttachFile>

    @Query("""
        SELECT COUNT(traf)
        FROM TbReviewAttachFile traf
            LEFT JOIN TbReview tr ON traf.reviewSeq = tr.reviewSeq
        WHERE traf.delYn = '${YnFlag.Const.N}'
            AND traf.attachSeq IN :attachSeqList
            AND (traf.reviewSeq = 0
                OR tr.reviewMId = :mId)
            AND traf.attachType = :attachType
    """)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewAttachFileRepository.countInAttachFileByMIdAndAttachType")])
    fun countInAttachFileByMIdAndAttachType(mId: Long, attachSeqList: List<BigInteger>, attachType: String): Int

    @Query("""
        SELECT tra.* 
        FROM tb_review tr 
          INNER JOIN tb_review_attachfile tra ON tr.review_seq = tra.review_seq 
        WHERE 
          tr.review_seq = :reviewSeq 
          AND tr.review_m_id = :mId 
          AND tr.exposure_yn = '${YnFlag.Const.Y}'
          AND tr.blind_yn = '${YnFlag.Const.N}'
          AND tr.del_yn = '${YnFlag.Const.N}'
          AND tra.del_yn = '${YnFlag.Const.N}'
        ORDER BY tra.sort_no 
        LIMIT 1        
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewAttachFileRepository.findOneByReviewSeqAndMIdOrderBySortNo")])
    fun findOneByReviewSeqAndMIdOrderBySortNo(reviewSeq: BigInteger, mId: Long): TbReviewAttachFile?
}

interface TbReviewAttachFileEmRepository {
    fun searchProductImageByOffset(mId: Long, productNo: BigInteger, page: Long, limit: Long
    ): List<PhotoReviewImageForProduct>

    fun searchProductImageByOffsetWithParentProd(mId: Long, productNo: BigInteger, page: Long, limit: Long
    ): List<PhotoReviewImageForProduct>

    fun searchProductImageByLastAttachSeq(mId: Long, productNo: BigInteger, lastAttachSeq: BigInteger, limit: Long
    ): List<PhotoReviewImageForProduct>

    fun searchProductImageByLastAttachSeqWithParentProd(mId: Long, productNo: BigInteger, lastAttachSeq: BigInteger, limit: Long
    ): List<PhotoReviewImageForProduct>

    fun searchProductImageByDealNo(mId: Long, dealNo: BigInteger, page: Long, limit: Long
    ): List<PhotoReviewImageForProduct>

    fun searchProductImageByDealNoWithParentProd(mId: Long, dealNo: BigInteger, page: Long, limit: Long
    ): List<PhotoReviewImageForProduct>

    fun searchProductImageByCatalogId(mId: Long, catalogId: Long, page: Long, limit: Long
    ): List<PhotoReviewImageForProduct>

    fun searchProductImageByCatalogIdWithParentProd(mId: Long, catalogId: Long, page: Long, limit: Long
    ): List<PhotoReviewImageForProduct>
}

@Repository
class TbReviewAttachFileEmRepositoryImpl(
        private val sqlQueryWithEm: SqlQueryWithEm
) : TbReviewAttachFileEmRepository {

    override fun searchProductImageByOffset(mId: Long,
                                            productNo: BigInteger,
                                            page: Long,
                                            limit: Long
    ): List<PhotoReviewImageForProduct> =
            execSearchSingleProductQuery("TbReviewAttachFileEmRepository.searchByOffset",
                                         mId,
                                         productNo,
                                         "",
                                         hashMapOf(
                                                 "offset" to PaginationUtil.getOffsetByPage(page, limit),
                                                 "limit" to limit
                                         ),
                                         ":offset, :limit")

    override fun searchProductImageByOffsetWithParentProd(mId: Long,
                                                          productNo: BigInteger,
                                                          page: Long,
                                                          limit: Long
    ): List<PhotoReviewImageForProduct> =
            execSearchSingleProductWithParentProdQuery("TbReviewAttachFileEmRepository.searchProductImageByOffsetWithParentProd",
                                                       mId,
                                                       productNo,
                                                       "",
                                                       hashMapOf(
                                                               "offset" to PaginationUtil.getOffsetByPage(page, limit),
                                                               "limit" to limit
                                                       ),
                                                       ":offset, :limit")

    override fun searchProductImageByLastAttachSeq(mId: Long,
                                                   productNo: BigInteger,
                                                   lastAttachSeq: BigInteger,
                                                   limit: Long
    ): List<PhotoReviewImageForProduct> {
        var extensionWhereClause = ""
        val extensionWhereParams = hashMapOf<String, Any>(
                "limit" to limit
        )

        if (lastAttachSeq >= 0.toBigInteger()) {
            val tbReviewAttachFile = findByAttachSeq(lastAttachSeq) ?: return listOf()

            extensionWhereParams["lastReviewSeq"] = tbReviewAttachFile.reviewSeq
            extensionWhereParams["lastAttachSeq"] = lastAttachSeq

            /**
             * 1. 현재 이미지와 같은 리뷰의 다음 이미지
             * 2. 현재 리뷰보다 먼저 등록된 리뷰
             * 3. 같은 시각에 등록된 리뷰 중에서 현재 리뷰보다 seq가 낮은 리뷰
             */
            extensionWhereClause = """
    AND (
        tra.attach_seq IN (
            SELECT attach_seq
            FROM tb_review_attachfile 
            WHERE review_seq = :lastReviewSeq AND attach_seq > :lastAttachSeq
            AND attach_type = '${AttachType.IMG.name}'
        ) 
        OR tr.reg_date < (SELECT reg_date FROM tb_review WHERE review_seq = :lastReviewSeq)
        OR (
            tr.review_seq < :lastReviewSeq 
            AND tr.reg_date = (SELECT reg_date FROM tb_review WHERE review_seq = :lastReviewSeq)
        )
    )
    """
        }

        return execSearchSingleProductQuery("TbReviewAttachFileEmRepository.searchByLastAttachSeq",
                                            mId,
                                            productNo,
                                            extensionWhereClause,
                                            extensionWhereParams,
                                            ":limit")
    }

    override fun searchProductImageByLastAttachSeqWithParentProd(mId: Long,
                                                                 productNo: BigInteger,
                                                                 lastAttachSeq: BigInteger,
                                                                 limit: Long
    ): List<PhotoReviewImageForProduct> {
        var extensionWhereClause = ""
        val extensionWhereParams = hashMapOf<String, Any>(
                "limit" to limit
        )

        if (lastAttachSeq >= 0.toBigInteger()) {
            val tbReviewAttachFile = findByAttachSeq(lastAttachSeq) ?: return listOf()

            extensionWhereParams["lastReviewSeq"] = tbReviewAttachFile.reviewSeq
            extensionWhereParams["lastAttachSeq"] = lastAttachSeq

            /**
             * 1. 현재 이미지와 같은 리뷰의 다음 이미지
             * 2. 현재 리뷰보다 먼저 등록된 리뷰
             * 3. 같은 시각에 등록된 리뷰 중에서 현재 리뷰보다 seq가 낮은 리뷰
             */
            extensionWhereClause = """
    AND (
        tra.attach_seq IN (
            SELECT attach_seq
            FROM tb_review_attachfile 
            WHERE review_seq = :lastReviewSeq AND attach_seq > :lastAttachSeq
            AND attach_type = '${AttachType.IMG.name}'
        ) 
        OR tr.reg_date < (SELECT reg_date FROM tb_review WHERE review_seq = :lastReviewSeq)
        OR (
            tr.review_seq < :lastReviewSeq 
            AND tr.reg_date = (SELECT reg_date FROM tb_review WHERE review_seq = :lastReviewSeq)
        )
    )
    """
        }

        return execSearchSingleProductWithParentProdQuery("TbReviewAttachFileEmRepository.searchProductImageByLastAttachSeqWithParentProd",
                                                          mId,
                                                          productNo,
                                                          extensionWhereClause,
                                                          extensionWhereParams,
                                                          ":limit")
    }

    override fun searchProductImageByDealNo(mId: Long,
                                            dealNo: BigInteger,
                                            page: Long,
                                            limit: Long
    ): List<PhotoReviewImageForProduct> =
            execSearchMultipleProductQuery("TbReviewAttachFileEmRepository.searchByDealNo",
                                           mId, dealNo, "wmp_public.deal_prod", "deal_no", "", page, limit)

    override fun searchProductImageByDealNoWithParentProd(mId: Long,
                                                          dealNo: BigInteger,
                                                          page: Long,
                                                          limit: Long
    ): List<PhotoReviewImageForProduct> =
            execSearchMultipleProductWithParentProdQuery("TbReviewAttachFileEmRepository.searchProductImageByDealNoWithParentProd",
                                                         mId, dealNo, "wmp_public.deal_prod", "deal_no", "", page, limit)

    override fun searchProductImageByCatalogId(mId: Long,
                                               catalogId: Long,
                                               page: Long,
                                               limit: Long
    ): List<PhotoReviewImageForProduct> =
            execSearchMultipleProductQuery("TbReviewAttachFileEmRepository.searchByCatalogId",
                                           mId,
                                           catalogId,
                                           "wsin_ctlg_buycdt_set_prod_mapping",
                                           "ctlg_seq",
                                           "AND joinTable.exposure_unit_type != '${CatalogExposureUnitType.PRODUCT}'",
                                           page,
                                           limit)

    override fun searchProductImageByCatalogIdWithParentProd(mId: Long,
                                                             catalogId: Long,
                                                             page: Long,
                                                             limit: Long
    ): List<PhotoReviewImageForProduct> =
            execSearchMultipleProductWithParentProdQuery("TbReviewAttachFileEmRepository.searchProductImageByCatalogIdWithParentProd",
                                                         mId,
                                                         catalogId,
                                                         "wsin_ctlg_buycdt_set_prod_mapping",
                                                         "ctlg_seq",
                                                         "AND joinTable.exposure_unit_type != '${CatalogExposureUnitType.PRODUCT}'",
                                                         page,
                                                         limit)

    private val isWithdraw = "tvbmi.user_status IN (${UserStatus.withdrawStatus().joinToString(", ")})"

    private fun getSelectClause(queryId: String, attachFileAlias: String, mId: Long): String = """
/* $hintPrefix $queryId */
SELECT $attachFileAlias.attach_seq,
       $attachFileAlias.review_seq,
       IF($isWithdraw,
           '',
           tu.profile_image_uri
           ) AS profile_image_uri,
       IF($isWithdraw,
           '*****',
           IF(tu.expose_name_yn = '${YnFlag.Const.Y}',
               tvbmi.user_name,
               tu.nickname)
           ) AS user_name,
       $attachFileAlias.attach_url,
       $attachFileAlias.attach_width,
       $attachFileAlias.attach_height,
       $attachFileAlias.attach_type,
       tu.m_id,
       (tu.m_id = $mId) AS is_mine,
       $isWithdraw AS is_withdraw
"""

    private fun execSearchSingleProductQuery(queryId: String,
                                             mId: Long,
                                             productNo: BigInteger,
                                             extensionWhereClause: String,
                                             extensionWhereParams: HashMap<String, Any> = hashMapOf(),
                                             limitClause: String
    ): List<PhotoReviewImageForProduct> {
        val query = """
${getSelectClause(queryId, "tra", mId)}
FROM tb_review_attachfile tra
    INNER JOIN tb_review tr ON tra.review_seq = tr.review_seq
    INNER JOIN tb_view_basic_prod_info tvbpi ON tr.prod_no = tvbpi.prod_no
    INNER JOIN tb_user tu ON tr.review_m_id = tu.m_id
    INNER JOIN tb_view_basic_member_info tvbmi ON tr.review_m_id = tvbmi.m_id
    LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
        AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}'
        AND tvmri.cate_cd = tvbpi.dcate_cd
WHERE tr.prod_no = :prodNo
    AND ${QueryUtil.Constants.isExposeReview}
    AND tr.del_yn = '${YnFlag.Const.N}'
    AND tr.blind_yn = '${YnFlag.Const.N}'
    AND tr.exposure_yn = '${YnFlag.Const.Y}'
    AND tra.del_yn = '${YnFlag.Const.N}'
    $extensionWhereClause
ORDER BY tr.review_seq DESC,tra.sort_no ASC
LIMIT $limitClause
"""

        val params = HashMap<String, Any>(extensionWhereParams)
        params["prodNo"] = productNo

        return sqlQueryWithEm.select(query, params, PhotoReviewImageForProduct::class.java)
    }

    private fun execSearchSingleProductWithParentProdQuery(queryId: String,
                                                           mId: Long,
                                                           productNo: BigInteger,
                                                           extensionWhereClause: String,
                                                           extensionWhereParams: HashMap<String, Any> = hashMapOf(),
                                                           limitClause: String
    ): List<PhotoReviewImageForProduct> {
        val query = """
${getSelectClause(queryId, "tra", mId)}
FROM tb_review_attachfile tra
    INNER JOIN tb_review tr ON tra.review_seq = tr.review_seq
    INNER JOIN tb_view_basic_prod_info tvbpi ON tr.prod_no = tvbpi.prod_no
    INNER JOIN (${QueryUtil.Constants.selectProdWithParentProd}) prod_list on tvbpi.prod_no = prod_list.prod_no
    INNER JOIN tb_user tu ON tr.review_m_id = tu.m_id
    INNER JOIN tb_view_basic_member_info tvbmi ON tr.review_m_id = tvbmi.m_id
    LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
        AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}'
        AND tvmri.cate_cd = tvbpi.dcate_cd
WHERE ${QueryUtil.Constants.isExposeReview}
    AND tr.del_yn = '${YnFlag.Const.N}'
    AND tr.blind_yn = '${YnFlag.Const.N}'
    AND tr.exposure_yn = '${YnFlag.Const.Y}'
    AND tra.del_yn = '${YnFlag.Const.N}'
    $extensionWhereClause
ORDER BY tr.review_seq DESC,tra.sort_no ASC
LIMIT $limitClause
"""

        val params = HashMap<String, Any>(extensionWhereParams)
        params["prodNo"] = productNo

        return sqlQueryWithEm.select(query, params, PhotoReviewImageForProduct::class.java)
    }

    private fun execSearchMultipleProductQuery(queryId: String,
                                               mId: Long,
                                               searchNo: Number,
                                               searchTable: String,
                                               searchKey: String,
                                               extensionWhereClause: String,
                                               page: Long,
                                               limit: Long
    ): List<PhotoReviewImageForProduct> {
        // sort_no의 LPAD는 마이그레이션 당시 sort_no를 attach_seq로 잡았기 때문
        // 로직상 sort_no는 10 이상 커질 수 없습니다.
        val query = """
${getSelectClause(queryId, "temp", mId)}
FROM (
        SELECT tra.attach_seq,
               tra.attach_url,
               tra.attach_width,
               tra.attach_height,
               tra.sort_no,
               tra.attach_type,
               tr.review_seq,
               tr.review_m_id,
               tr.reg_date,
               tvbpi.review_disp,
               tvbpi.dcate_cd,
               CONCAT(LPAD(tr.review_seq, 12, 0), LPAD(1000000 - tra.sort_no, 7, 0)) AS sort_key
        FROM tb_review_attachfile tra
            INNER JOIN tb_review tr ON tra.review_seq = tr.review_seq
            INNER JOIN $searchTable joinTable ON tr.prod_no = joinTable.prod_no
                AND joinTable.use_yn = '${UpperYnFlag.Const.Y}'
            INNER JOIN tb_view_basic_prod_info tvbpi ON tr.prod_no = tvbpi.prod_no
                ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
        WHERE joinTable.${searchKey} = :${searchKey}
            $extensionWhereClause
            AND tr.del_yn = '${YnFlag.Const.N}'
            AND tr.blind_yn = '${YnFlag.Const.N}'
            AND tr.exposure_yn = '${YnFlag.Const.Y}'
            AND tra.del_yn = '${YnFlag.Const.N}'
            AND tra.attach_type = '${AttachType.IMG.name}'
        ORDER BY tr.review_seq DESC, tra.sort_no ASC
        LIMIT :offset, :limit
    ) temp
        INNER JOIN tb_review tr2 ON tr2.review_seq = temp.review_seq
        LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
            AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}' 
            AND tvmri.cate_cd = temp.dcate_cd 
        INNER JOIN tb_user tu ON tr2.review_m_id = tu.m_id
        INNER JOIN tb_view_basic_member_info tvbmi on tr2.review_m_id = tvbmi.m_id
WHERE ${QueryUtil.Constants.getIsExposeReviewByAlias("temp", "tvmri")}
ORDER BY temp.sort_key DESC
"""
        val params = hashMapOf(
                searchKey to searchNo,
                "offset" to PaginationUtil.getOffsetByPage(page, limit),
                "limit" to limit
        )

        return sqlQueryWithEm.select(query, params, PhotoReviewImageForProduct::class.java)
    }

    private fun execSearchMultipleProductWithParentProdQuery(queryId: String,
                                                             mId: Long,
                                                             searchNo: Number,
                                                             searchTable: String,
                                                             searchKey: String,
                                                             extensionWhereClause: String,
                                                             page: Long,
                                                             limit: Long
    ): List<PhotoReviewImageForProduct> {
        // sort_no의 LPAD는 마이그레이션 당시 sort_no를 attach_seq로 잡았기 때문
        // 로직상 sort_no는 10 이상 커질 수 없습니다.
        val query = """
${getSelectClause(queryId, "temp", mId)}
FROM (
        SELECT tra.attach_seq,
               tra.attach_url,
               tra.attach_width,
               tra.attach_height,
               tra.sort_no,
               tra.attach_type,
               tr.review_seq,
               tr.review_m_id,
               tr.reg_date,
               tvbpi.review_disp,
               tvbpi.dcate_cd,
               CONCAT(LPAD(tr.review_seq, 12, 0), LPAD(1000000 - tra.sort_no, 7, 0)) AS sort_key
        FROM tb_review_attachfile tra
            INNER JOIN tb_review tr ON tra.review_seq = tr.review_seq
            INNER JOIN (
              SELECT tvbpi.prod_no
               FROM tb_view_basic_prod_info tvbpi
               INNER JOIN $searchTable joinTable ON tvbpi.prod_no = joinTable.prod_no
                 AND joinTable.use_yn = '${UpperYnFlag.Const.Y}'
                 $extensionWhereClause
      	       WHERE joinTable.${searchKey} = :${searchKey}
                 ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
    		   UNION
    		   SELECT tppm.parent_prod_no
               FROM tb_view_basic_prod_info tvbpi
               INNER JOIN tb_prod_parent_mapping tppm on tvbpi.prod_no = tppm.prod_no
               INNER JOIN $searchTable joinTable ON tvbpi.prod_no = joinTable.prod_no
                 AND joinTable.use_yn = '${UpperYnFlag.Const.Y}'
                 $extensionWhereClause
               WHERE joinTable.${searchKey} = :${searchKey}
                 ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}) prod_list ON tr.prod_no = prod_list.prod_no
        INNER JOIN tb_view_basic_prod_info tvbpi ON prod_list.prod_no = tvbpi.prod_no
        WHERE 1 = 1
            AND tr.del_yn = '${YnFlag.Const.N}'
            AND tr.blind_yn = '${YnFlag.Const.N}'
            AND tr.exposure_yn = '${YnFlag.Const.Y}'
            AND tra.del_yn = '${YnFlag.Const.N}'
            AND tra.attach_type = '${AttachType.IMG.name}'
        ORDER BY tr.review_seq DESC, tra.sort_no ASC
        LIMIT :offset, :limit
    ) temp
        INNER JOIN tb_review tr2 ON tr2.review_seq = temp.review_seq
        LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
            AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}' 
            AND tvmri.cate_cd = temp.dcate_cd 
        INNER JOIN tb_user tu ON tr2.review_m_id = tu.m_id
        INNER JOIN tb_view_basic_member_info tvbmi on tr2.review_m_id = tvbmi.m_id
WHERE ${QueryUtil.Constants.getIsExposeReviewByAlias("temp", "tvmri")}
ORDER BY temp.sort_key DESC
"""
        val params = hashMapOf(
                searchKey to searchNo,
                "offset" to PaginationUtil.getOffsetByPage(page, limit),
                "limit" to limit
        )

        return sqlQueryWithEm.select(query, params, PhotoReviewImageForProduct::class.java)
    }

    private fun findByAttachSeq(attachSeq: BigInteger): TbReviewAttachFile? =
            sqlQueryWithEm.selectOne("""
SELECT *
FROM tb_review_attachfile
WHERE attach_seq = :attachSeq
            """, hashMapOf("attachSeq" to attachSeq), TbReviewAttachFile::class.java)
}
