package com.wemakeprice.review.api.admin.survey

import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestion
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestionAttrObjective
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestionAttrSubjective
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestionCategoryMapping
import com.wemakeprice.review.DefaultObjectCreator.getTbViewCategoryDivide
import com.wemakeprice.review.DefaultObjectCreator.getTbViewCategoryLarge
import com.wemakeprice.review.DefaultObjectCreator.getTbViewCategoryMiddle
import com.wemakeprice.review.DefaultObjectCreator.getTbViewCategorySmall
import com.wemakeprice.review.dao.wmp_review.entity.TbSurveyQuestionAttrObjective
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.SurveyInputType
import com.wemakeprice.review.enums.SurveyType
import com.wemakeprice.review.enums.YnFlag
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

@Component
class AdminSurveyTestData {

    @Autowired
    private lateinit var tbSurveyQuestionRepository: TbSurveyQuestionRepository

    @Autowired
    private lateinit var tbSurveyQuestionHistoryRepository: TbSurveyQuestionHistoryRepository

    @Autowired
    private lateinit var tbSurveyQuestionAttrObjectiveRepository: TbSurveyQuestionAttrObjectiveRepository

    @Autowired
    private lateinit var tbSurveyQuestionAttrSubjectiveRepository: TbSurveyQuestionAttrSubjectiveRepository

    @Autowired
    private lateinit var tbSurveyQuestionCategoryMappingRepository: TbSurveyQuestionCategoryMappingRepository

    @Autowired
    private lateinit var tbSurveyQuestionCategoryMappingHistoryRepository: TbSurveyQuestionCategoryMappingHistoryRepository

    @Autowired
    private lateinit var tbViewCategoryLargeRepository: TbViewCategoryLargeRepository

    @Autowired
    private lateinit var tbViewCategoryMiddleRepository: TbViewCategoryMiddleRepository

    @Autowired
    private lateinit var tbViewCategorySmallRepository: TbViewCategorySmallRepository

    @Autowired
    private lateinit var tbViewCategoryDivideRepository: TbViewCategoryDivideRepository

    fun cleanUp() {
        tbSurveyQuestionRepository.deleteAllInBatch()
        tbSurveyQuestionHistoryRepository.deleteAllInBatch()
        tbSurveyQuestionAttrObjectiveRepository.deleteAllInBatch()
        tbSurveyQuestionAttrSubjectiveRepository.deleteAllInBatch()
        tbSurveyQuestionCategoryMappingRepository.deleteAllInBatch()
        tbSurveyQuestionCategoryMappingHistoryRepository.deleteAllInBatch()
        tbViewCategoryLargeRepository.deleteAllInBatch()
        tbViewCategoryMiddleRepository.deleteAllInBatch()
        tbViewCategorySmallRepository.deleteAllInBatch()
        tbViewCategoryDivideRepository.deleteAllInBatch()
    }

    data class QuestionSeeding(
            val name: String,
            val managedName: String,
            val surveyType: SurveyType,
            val surveyInputType: SurveyInputType,
            val objectiveValues: String?,
            val subjectiveValues: String?
    )

    fun dataSetup() {
        categoryDataSetup()
        surveyQuestionDataSetup()
    }

    fun surveyQuestionDataSetup() {
        listOf(
                QuestionSeeding(
                        name = "착용감",
                        managedName = "스키니_착용감",
                        surveyType = SurveyType.CUSTOMER,
                        surveyInputType = SurveyInputType.OBJECTIVE,
                        objectiveValues = "아주 좋아요/보통이에요/별로에요",
                        subjectiveValues = null
                ),
                QuestionSeeding(
                        name = "사이즈",
                        managedName = "사이즈_여성의류",
                        surveyType = SurveyType.CUSTOMER,
                        surveyInputType = SurveyInputType.OBJECTIVE,
                        objectiveValues = "44/55/66/77/88/99~",
                        subjectiveValues = null
                ),
                QuestionSeeding(
                        name = "사이즈",
                        managedName = "사이즈_남성의류",
                        surveyType = SurveyType.CUSTOMER,
                        surveyInputType = SurveyInputType.OBJECTIVE,
                        objectiveValues = "S/M/L/XL/XXL/XXL~",
                        subjectiveValues = null
                ),
                QuestionSeeding(
                        name = "사이즈",
                        managedName = "사이즈_신발",
                        surveyType = SurveyType.CUSTOMER,
                        surveyInputType = SurveyInputType.OBJECTIVE,
                        objectiveValues = "220/230/240/250/260/270~",
                        subjectiveValues = null
                ),
                QuestionSeeding(
                        name = "키",
                        managedName = "키",
                        surveyType = SurveyType.CUSTOMER,
                        surveyInputType = SurveyInputType.SUBJECTIVE,
                        objectiveValues = "",
                        subjectiveValues = "100/300/cm"
                ),
                QuestionSeeding(
                        name = "사이즈",
                        managedName = "사이즈",
                        surveyType = SurveyType.PRODUCT,
                        surveyInputType = SurveyInputType.OBJECTIVE,
                        objectiveValues = "예상보다 커요/정사이즈예요/예상보다 작아요",
                        subjectiveValues = null
                ),
                QuestionSeeding(
                        name = "색상",
                        managedName = "색상",
                        surveyType = SurveyType.PRODUCT,
                        surveyInputType = SurveyInputType.OBJECTIVE,
                        objectiveValues = "화면보다 밝아요/화면과 같아요/화면보다 어두워요",
                        subjectiveValues = null
                ),
                QuestionSeeding(
                        name = "편리성",
                        managedName = "편리성",
                        surveyType = SurveyType.PRODUCT,
                        surveyInputType = SurveyInputType.OBJECTIVE,
                        objectiveValues = "사용하기 편리해요/보통이에요/사용하기 불편해요",
                        subjectiveValues = null
                ),
                QuestionSeeding(
                        name = "시설",
                        managedName = "시설",
                        surveyType = SurveyType.PRODUCT,
                        surveyInputType = SurveyInputType.RATING,
                        objectiveValues = null,
                        subjectiveValues = null
                )
        ).forEach {
            getTbSurveyQuestion.apply {
                name = it.name
                managedName = it.managedName
                typeCd = it.surveyType.code
                inputTypeCd = it.surveyInputType.code
                useYn = YnFlag.Const.Y
            }.also { tbSurveyQuestion ->
                tbSurveyQuestionRepository.save(tbSurveyQuestion)

                it.objectiveValues?.let { objectiveValues ->
                    mutableListOf<TbSurveyQuestionAttrObjective>().apply {
                        objectiveValues.split("/").forEach { value ->
                            add(getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = tbSurveyQuestion.questionSeq!!
                                itemValue = value
                            })
                        }
                    }.also {
                        tbSurveyQuestionAttrObjectiveRepository.saveAll(it)
                    }
                }

                it.subjectiveValues?.let { subjectiveValues ->
                    getTbSurveyQuestionAttrSubjective.apply {
                        questionSeq = tbSurveyQuestion.questionSeq!!

                        subjectiveValues.split("/").forEachIndexed { idx, value ->
                            when (idx) {
                                0    -> validRangeStart = value.toLong()
                                1    -> validRangeEnd = value.toLong()
                                2    -> itemUnit = value
                                else -> throw Exception("invalid subjectiveValues")
                            }
                        }
                    }.also {
                        tbSurveyQuestionAttrSubjectiveRepository.save(it)
                    }
                }
            }
        }

        tbSurveyQuestionRepository.findByManagedName("사이즈_여성의류")?.let { tsq ->
            tbSurveyQuestionCategoryMappingRepository.save(getTbSurveyQuestionCategoryMapping.apply {
                cateCd = 1100024L
                questionSeq = tsq.questionSeq!!
                priority = 3
            })
        }

        tbSurveyQuestionRepository.findByManagedName("사이즈_남성의류")?.let { tsq ->
            tbSurveyQuestionCategoryMappingRepository.save(getTbSurveyQuestionCategoryMapping.apply {
                cateCd = 1100049L
                questionSeq = tsq.questionSeq!!
                priority = 1
            })
        }

        tbSurveyQuestionRepository.findByManagedName("사이즈")?.let { tsq ->
            tbSurveyQuestionCategoryMappingRepository.save(getTbSurveyQuestionCategoryMapping.apply {
                cateCd = 1100024L
                questionSeq = tsq.questionSeq!!
                priority = 2
            })
        }

        tbSurveyQuestionRepository.findByManagedName("색상")?.let { tsq ->
            tbSurveyQuestionCategoryMappingRepository.save(getTbSurveyQuestionCategoryMapping.apply {
                cateCd = 1100024L
                questionSeq = tsq.questionSeq!!
                priority = 1
            })
        }

        tbSurveyQuestionRepository.findByManagedName("편리성")?.let { tsq ->
            tbSurveyQuestionCategoryMappingRepository.save(getTbSurveyQuestionCategoryMapping.apply {
                cateCd = 2100400L
                questionSeq = tsq.questionSeq!!
                priority = 1
            })
        }

        tbSurveyQuestionRepository.findByManagedName("스키니_착용감")?.let { tsq ->
            tbSurveyQuestionCategoryMappingRepository.save(getTbSurveyQuestionCategoryMapping.apply {
                cateCd = 3101950L
                questionSeq = tsq.questionSeq!!
                priority = 1
            })
        }

        tbSurveyQuestionRepository.findByManagedName("시설")?.let { tsq ->
            tbSurveyQuestionCategoryMappingRepository.save(getTbSurveyQuestionCategoryMapping.apply {
                cateCd = 4104850L
                questionSeq = tsq.questionSeq!!
                priority = 1
            })
        }
    }

    fun categoryDataSetup() {
        tbViewCategoryLargeRepository.save(getTbViewCategoryLarge)

        tbViewCategoryMiddleRepository.saveAll(listOf(
                getTbViewCategoryMiddle.apply {
                    mcateCd = 2100399
                    lcateCd = 1100024
                    mcateNm = "정장/세트"
                    priority = 11
                },
                getTbViewCategoryMiddle.apply {
                    mcateCd = 2100400
                    lcateCd = 1100024
                    mcateNm = "청바지"
                    priority = 4
                },
                getTbViewCategoryMiddle.apply {
                    mcateCd = 2100401
                    lcateCd = 1100024
                    mcateNm = "티셔츠/맨투맨/후드"
                    priority = 2
                },
                getTbViewCategoryMiddle.apply {
                    mcateCd = 2100402
                    lcateCd = 1100024
                    mcateNm = "패딩/점퍼/야상"
                    priority = 10
                }
        ))

        tbViewCategorySmallRepository.saveAll(listOf(
                getTbViewCategorySmall.apply {
                    scateCd = 3101949
                    lcateCd = 1100024
                    mcateCd = 2100400
                    scateNm = "스키니/슬림핏"
                    priority = 2
                },
                getTbViewCategorySmall.apply {
                    scateCd = 3101950
                    lcateCd = 1100024
                    mcateCd = 2100400
                    scateNm = "일자핏"
                    priority = 1
                },
                getTbViewCategorySmall.apply {
                    scateCd = 3101951
                    lcateCd = 1100024
                    mcateCd = 2100400
                    scateNm = "청 반바지"
                    priority = 4
                }
        ))

        tbViewCategoryDivideRepository.saveAll(listOf(
                getTbViewCategoryDivide.apply {
                    dcateCd = 4104848
                    lcateCd = 1100024
                    mcateCd = 2100400
                    scateCd = 3101950
                    dcateNm = "9부/긴청바지"
                    priority = 36
                },
                getTbViewCategoryDivide.apply {
                    dcateCd = 4104849
                    lcateCd = 1100024
                    mcateCd = 2100400
                    scateCd = 3101949
                    dcateNm = "스키니진"
                    priority = 36
                },
                getTbViewCategoryDivide.apply {
                    dcateCd = 4104850
                    lcateCd = 1100024
                    mcateCd = 2100400
                    scateCd = 3101950
                    dcateNm = "일자 바지"
                    priority = 36
                },
                getTbViewCategoryDivide.apply {
                    dcateCd = 4104853
                    lcateCd = 1100024
                    mcateCd = 2100400
                    scateCd = 3101950
                    dcateNm = "이외 긴바지"
                    priority = 36
                }
        ))
    }
}