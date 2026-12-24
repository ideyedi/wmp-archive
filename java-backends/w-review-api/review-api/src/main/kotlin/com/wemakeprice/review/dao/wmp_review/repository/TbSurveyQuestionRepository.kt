package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbSurveyQuestion
import com.wemakeprice.review.dao.wmp_review.entity.custom.*
import com.wemakeprice.review.enums.SurveyInputType
import com.wemakeprice.review.enums.SurveyType
import com.wemakeprice.review.enums.UpperYnFlag
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.QueryUtil
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.math.BigInteger
import javax.persistence.EntityManager
import javax.persistence.PersistenceContext
import javax.persistence.QueryHint

@Repository
interface TbSurveyQuestionRepository : JpaRepository<TbSurveyQuestion, Long>, TbSurveyQuestionRepositoryCustom {

    fun findByManagedName(managedName: String): TbSurveyQuestion?

    fun findByTypeCdAndManagedName(typeCd: String, managedName: String): TbSurveyQuestion?

    fun findByQuestionSeq(questionSeq: Long): TbSurveyQuestion?

    fun findByQuestionSeqIn(questionSeqs: List<Long>): List<TbSurveyQuestion>

    @Query("""
        SELECT
	        tsq.question_seq AS questionSeq,
            tsq.name AS name,
            tsq.type_cd AS typeCd,
            tsq.input_type_cd AS inputTypeCd,
            tsqcm.cate_cd AS cateCd,
            tsqcm.priority AS priority
        FROM
            tb_survey_question tsq 
            INNER JOIN  tb_survey_question_category_mapping tsqcm 
                ON tsqcm.question_seq = tsq.question_seq
            , (
                SELECT
                    tvcd.lcate_cd, tvcd.mcate_cd, tvcd.scate_cd, tvcd.dcate_cd
                FROM
                    tb_view_category_divide tvcd
                    INNER JOIN tb_view_category_large tvcl ON tvcl.lcate_cd = tvcd.lcate_cd
                        AND tvcl.use_yn = '${UpperYnFlag.Const.Y}' AND tvcl.disp_yn = '${UpperYnFlag.Const.Y}'
                    INNER JOIN tb_view_category_middle tvcm ON tvcm.mcate_cd = tvcd.mcate_cd
                        AND tvcm.use_yn = '${UpperYnFlag.Const.Y}' AND tvcm.disp_yn = '${UpperYnFlag.Const.Y}'
                    INNER JOIN tb_view_category_small tvcs ON tvcs.scate_cd = tvcd.scate_cd
                        AND tvcs.use_yn = '${UpperYnFlag.Const.Y}' AND tvcs.disp_yn = '${UpperYnFlag.Const.Y}'
                    INNER JOIN tb_view_basic_prod_info prod ON prod.dcate_cd = tvcd.dcate_cd                          
                WHERE prod_no = :prodNo
                    AND tvcd.use_yn = '${UpperYnFlag.Const.Y}' AND tvcd.disp_yn = '${UpperYnFlag.Const.Y}'
                    ) AS cate                
        WHERE tsqcm.cate_cd IN (cate.lcate_cd, cate.mcate_cd, cate.scate_cd, cate.dcate_cd)
            AND tsq.use_yn = '${YnFlag.Const.Y}'
        ORDER BY tsqcm.cate_cd DESC, tsqcm.priority ASC, tsq.question_seq ASC
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "${QueryUtil.Constants.hintPrefix} TbSurveyQuestionRepository.findByProdNo")])
    fun findByProdNo(prodNo: BigInteger): List<SurveyQuestionMappedCateCd>

    @Query("""
        SELECT
	        tsq.question_seq AS questionSeq,
            tsq.name AS name,
            tsq.type_cd AS typeCd,
            tsq.input_type_cd AS inputTypeCd,
            tsqcm.cate_cd AS cateCd,
            tsqcm.priority AS priority,
            trsa.chosen_objective_attr_seq AS chosenObjectiveAttrSeq,
	        trsa.input_value AS inputValue,
	        trsa.rating_value AS ratingValue 
        FROM
            tb_survey_question tsq 
            INNER JOIN tb_survey_question_category_mapping tsqcm 
                ON tsqcm.question_seq = tsq.question_seq
            LEFT JOIN tb_review_survey_answer trsa 
                ON trsa.question_seq = tsq.question_seq AND trsa.review_seq = :reviewSeq
            , (
                SELECT
                    tvcd.lcate_cd, tvcd.mcate_cd, tvcd.scate_cd, tvcd.dcate_cd
                FROM
                    tb_view_category_divide tvcd
                    INNER JOIN tb_view_category_large tvcl ON tvcl.lcate_cd = tvcd.lcate_cd                    
                        AND tvcl.use_yn = '${UpperYnFlag.Const.Y}' AND tvcl.disp_yn = '${UpperYnFlag.Const.Y}'
                    INNER JOIN tb_view_category_middle tvcm ON tvcm.mcate_cd = tvcd.mcate_cd                    
                        AND tvcm.use_yn = '${UpperYnFlag.Const.Y}' AND tvcm.disp_yn = '${UpperYnFlag.Const.Y}'
                    INNER JOIN tb_view_category_small tvcs ON tvcs.scate_cd = tvcd.scate_cd                   
                        AND tvcs.use_yn = '${UpperYnFlag.Const.Y}' AND tvcs.disp_yn = '${UpperYnFlag.Const.Y}'
                    INNER JOIN tb_view_basic_prod_info prod ON prod.dcate_cd = tvcd.dcate_cd       
                WHERE prod_no = :prodNo
                    AND tvcd.use_yn = '${UpperYnFlag.Const.Y}' AND tvcd.disp_yn = '${UpperYnFlag.Const.Y}'
                ) AS cate                
        WHERE tsqcm.cate_cd IN (cate.lcate_cd, cate.mcate_cd, cate.scate_cd, cate.dcate_cd)
            AND tsq.use_yn = '${YnFlag.Const.Y}'            
        ORDER BY tsqcm.cate_cd DESC, tsqcm.priority ASC, tsq.question_seq ASC
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "${QueryUtil.Constants.hintPrefix} TbSurveyQuestionRepository.findByProdNoAndReviewSeq")])
    fun findByProdNoAndReviewSeq(prodNo: BigInteger, reviewSeq: BigInteger): List<SurveyQuestionMappedCateCdAnswer>

    @Query("""
        SELECT
            tsq.question_seq AS questionSeq,
            tsq.name,
            tsq.managed_name AS managedName,
            tsq.type_cd AS typeCd,
            tsq.input_type_cd AS inputTypeCd,
            '' AS inputTypeText,
            IF(tsq.input_type_cd = '${SurveyInputType.Constants.OBJECTIVE}', (
                SELECT
                    GROUP_CONCAT(CONCAT(tsqao.attr_seq, ':', tsqao.item_value) ORDER BY tsqao.attr_seq ASC SEPARATOR '/')
                FROM
                    tb_survey_question_attr_objective AS tsqao
                WHERE
                    tsq.question_seq = tsqao.question_seq 
            ), '') AS objectiveValues
            , IF(tsq.input_type_cd = '${SurveyInputType.Constants.SUBJECTIVE}', (
                SELECT
                    CONCAT(
                        tsqas.valid_range_start
                        , '/'
                        , tsqas.valid_range_end 
                        , '/'
                        , tsqas.item_unit 
                    )
                FROM
                    tb_survey_question_attr_subjective AS tsqas
                WHERE
                    tsq.question_seq = tsqas.question_seq 
                LIMIT
                    1
            ), '') AS subjectiveValues,
            tsq.use_yn AS useYn,
            tsqcm.priority, 
            IFNULL(LENGTH((
                SELECT
                    GROUP_CONCAT(CONCAT('.') SEPARATOR '')
                FROM
                    tb_review_survey_answer trsa
                WHERE
                    trsa.question_seq = tsq.question_seq
                    AND trsa.prod_no = :prodNo
                LIMIT 10
            )), 0) AS minimumAnswerCount
        FROM
            tb_survey_question tsq
            INNER JOIN tb_survey_question_category_mapping tsqcm
                ON tsqcm.question_seq = tsq.question_seq 
                AND tsqcm.cate_cd = :surveyMappedCateCd
        WHERE
            tsq.type_cd = '${SurveyType.Constants.CUSTOMER}'
            AND tsq.use_yn = '${YnFlag.Const.Y}'
        ORDER BY 
            tsqcm.priority ASC,
            tsqcm.question_seq ASC
    """, nativeQuery = true)
    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbSurveyQuestionRepository.findCustomerQuestionAttributes")
    ])
    fun findCustomerQuestionAttributes(prodNo: BigInteger,
                                       surveyMappedCateCd: Long
    ): List<SurveyQuestionAttributeWithAnswerCount>

    @Query("""
        SELECT
            tsq.question_seq AS questionSeq,
            tsq.type_cd AS typeCd,
            tsq.input_type_cd AS inputTypeCd,
            IFNULL((
            SELECT
                group_concat(attr_seq ORDER BY attr_seq ASC) 
            FROM
                tb_survey_question_attr_objective tsqao
            WHERE
                question_seq = :questionSeq), '') AS objectiveAttrs,
            IFNULL(tsqas.valid_range_start, 0) AS validRangeStart,
            IFNULL(tsqas.valid_range_end, 0) AS validRangeEnd
        FROM
            tb_survey_question tsq
        LEFT JOIN tb_survey_question_attr_subjective tsqas ON
            tsq.question_seq = tsqas.question_seq
        WHERE
            tsq.use_yn = '${YnFlag.Const.Y}'
            AND tsq.question_seq = :questionSeq
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "${QueryUtil.Constants.hintPrefix} TbSurveyQuestionRepository.findWithAttrByQuestionSeq")])
    fun findWithAttrByQuestionSeq(questionSeq: Long): SurveyQuestionAttrInfo?
}

interface TbSurveyQuestionRepositoryCustom {
    fun findSurveyQuestionAttributeByTypeCdAndName(typeCd: String, name: String): List<SurveyQuestionAttribute>

    fun findSurveyQuestionAttributeByCateCd(cateCd: Long): List<SurveyQuestionAttribute>
}

@Repository
class TbSurveyQuestionRepositoryCustomImpl : TbSurveyQuestionRepositoryCustom, CustomRepositoryBase() {

    @PersistenceContext
    private lateinit var entityManager: EntityManager

    private fun nameCondition(name: String): String = if (name != "ALL") "AND tsq.name = :name" else ""

    private fun getInputTypeTextQuery(): String =
            """
            CASE tsq.input_type_cd
                WHEN '${SurveyInputType.Constants.RATING}' THEN '${SurveyInputType.Constants.RATING_TEXT}'
                WHEN '${SurveyInputType.Constants.OBJECTIVE}' THEN '${SurveyInputType.Constants.OBJECTIVE_TEXT}'
                WHEN '${SurveyInputType.Constants.SUBJECTIVE}' THEN '${SurveyInputType.Constants.SUBJECTIVE_TEXT}'
                ELSE ''
            END
            """.trimIndent()

    private fun getObjectiveValuesSubQuery(): String =
            """
            IF(tsq.input_type_cd = '${SurveyInputType.Constants.OBJECTIVE}', IFNULL((
                SELECT
                    GROUP_CONCAT(tsqao.item_value ORDER BY tsqao.attr_seq ASC SEPARATOR '/')
                FROM
                    tb_survey_question_attr_objective AS tsqao
                WHERE
                    tsq.question_seq = tsqao.question_seq
            ), ''), '')
            """.trimIndent()

    private fun getSubjectiveValuesSubQuery(): String =
            """
            IF(tsq.input_type_cd = '${SurveyInputType.Constants.SUBJECTIVE}', IFNULL((
                SELECT
                    CONCAT(
                        tsqas.valid_range_start
                        , '/'
                        , tsqas.valid_range_end 
                        , '/'
                        , tsqas.item_unit 
                    )
                FROM
                    tb_survey_question_attr_subjective AS tsqas
                WHERE
                    tsq.question_seq = tsqas.question_seq
            ), ''), '')
            """.trimIndent()

    @Suppress("UNCHECKED_CAST")
    @Transactional
    override fun findSurveyQuestionAttributeByTypeCdAndName(typeCd: String,
                                                            name: String
    ): List<SurveyQuestionAttribute> {
        return entityManager.createNativeQuery("""
            ${queryId(::findSurveyQuestionAttributeByTypeCdAndName.name)} 
        SELECT
            tsq.question_seq AS questionSeq
            , tsq.name 
            , tsq.managed_name AS managedName
            , tsq.type_cd AS typeCd
            , tsq.input_type_cd AS inputTypeCd
            , ${getInputTypeTextQuery()} AS inputTypeText
            , ${getObjectiveValuesSubQuery()} AS objectiveValues
            , ${getSubjectiveValuesSubQuery()} AS subjectiveValues
            , tsq.use_yn AS useYn 
            , 0 AS priority
        FROM    
            tb_survey_question AS tsq
        WHERE
            tsq.type_cd = :typeCd
            ${nameCondition(name)}
        ORDER BY
            tsq.question_seq ASC
        """.trimIndent(), SurveyQuestionAttributeEntity::class.java).apply {
            setParameter("typeCd", typeCd)
            if (name != "ALL") {
                setParameter("name", name)
            }
        }.resultList.let {
            it as List<SurveyQuestionAttribute>
        }
    }

    @Suppress("UNCHECKED_CAST")
    @Transactional
    override fun findSurveyQuestionAttributeByCateCd(cateCd: Long): List<SurveyQuestionAttribute> {
        return entityManager.createNativeQuery("""
            ${queryId(::findSurveyQuestionAttributeByCateCd.name)} 
        SELECT
            tsq.question_seq AS questionSeq
            , tsq.name 
            , tsq.managed_name AS managedName
            , tsq.type_cd AS typeCd
            , tsq.input_type_cd AS inputTypeCd
            , ${getInputTypeTextQuery()} AS inputTypeText
            , ${getObjectiveValuesSubQuery()} AS objectiveValues
            , ${getSubjectiveValuesSubQuery()} AS subjectiveValues
            , tsq.use_yn AS useYn 
            , tsqcm.priority
        FROM    
            tb_survey_question AS tsq
            INNER JOIN tb_survey_question_category_mapping AS tsqcm
                ON tsq.question_seq = tsqcm.question_seq 
                AND tsqcm.cate_cd = :cateCd
        ORDER BY
            tsqcm.priority ASC
            , tsq.question_seq ASC
        """.trimIndent(), SurveyQuestionAttributeEntity::class.java).apply {
            setParameter("cateCd", cateCd)
        }.resultList.let {
            it as List<SurveyQuestionAttribute>
        }
    }
}