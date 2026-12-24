package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbSurveyQuestionCategoryMapping
import com.wemakeprice.review.dao.wmp_review.entity.custom.CategoryItem
import com.wemakeprice.review.dao.wmp_review.entity.custom.CategoryItemEntity
import com.wemakeprice.review.dao.wmp_review.entity.custom.CategoryQuestion
import com.wemakeprice.review.enums.CategoryGroup
import com.wemakeprice.review.enums.UpperYnFlag
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.QueryUtil
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.util.*
import javax.persistence.EntityManager
import javax.persistence.PersistenceContext
import javax.persistence.QueryHint

@Repository
interface TbSurveyQuestionCategoryMappingRepository : JpaRepository<TbSurveyQuestionCategoryMapping, Long>,
                                                      TbSurveyQuestionCategoryMappingRepositoryCustom {
    fun findByCateCd(cateCd: Long): List<TbSurveyQuestionCategoryMapping>

    @org.springframework.data.jpa.repository.Query("""
        SELECT
           deduplicated.*,
           IFNULL((SELECT lcate_nm FROM tb_view_category_large t  WHERE t.lcate_cd = deduplicated.lcate_cd ), '') AS lcateNm,
           IFNULL((SELECT mcate_nm FROM tb_view_category_middle t WHERE t.mcate_cd = deduplicated.mcate_cd ), '') AS mcateNm,
           IFNULL((SELECT scate_nm FROM tb_view_category_small t  WHERE t.scate_cd = deduplicated.scate_cd ), '') AS scateNm,
           IFNULL((SELECT dcate_nm FROM tb_view_category_divide t WHERE t.dcate_cd = deduplicated.dcate_cd ), '') AS dcateNm
        FROM
           (
              SELECT
                 cate_cd AS cateCd,
                 managedNameProduct1,
                 managedNameProduct2,
                 managedNameProduct3,
                 managedNameProduct4,
                 managedNameProduct5,
                 managedNameCustomer1,
                 managedNameCustomer2,
                 managedNameCustomer3,
                 managedNameCustomer4,
                 managedNameCustomer5,
                 COALESCE(lcate_cd, lcate_cd_m, lcate_cd_s, lcate_cd_d, '') AS lcate_cd,
                 COALESCE(mcate_cd, mcate_cd_s, mcate_cd_d, '') AS mcate_cd,
                 COALESCE(scate_cd, scate_cd_d, '') AS scate_cd,
                 COALESCE(dcate_cd, '') AS dcate_cd,
                 COALESCE(use_yn, use_yn_m, use_yn_s, use_yn_d, '') AS useYn,
                 COALESCE(disp_yn, disp_yn_m, disp_yn_s, disp_yn_d, '') AS dispYn
              FROM
                 (
                    SELECT
                       basic.*,
                       l.lcate_cd, l.lcate_nm,
                       m.lcate_cd AS lcate_cd_m, m.mcate_cd, m.mcate_nm,
                       s.lcate_cd AS lcate_cd_s, s.mcate_cd AS mcate_cd_s, s.scate_cd, s.scate_nm,
                       d.lcate_cd AS lcate_cd_d, d.mcate_cd AS mcate_cd_d, d.scate_cd AS scate_cd_d, d.dcate_cd, d.dcate_nm,
                       l.use_yn, l.disp_yn,
                       m.use_yn AS use_yn_m, m.disp_yn AS disp_yn_m,
                       s.use_yn AS use_yn_s, s.disp_yn AS disp_yn_s,
                       d.use_yn AS use_yn_d, d.disp_yn AS disp_yn_d
                    FROM
                       (
                          SELECT
                             cate_cd,
                             MAX(IF(type_cd_num = 'PRODUCT_1', managed_name, '')) AS managedNameProduct1,
                             MAX(IF(type_cd_num = 'PRODUCT_2', managed_name, '')) AS managedNameProduct2,
                             MAX(IF(type_cd_num = 'PRODUCT_3', managed_name, '')) AS managedNameProduct3,
                             MAX(IF(type_cd_num = 'PRODUCT_4', managed_name, '')) AS managedNameProduct4,
                             MAX(IF(type_cd_num = 'PRODUCT_5', managed_name, '')) AS managedNameProduct5,
                             MAX(IF(type_cd_num = 'CUSTOMER_1', managed_name, '')) AS managedNameCustomer1,
                             MAX(IF(type_cd_num = 'CUSTOMER_2', managed_name, '')) AS managedNameCustomer2,
                             MAX(IF(type_cd_num = 'CUSTOMER_3', managed_name, '')) AS managedNameCustomer3,
                             MAX(IF(type_cd_num = 'CUSTOMER_4', managed_name, '')) AS managedNameCustomer4,
                             MAX(IF(type_cd_num = 'CUSTOMER_5', managed_name, '')) AS managedNameCustomer5 
                          FROM
                             (
                                SELECT
                                   group_num.*,
                                   CONCAT(type_cd, '_', rownum) AS type_cd_num 
                                FROM
                                   (
                                      SELECT
                                         basic.*,
                                         CASE
                                            WHEN @grp = CONCAT(cate_cd, type_cd) THEN @rownumn \:= @rownum + 1 
                                            ELSE @rownum \:= 1 
                                         END AS rownum, 
                                         ( @grp \:= CONCAT(cate_cd, type_cd) ) AS dum 
                                      FROM
                                         (
                                            SELECT
                                               cm.cate_cd,
                                               cm.question_seq,
                                               cm.priority,
                                               q.name,
                                               q.managed_name,
                                               q.type_cd 
                                            FROM
                                               tb_survey_question_category_mapping cm 
                                               INNER JOIN tb_survey_question q 
                                                  ON cm.question_seq = q.question_seq AND q.use_yn = '${YnFlag.Const.Y}' 
                                            ORDER BY
                                               cm.cate_cd, q.type_cd DESC, cm.priority 
                                         ) basic 
                                         INNER JOIN ( SELECT @rownum \:= 0, @grp \:= '' ) r 
                                   ) group_num 
                             ) pivot 
                          GROUP BY cate_cd 
                       ) basic 
                       LEFT OUTER JOIN tb_view_category_large l 
                          ON basic.cate_cd = l.lcate_cd
                       LEFT OUTER JOIN tb_view_category_middle m 
                          ON basic.cate_cd = m.mcate_cd
                       LEFT OUTER JOIN tb_view_category_small s 
                          ON basic.cate_cd = s.scate_cd
                       LEFT OUTER JOIN tb_view_category_divide d 
                          ON basic.cate_cd = d.dcate_cd
                 ) redundant 
           ) deduplicated
           ORDER BY cateCd
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "${QueryUtil.Constants.hintPrefix} TbSurveyQuestionCategoryMappingRepository.findCategoryQuestion")])
    fun findCategoryQuestion(): List<CategoryQuestion>
}

interface TbSurveyQuestionCategoryMappingRepositoryCustom {
    fun findCategoryItemByCategoryGroup(categoryGroup: CategoryGroup, cateCd: Long): List<CategoryItem>
}

@Repository
class TbSurveyQuestionCategoryMappingRepositoryCustomImpl : TbSurveyQuestionCategoryMappingRepositoryCustom,
                                                            CustomRepositoryBase() {

    @PersistenceContext
    private lateinit var entityManager: EntityManager

    @Suppress("UNCHECKED_CAST")
    @Transactional
    override fun findCategoryItemByCategoryGroup(categoryGroup: CategoryGroup,
                                                 cateCd: Long
    ): List<CategoryItem> {

        CategoryGroupQuery(categoryGroup, cateCd).create().getQueryParam().also { qp ->
            return entityManager.createNativeQuery("""
                ${queryId(::findCategoryItemByCategoryGroup.name)} 
                ${qp.query}
            """.trimIndent(), CategoryItemEntity::class.java).apply {
                qp.param.forEach { param ->
                    setParameter(param.key, param.value)
                }
            }.resultList.let {
                it as List<CategoryItem>
            }
        }
    }

    data class QueryParam(
            val query: StringJoiner = StringJoiner(""),
            val param: MutableMap<String, Any> = mutableMapOf()
    )

    interface QueryCreator {
        val categoryGroup: CategoryGroup

        fun getQueryParam(): QueryParam
        fun create(): QueryCreator
    }

    data class CategoryGroupQuery(
            override val categoryGroup: CategoryGroup,
            val cateCd: Long
    ) : QueryCreator {
        private val qp: QueryParam = QueryParam()

        override fun getQueryParam(): QueryParam {
            return qp
        }

        override fun create(): CategoryGroupQuery {
            qp.query.add("""
        SELECT
            ctgr.lcate_cd AS lcateCd
            , ctgr.mcate_cd AS mcateCd
            """)

            qp.query.add(
                    if (categoryGroup.ordinal >= CategoryGroup.M_CATE.ordinal) {
                        ", ctgr.scate_cd AS scateCd"
                    } else {
                        ", NULL AS scateCd"
                    })

            qp.query.add(
                    if (categoryGroup.ordinal >= CategoryGroup.S_CATE.ordinal) {
                        ", ctgr.dcate_cd AS dcateCd"
                    } else {
                        ", NULL AS dcateCd"
                    })

            qp.query.add("""
            , ctgr.cate_nm AS cateNm
            , NOT EXISTS (
                SELECT
                    tsqcm.mapping_seq
                FROM
                    tb_survey_question_category_mapping AS tsqcm
                WHERE
                    tsqcm.cate_cd =
            """)

            qp.query.add(
                    when (categoryGroup) {
                        CategoryGroup.M_CATE -> {
                            "ctgr.scate_cd"
                        }
                        CategoryGroup.S_CATE,
                        CategoryGroup.D_CATE -> {
                            "ctgr.dcate_cd"
                        }
                        else                 -> {
                            "ctgr.mcate_cd"
                        }
                    })

            qp.query.add("""
            ) AS hasSameQuestion
        FROM (
            SELECT 
                tvcl.lcate_cd 
                , tvcm.mcate_cd 
            """)

            qp.query.add(
                    if (categoryGroup.ordinal >= CategoryGroup.M_CATE.ordinal) {
                        ", tvcs.scate_cd"
                    } else {
                        ""
                    })

            qp.query.add(
                    if (categoryGroup.ordinal >= CategoryGroup.S_CATE.ordinal) {
                        ", tvcd.dcate_cd"
                    } else {
                        ""
                    })

            qp.query.add("""
                , CONCAT(
                    tvcl.lcate_nm
                    , ' > '
                    , tvcm.mcate_nm
            """)

            qp.query.add(
                    if (categoryGroup.ordinal >= CategoryGroup.M_CATE.ordinal) {
                        """
                    , ' > '
                    , tvcs.scate_nm                            
                        """
                    } else {
                        ""
                    })

            qp.query.add(
                    if (categoryGroup.ordinal >= CategoryGroup.S_CATE.ordinal) {
                        """
                    , ' > '
                    , tvcd.dcate_nm
                        """
                    } else {
                        ""
                    })

            qp.query.add("""
                ) AS cate_nm
            """)

            qp.query.add("""
            FROM
                tb_view_category_large AS tvcl
                INNER JOIN tb_view_category_middle AS tvcm
                    ON tvcl.lcate_cd = tvcm.lcate_cd 
                    AND tvcm.use_yn = '${UpperYnFlag.Const.Y}'
                    AND tvcm.disp_yn = '${UpperYnFlag.Const.Y}'
            """)

            if (categoryGroup.ordinal >= CategoryGroup.M_CATE.ordinal) {
                qp.query.add("""
                INNER JOIN tb_view_category_small AS tvcs
                    ON tvcm.mcate_cd = tvcs.mcate_cd 
                    AND tvcs.use_yn = '${UpperYnFlag.Const.Y}'
                    AND tvcs.disp_yn = '${UpperYnFlag.Const.Y}'
                """)

                if (categoryGroup.ordinal == CategoryGroup.M_CATE.ordinal) {
                    qp.query.add("""
                    AND tvcs.mcate_cd = :mcateCd
                    """)
                    qp.param["mcateCd"] = cateCd
                }
            }

            if (categoryGroup.ordinal >= CategoryGroup.S_CATE.ordinal) {
                qp.query.add("""
                INNER JOIN tb_view_category_divide AS tvcd
                    ON tvcs.scate_cd = tvcd.scate_cd 
                    AND tvcd.use_yn = '${UpperYnFlag.Const.Y}'
                    AND tvcd.disp_yn = '${UpperYnFlag.Const.Y}'
                """)

                if (categoryGroup.ordinal == CategoryGroup.S_CATE.ordinal) {
                    qp.query.add("""
                    AND tvcs.scate_cd = :scateCd
                    """)
                    qp.param["scateCd"] = cateCd
                }

                if (categoryGroup.ordinal == CategoryGroup.D_CATE.ordinal) {
                    qp.query.add("""
                    AND tvcd.dcate_cd = :dcateCd
                    """)
                    qp.param["dcateCd"] = cateCd
                }
            }

            qp.query.add("""
            WHERE
                tvcl.use_yn = '${UpperYnFlag.Const.Y}'
                AND tvcl.disp_yn = '${UpperYnFlag.Const.Y}'
            """)

            if (categoryGroup == CategoryGroup.L_CATE) {
                qp.query.add("""
                AND tvcl.lcate_cd = :lcateCd
                """)
                qp.param["lcateCd"] = cateCd
            }

            qp.query.add("""
        ) AS ctgr
            """)

            when (categoryGroup) {
                CategoryGroup.L_CATE -> {
                    DifferentQuestionQuery(CategoryGroup.S_CATE, cateCd, null)
                            .create()
                            .getQueryParam().run {
                                query.toString().let {
                                    if (it.isNotEmpty()) {
                                        qp.query.add("""
        UNION ALL
                                        """)
                                        qp.query.add(it)
                                    }
                                }
                            }

                    DifferentQuestionQuery(CategoryGroup.D_CATE, cateCd, null)
                            .create()
                            .getQueryParam().run {
                                query.toString().let {
                                    if (it.isNotEmpty()) {
                                        qp.query.add("""
        UNION ALL
                                        """)
                                        qp.query.add(it)
                                    }
                                }
                            }
                }
                CategoryGroup.M_CATE -> {
                    DifferentQuestionQuery(CategoryGroup.D_CATE, null, cateCd)
                            .create()
                            .getQueryParam().run {
                                query.toString().let {
                                    if (it.isNotEmpty()) {
                                        qp.query.add("""
        UNION ALL
                                        """)
                                        qp.query.add(it)
                                    }
                                }
                            }
                }
                else                 -> {
                    //
                }
            }

            return this
        }
    }

    data class DifferentQuestionQuery(
            override val categoryGroup: CategoryGroup,
            val lcateCd: Long?,
            val mcateCd: Long?
    ) : QueryCreator {
        private val qp: QueryParam = QueryParam()

        override fun getQueryParam(): QueryParam {
            return qp
        }

        override fun create(): DifferentQuestionQuery {
            qp.query.add("""
        SELECT
            ctgr.lcate_cd AS lcateCd
            , ctgr.mcate_cd AS mcateCd
            """)

            qp.query.add(
                    if (categoryGroup.ordinal >= CategoryGroup.S_CATE.ordinal) {
                        ", ctgr.scate_cd AS scateCd"
                    } else {
                        ", NULL AS scateCd"
                    })

            qp.query.add(
                    if (categoryGroup.ordinal >= CategoryGroup.D_CATE.ordinal) {
                        ", ctgr.dcate_cd AS dcateCd"
                    } else {
                        ", NULL AS dcateCd"
                    })

            qp.query.add("""
            , ctgr.cate_nm AS cateNm
            , 0 AS hasSameQuestion
        FROM (
            SELECT 
                tvcl.lcate_cd 
                , tvcm.mcate_cd 
            """)

            qp.query.add(
                    if (categoryGroup.ordinal >= CategoryGroup.S_CATE.ordinal) {
                        ", tvcs.scate_cd"
                    } else {
                        ""
                    })

            qp.query.add(
                    if (categoryGroup.ordinal >= CategoryGroup.D_CATE.ordinal) {
                        ", tvcd.dcate_cd"
                    } else {
                        ""
                    })

            qp.query.add("""
                , CONCAT(
                    tvcl.lcate_nm
                    , ' > '
                    , tvcm.mcate_nm
            """)

            qp.query.add(
                    if (categoryGroup.ordinal >= CategoryGroup.S_CATE.ordinal) {
                        """
                    , ' > '
                    , tvcs.scate_nm
                        """
                    } else {
                        ""
                    })

            qp.query.add(
                    if (categoryGroup.ordinal >= CategoryGroup.D_CATE.ordinal) {
                        """
                    , ' > '
                    , tvcd.dcate_nm
                        """
                    } else {
                        ""
                    })

            qp.query.add("""
                ) AS cate_nm
            FROM
                tb_view_category_large AS tvcl
                INNER JOIN tb_view_category_middle AS tvcm
                    ON tvcl.lcate_cd = tvcm.lcate_cd 
                    AND tvcm.use_yn = '${UpperYnFlag.Const.Y}'
                    AND tvcm.disp_yn = '${UpperYnFlag.Const.Y}'
            """)

            qp.query.add(
                    if (categoryGroup.ordinal >= CategoryGroup.S_CATE.ordinal) {
                        """
                INNER JOIN tb_view_category_small AS tvcs
                    ON tvcm.mcate_cd = tvcs.mcate_cd 
                    AND tvcs.use_yn = '${UpperYnFlag.Const.Y}'
                    AND tvcs.disp_yn = '${UpperYnFlag.Const.Y}'
                        """
                    } else {
                        ""
                    })

            qp.query.add(
                    if (categoryGroup.ordinal >= CategoryGroup.D_CATE.ordinal) {
                        """
                INNER JOIN tb_view_category_divide AS tvcd
                    ON tvcs.scate_cd = tvcd.scate_cd 
                    AND tvcd.use_yn = '${UpperYnFlag.Const.Y}'
                    AND tvcd.disp_yn = '${UpperYnFlag.Const.Y}'
                        """
                    } else {
                        ""
                    })

            qp.query.add("""
            WHERE
                tvcl.use_yn = '${UpperYnFlag.Const.Y}'
                AND tvcl.disp_yn = '${UpperYnFlag.Const.Y}'
            """)

            lcateCd?.let {
                qp.query.add("AND tvcl.lcate_cd = :lcateCd")
                qp.param["lcateCd"] = it
            } ?: mcateCd?.let {
                qp.query.add("AND tvcs.mcate_cd = :mcateCd")
                qp.param["mcateCd"] = it
            }

            qp.query.add("""
        ) AS ctgr
            INNER JOIN tb_survey_question_category_mapping AS tsqcm
                ON tsqcm.cate_cd = 
            """)

            qp.query.add(
                    when (categoryGroup) {
                        CategoryGroup.S_CATE -> {
                            "ctgr.scate_cd"
                        }
                        CategoryGroup.D_CATE -> {
                            "ctgr.dcate_cd"
                        }
                        else                 -> {
                            "-1" // inner join 이 안되도록
                        }
                    })

            qp.query.add(
                    """
        GROUP BY
            tsqcm.cate_cd
                    """
            )
            return this
        }
    }
}