package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbViewCategoryDivide
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.QueryUtil
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.math.BigInteger
import javax.persistence.QueryHint

@Repository
interface TbViewCategoryDivideRepository : JpaRepository<TbViewCategoryDivide, Long> {

    @Query("""
        SELECT 
            COALESCE(
                (
                    SELECT 
                        tsqcm.cate_cd 
                    FROM 
                        tb_survey_question_category_mapping tsqcm
                        INNER JOIN tb_survey_question tsq
                            ON tsqcm.question_seq = tsq.question_seq
                            AND tsq.use_yn = '${YnFlag.Const.Y}'
                    WHERE 
                        tsqcm.cate_cd = tvcd.dcate_cd 
                    LIMIT 1
                ),
                (
                    SELECT 
                        tsqcm.cate_cd 
                    FROM 
                        tb_survey_question_category_mapping tsqcm
                        INNER JOIN tb_survey_question tsq
                            ON tsqcm.question_seq = tsq.question_seq
                            AND tsq.use_yn = '${YnFlag.Const.Y}'
                        INNER JOIN tb_view_category_small tvcs
                            ON tvcs.scate_cd = tsqcm.cate_cd
                            AND tvcs.use_yn = '${YnFlag.Const.Y}'
                            AND tvcs.disp_yn = '${YnFlag.Const.Y}'
                    WHERE 
                        tsqcm.cate_cd = tvcd.scate_cd 
                    LIMIT 1
                ),
                (
                    SELECT 
                        tsqcm.cate_cd 
                    FROM 
                        tb_survey_question_category_mapping tsqcm
                        INNER JOIN tb_survey_question tsq
                            ON tsqcm.question_seq = tsq.question_seq
                            AND tsq.use_yn = '${YnFlag.Const.Y}'
                        INNER JOIN tb_view_category_middle tvcm
                            ON tvcm.mcate_cd = tsqcm.cate_cd
                            AND tvcm.use_yn = '${YnFlag.Const.Y}'
                            AND tvcm.disp_yn = '${YnFlag.Const.Y}'
                    WHERE 
                        tsqcm.cate_cd = tvcd.mcate_cd 
                    LIMIT 1
                ),
                (
                    SELECT 
                        tsqcm.cate_cd 
                    FROM 
                        tb_survey_question_category_mapping tsqcm
                        INNER JOIN tb_survey_question tsq
                            ON tsqcm.question_seq = tsq.question_seq
                            AND tsq.use_yn = '${YnFlag.Const.Y}'
                        INNER JOIN tb_view_category_large tvcl
                            ON tvcl.lcate_cd = tsqcm.cate_cd
                            AND tvcl.use_yn = '${YnFlag.Const.Y}'
                            AND tvcl.disp_yn = '${YnFlag.Const.Y}'
                    WHERE 
                        tsqcm.cate_cd = tvcd.lcate_cd 
                    LIMIT 1
                )
            ) AS cateCd
        FROM 
            tb_view_basic_prod_info tvbpi
            INNER JOIN tb_view_category_divide tvcd 
                ON tvcd.dcate_cd = tvbpi.dcate_cd
                AND tvcd.use_yn = '${YnFlag.Const.Y}'
                AND tvcd.disp_yn = '${YnFlag.Const.Y}'
        WHERE
            tvbpi.prod_no = :prodNo
    """, nativeQuery = true)
    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbViewCategoryDivideRepository.findLowestSurveyMappedCateCd")
    ])
    fun findLowestSurveyMappedCateCd(prodNo: BigInteger): Long?

}