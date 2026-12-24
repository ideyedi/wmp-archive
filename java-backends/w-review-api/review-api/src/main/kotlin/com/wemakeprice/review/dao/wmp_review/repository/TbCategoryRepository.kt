package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbCategory
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.QueryUtil
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.math.BigInteger
import javax.persistence.QueryHint

@Repository
interface TbCategoryRepository : JpaRepository<TbCategory, Long> {
    @QueryHints(value = [QueryHint(
            name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
            value = "${QueryUtil.Constants.hintPrefix} TbCategoryRepository.findByReviewSeq"
    )])
    fun findByUseYnOrderByPriorityAsc(useYn: String): List<TbCategory>

    @QueryHints(value = [QueryHint(
            name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
            value = "${QueryUtil.Constants.hintPrefix} TbCategoryRepository.findByGcateCdAndUseYn"
    )])
    fun findByGcateCdAndUseYn(gcateCd: Long, useYn: String): List<TbCategory>

    @Query("""
        SELECT 
          distinct tc.* 
        FROM 
          tb_category tc 
          INNER JOIN tb_view_category_group_large tvcgl ON tc.gcate_cd = tvcgl.gcate_cd 
            AND tvcgl.use_yn = '${YnFlag.Const.Y}'
          INNER JOIN tb_view_category_divide tvcd ON tvcd.lcate_cd = tvcgl.lcate_cd
            AND tvcd.use_yn = '${YnFlag.Const.Y}'
        WHERE 
          tvcd.dcate_cd = :dcateCd
    """, nativeQuery = true)
    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbCategoryRepository.findByDcateCd")
    ])
    fun findByDcateCd(dcateCd: Long): List<TbCategory>

    @Query("""
        SELECT 
          distinct tc.* 
        FROM 
          tb_category tc 
          INNER JOIN tb_view_category_group_large tvcgl ON tc.gcate_cd = tvcgl.gcate_cd 
            AND tvcgl.use_yn = '${YnFlag.Const.Y}'
          INNER JOIN tb_view_category_divide tvcd ON tvcd.lcate_cd = tvcgl.lcate_cd
            AND tvcd.use_yn = '${YnFlag.Const.Y}'
          INNER JOIN tb_view_basic_prod_info tvbpi ON tvbpi.dcate_cd = tvcd.dcate_cd
        WHERE 
          tvbpi.prod_no = :prodNo
    """, nativeQuery = true)
    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbCategoryRepository.findByProdNo")
    ])
    fun findByProdNo(prodNo: BigInteger): List<TbCategory>
}