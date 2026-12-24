package com.wemakeprice.review

import com.wemakeprice.review.api.review.dto.ReviewRequest
import com.wemakeprice.review.api.review.dto.ReviewSurveyRequest
import com.wemakeprice.review.api.survey.answer.dto.SurveyAnswerData
import com.wemakeprice.review.api.survey.answer.dto.SurveyAnswerDataForSave
import com.wemakeprice.review.api.user.dto.UserRequest
import com.wemakeprice.review.api.user.v4.dto.MarketingChannelType
import com.wemakeprice.review.common.constants.*
import com.wemakeprice.review.constants.UserStatus
import com.wemakeprice.review.dao.wmp_public.entity.Deal
import com.wemakeprice.review.dao.wmp_public.entity.DealProd
import com.wemakeprice.review.dao.wmp_public.entity.Employee
import com.wemakeprice.review.dao.wmp_public.entity.Prod
import com.wemakeprice.review.dao.wmp_review.entity.*
import com.wemakeprice.review.dto.model.AdminSearchParam
import com.wemakeprice.review.dto.model.ReviewAdminModifyParam
import com.wemakeprice.review.dto.model.front.OptionData
import com.wemakeprice.review.enums.*
import com.wemakeprice.review.lib.toDate
import java.math.BigDecimal
import java.math.BigInteger
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

object DefaultObjectCreator {
    var orderOptNo = 1.toBigInteger()

    val getTbReview
        get() = TbReview(
                reviewSeq = null,
                orderNo = 1111.toBigInteger(),
                prodNo = 10001875.toBigInteger(),
                prodNm = "양말",
                optNo = 403778341.toBigInteger(),
                orderOptNo = orderOptNo++,
                optTitle = "양말 15",
                reviewContent = "당신이 떠나시던 그 날은 그렇게 비가 왔어요",
                reviewMId = 1345895,
                reviewUserId = "hip*********",
                reviewUserName = "박*필",
                companyId = "daiso123",
                companyName = "다이소",
                blindYn = YnFlag.Const.N,
                exposureYn = YnFlag.Const.Y,
                reportCount = 0,
                likeCount = 10,
                helpfulCount = 1,
                unhelpfulCount = 0,
                experienceGroupYn = YnFlag.Const.N,
                score = 10.2F,
                totalSatisfaction = 5,
                orderSatisfaction = 3,
                shipSatisfaction = 2,
                userAgentCd = 1,
                attachCount = 0,
                delYn = YnFlag.Const.N,
                serviceCd = 1,
                regDate = "2019-11-19 18:52:30".toDate(),
                modifyDate = "2019-11-19 18:52:30".toDate(),
                content = null,
                experienceGroupType = ExperienceGroupType.Constants.NONE,
                reviewChannel = ReviewChannel.WMP.name,
                attachVodCount = 0
        )

    val getTbCategory
        get() = TbCategory(
                gcateCd = 1111,
                dispGcateNm = "대대카테고리",
                useYn = UpperYnFlag.Const.Y,
                priority = 1,
                regDt = "2019-11-19 18:52:30".toDate(),
                chgDt = "2019-11-19 18:52:30".toDate()
        )

    val getTbReviewReport
        get() = TbReviewReport(
                reportSeq = null,
                reviewSeq = (-1).toBigInteger(),
                reportMId = -1,
                reportUserName = "테스트 유저",
                reportUserId = "유저아이디",
                reportTypeCd = 101,
                reportContent = "신고내용 : 별로 안좋음",
                domainCd = 100,
                delYn = YnFlag.Const.N,
                regDate = Date(),
                modifyDate = Date()
        )

    val getTbReviewAttachFile
        get() = TbReviewAttachFile(
                attachSeq = null,
                reviewSeq = 0.toBigInteger(),
                sortNo = 0,
                attachUrl = "https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk.jpeg",
                attachSize = 245488,
                attachWidth = 640,
                attachHeight = 358,
                thumbPcUrl = "https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk_pc.jpeg",
                thumbPcSize = 37018,
                thumbPcWidth = 180,
                thumbPcHeight = 180,
                thumbMobileUrl = "https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk_mobile.jpeg",
                thumbMobileSize = 140857,
                thumbMobileWidth = 450,
                thumbMobileHeight = 450,
                delYn = YnFlag.Const.N,
                regDate = "2017-06-28 16:24:28".toDate(),
                modifyDate = "2017-08-30 10:11:38".toDate(),
                attachType = AttachType.IMG.name
        )

    val getTbReviewProdInfo
        get() = TbReviewProdInfo(
                prodNo = 11111.toBigInteger(),
                totalReviewCount = 1,
                photoCount = 30,
                totalPoint = 72,
                orderTotalPoint = 20,
                shipTotalPoint = 52,
                totalScore = 10F,
                vodCount = 0,
                originTotalReviewCount = 1,
                originOrderTotalPoint = 72,
                originPhotoCount = 30,
                originVodCount = 0
        )

    val getTbReviewChannelProdInfo
        get() = TbReviewChannelProdInfo(
                prodNo = 11111.toBigInteger(),
                reviewChannel = ReviewChannel.Constants.WMP,
                totalReviewCount = 1,
                photoCount = 30,
                totalPoint = 72,
                orderTotalPoint = 20,
                shipTotalPoint = 52,
                totalScore = 10F
        )

    val getTbReviewProdInfoInherit
        get() = TbReviewProdInfoInherit(
                prodNo = 12341111.toBigInteger(),
                totalReviewCount = 7,
                regDate = Date(),
                modifyDate = Date()
        )

    val getTbReviewBlindRequest
        get() = TbReviewBlindRequest(
                blindSeq = null,
                reviewSeq = 1.toBigInteger(),
                requestCompanyId = "reqComId",
                requestCompanyNm = "reqComNm",
                empNo = "1111",
                empNm = "test user",
                blindReason = "no content",
                approvalYn = "",
                delYn = YnFlag.Const.N,
                regDate = Date(),
                modifyDate = Date()
        )

    val getTbReviewViewStatusHistory
        get() = TbReviewViewStatusHistory(
                viewStatusHistorySeq = 1.toBigInteger(),
                reviewSeq = 82.toBigInteger(),
                viewStatusCd = 102101,
                actionCd = 103100,
                reasonContent = "5회 신고 블라인드",
                empNo = "",
                empNm = "",
                empEmail = "",
                viewStatusUpdateDate = "2017-07-11 18:27:16".toDate(),
                delYn = YnFlag.Const.N,
                regDate = "2017-07-11 18:27:16".toDate(),
                modifyDate = "2017-07-11 18:27:16".toDate()
        )

    val getTbUser
        get() = TbUser(
                mId = 11936338,
                nickname = "테스터",
                profileImageUri = "https://internal.example.com/profile/test.jpg",
                feedbackScore = 10F,
                reviewScore = 5F,
                totalScore = 100F,
                helpfulCount = 1,
                reviewCount = 1,
                exposeNameYn = YnFlag.Const.Y,
                useNicknameYn = YnFlag.Const.Y,
                chgDt = "2019-11-19 18:52:30".toDate(),
                profileAccessibleYn = YnFlag.Const.Y
        )

    val getTbUserRanking
        get() = TbUserRanking(
                rankingDate = LocalDate.now().toDate(),
                chgDt = Date()
        )

    val getTbUserRankingDaily
        get() = TbUserRankingDaily(
                rankingDate = LocalDate.now().toDate(),
                mId = 73742548,
                ranking = 1,
                regDt = Date(),
                chgDt = Date()
        )

    val getDeal
        get() = Deal(
                dealNo = 1.toBigInteger(),
                dealNm = "딜1번_변경_TTL테스트322",
                dcateCd = 4002305,
                partnerId = "kimgihoon201",
                dispStartDt = "2018-01-01 10:00:00".toDate(),
                dispEndDt = "2019-12-31 00:00:00".toDate(),
                dispYn = YnFlag.Const.Y,
                chgDt = "2019-07-24 08:10:01".toDate()
        )

    val getProd
        get() = Prod(
                prodNo = 1.toBigInteger(),
                prodNm = "상품1",
                mallType = "NOR",
                dcateCd = 4100000,
                partnerId = "ydjang",
                prodStatus = "A",
                saleStatus = "A",
                saleStartDt = "2020-03-31 00:00:00".toDate(),
                saleEndDt = LocalDate.now().plusDays(1).toDate(),
                mdEmpNo = "2011040424",
                adultLimitYn = YnFlag.Const.N.toUpperCase(),
                chgDt = "2020-03-31 00:00:00".toDate(),
                commissionType = "FR",
                commissionRate = BigDecimal.valueOf(6.6),
                commissionPrice = null,
                transType = "C",
                brandNo = null,
                salePrice = 2000,
                dispYn = YnFlag.Const.Y.toUpperCase()
        )

    val getOptionData
        get() = OptionData().apply {
            companyId = "new_partner"
            companyName = ""
            mainName = "상품명"
            mId = 1111
            optNo = 123456
            optTitle = "1 | 2 | 테스트 t옵션 1 : 3 | 테스트 t옵션 2 : 4"
            prodNo = 11111
            optSelUseYn = ""
            optTxtUseYn = ""
        }

    val getAdminSearchParam
        get() = AdminSearchParam().apply {
            empNo = ""
            empNm = ""
            startDate = "20160101"
            endDate = "20160201"
            userAgent = 0
            viewStatus = 0
            reportType = 0
            reportStatus = "ALL"
            blindRequestStatus = "ALL"
            reviewMId = 0L
            searchKey = 0
            searchValue = ""
            searchDateType = 1
            page = 1
            limit = 10
            startLimit = 0
            excel = 0
            topicName = "토픽1"
        }

    val getReviewAdminModifyParam
        get() = ReviewAdminModifyParam().also {
            it.empNo = "1111"
            it.empNm = "test user"
            it.empEmail = "test@example.com"
            it.blindSeq = null
            it.reviewSeq = null
            it.blindRequestApprovalReason = "test"
            it.blindRequestApprovalYn = ""
            it.viewStatusCd = 0
            it.viewStatusReason = "test"
        }

    val getTbReviewHelpful
        get() = TbReviewHelpful(
                mId = 1L,
                reviewSeq = 2.toBigInteger(),
                helpfulYn = null,
                regDt = "2020-01-02 01:01:01".toDate(),
                chgDt = "2020-01-02 01:01:01".toDate()
        )

    val getDealProd
        get() = DealProd(
                dealNo = 1234567890.toBigInteger(),
                prodNo = 10001875.toBigInteger(),
                priority = "1",
                mainYn = YnFlag.Const.Y.toUpperCase(),
                useYn = YnFlag.Const.Y.toUpperCase(),
                chgDt = "2020-01-02 01:01:01".toDate()
        )

    val getTbViewBasicMemberInfo
        get() = TbViewBasicMemberInfo(
                mId = 73742548,
                userId = "morpheus",
                userName = "유일호",
                userStatus = UserStatus.NORMAL,
                email = "",
                regDt = Date(),
                chgDt = Date()
        )

    val getTbViewBasicMemberExtraInfo
        get() = TbViewBasicMemberExtraInfo(
                mId = 1L,
                mobile = "070-8888-9999",
                mailingYn = YnFlag.Const.Y,
                smsYn = YnFlag.Const.Y,
                marketingUsesYn = YnFlag.Const.Y,
                mailingYnUpdateTime = null,
                smsYnUpdateTime = null,
                marketingUsesYnUpdateTime = null,
                regDt = "2019-11-19 18:52:30".toDate(),
                chgDt = "2019-11-19 18:52:30".toDate()
        )

    val getTbViewBasicProdInfo
        get() = TbViewBasicProdInfo(
                prodNo = 10001875.toBigInteger(),
                prodNm = "테스트 상품",
                dcateCd = 0,
                companyId = "회사명",
                brandNo = null,
                prodStatus = ProductStatus.ON_SALE,
                saleStatus = "A",
                salePrice = 1000L,
                saleStartDt = null,
                saleEndDt = LocalDate.now().plusDays(1).toDate(),
                dispYn = YnFlag.Const.Y,
                adultLimitYn = YnFlag.Const.N,
                reviewDisp = ReviewExposeFlag.Expose,
                optionId = 1111L,
                dealId = 1111L,
                specialPriceTypeSeq = null,
                mainImgChgDt = null,
                regDt = Date(),
                chgDt = Date()
        )

    val getTbViewMngRestrictionInfo
        get() = TbViewMngRestrictionInfo(
                restrictionSeq = 1.toBigInteger(),
                restrictionDivision = RestrictionDivision.REVIEW,
                restrictionKind = RestrictionKind.DCATE_CD,
                cateCd = 0,
                useYn = YnFlag.Const.Y,
                prodNo = 10001875.toBigInteger(),
                companyId = "회사명",
                regDt = Date(),
                chgDt = Date()
        )

    val getTbViewOrderShippingInfo
        get() = TbViewOrderShippingInfo(
                orderNo = 190393.toBigInteger(),
                prodNo = 100017825.toBigInteger(),
                prodNm = "[TEST]출고일미정 상품4",
                optNo = 3472981.toBigInteger(),
                sopt1Title = "옵션명",
                sopt1Val = "옵션명은 이것",
                sopt2Title = "",
                sopt2Val = "",
                topt1Title = "",
                topt1Val = "",
                topt2Title = "",
                topt2Val = "",
                optSelUseYn = YnFlag.Const.Y,
                optTxtUseYn = YnFlag.Const.N,
                orderOptNo = 64528.toBigInteger(),
                shippingCode = "D4",
                orderMId = 73742548,
                companyId = "newCompany",
                companyName = "신생회사",
                orderDt = "2020-01-01 00:00:00".toDate(),
                unreceivedReplyYn = YnFlag.Const.Y,
                subscribeOrderYn = YnFlag.Const.N,
                purchaseListDispYn = YnFlag.Const.Y,
                orderOptQty = 1,
                claimOptQty = 0,
                claimInProgressYn = YnFlag.Const.N,
                regDt = "2020-01-02 01:01:01".toDate(),
                chgDt = "2020-01-02 01:01:01".toDate(),
                orderType = OrderType.NORMAL.name
        )

    val getWsinCtlgBuycdtSetProdMapping
        get() = WsinCtlgBuycdtSetProdMapping(
                prodNo = 10001875.toBigInteger(),
                ctlgSeq = 1L,
                buycdtSetSeq = 1L,
                useYn = UpperYnFlag.Const.Y,
                chgDt = Date(),
                exposureUnitType = CatalogExposureUnitType.CATALOG
        )

    val getReviewRequest
        get() = ReviewRequest(
                satisfaction = 5,
                content = "1379 content",
                imageAttachSeqList = listOf(1.toBigInteger(), 2.toBigInteger())
        )

    val getReviewRequestSurveyAnswer
        get() = ReviewSurveyRequest(
                satisfaction = 5,
                content = "1379 content",
                imageAttachSeqList = listOf(),
                surveyAnswers = listOf(SurveyAnswerDataForSave(
                        questionSeq = 1,
                        answer = SurveyAnswerData(
                                chosenObjectiveAttrSeq = 1,
                                inputValue = 1,
                                ratingValue = 1
                        )
                ))
        )

    val getUserRequest
        get() = UserRequest()

    val getTbExperienceGroupPhaseOrderUser
        get() = TbExperienceGroupPhaseOrderUser(
                phaseNo = 1L,
                mId = 1L,
                companyId = "daiso123",
                prodNo = 10002875.toBigInteger(),
                optNo = 403779341.toBigInteger(),
                regDt = Date()
        )

    val getTbSurveyQuestion
        get() = TbSurveyQuestion(
                questionSeq = null,
                name = "사이즈",
                managedName = "사이즈_여성의류",
                typeCd = SurveyType.Constants.CUSTOMER,
                inputTypeCd = SurveyInputType.Constants.OBJECTIVE,
                useYn = YnFlag.Const.Y,
                regEmpNo = "2010100001",
                regDt = "2020-08-07 15:37:16".toDate(),
                chgEmpNo = "2010100001",
                chgDt = "2020-08-07 15:37:16".toDate()
        )

    val getTbSurveyQuestionAttrSubjective
        get() = TbSurveyQuestionAttrSubjective(
                attrSeq = null,
                questionSeq = 1L,
                itemUnit = "cm",
                validRangeStart = 100,
                validRangeEnd = 300,
                regDt = "2020-08-07 15:20:57".toDate(),
                chgDt = "2020-08-07 15:20:57".toDate()
        )

    val getTbSurveyQuestionAttrObjective
        get() = TbSurveyQuestionAttrObjective(
                attrSeq = null,
                questionSeq = 1L,
                itemValue = "44",
                regDt = "2020-08-07 15:37:19".toDate(),
                chgDt = "2020-08-07 15:37:19".toDate()
        )

    val getTbSurveyQuestionCategoryMapping
        get() = TbSurveyQuestionCategoryMapping(
                mappingSeq = null,
                cateCd = 1L,
                questionSeq = 1L,
                priority = 1,
                regEmpNo = "2010100001",
                regDt = "2020-08-07 15:37:16".toDate(),
                chgEmpNo = "2010100001",
                chgDt = "2020-08-07 15:37:16".toDate()
        )

    val getTbViewCategoryDivide
        get() = TbViewCategoryDivide(
                dcateCd = 4104680,
                lcateCd = 1100024,
                mcateCd = 2100151,
                scateCd = 3100835,
                dcateNm = "바람막이/방수자켓",
                priority = 33,
                dispYn = UpperYnFlag.Const.Y,
                useYn = UpperYnFlag.Const.Y,
                regDt = "2020-08-07 15:37:19".toDate(),
                chgDt = "2020-08-07 15:37:19".toDate()
        )

    val getTbReviewSurveyAnswer
        get() = TbReviewSurveyAnswer(
                reviewSeq = 1.toBigInteger(),
                prodNo = 1.toBigInteger(),
                questionSeq = 1L,
                chosenObjectiveAttrSeq = null,
                ratingValue = null,
                inputValue = null,
                regDt = "2020-08-07 15:37:19".toDate(),
                chgDt = "2020-08-07 15:37:19".toDate()
        )

    val getTbReviewSurveyAnswerHistory
        get() = TbReviewSurveyAnswerHistory(
                historyNo = 1L,
                actionCd = HistoryAction.CREATE.code,
                reviewSeq = 1.toBigInteger(),
                questionSeq = 1L,
                inputTypeCd = SurveyInputType.OBJECTIVE.code,
                answerValue = null,
                regDt = "2020-08-07 15:37:19".toDate()
        )

    val getTbReviewSurveyRatingSummaryByProd
        get() = TbReviewSurveyRatingSummaryByProd(
                prodNo = 1.toBigInteger(),
                questionSeq = 1,
                ratingValue = 0,
                totalRatingCount = 0,
                regDt = Date(),
                chgDt = Date()
        )

    val getTbReviewSurveyObjectiveSummaryByProd
        get() = TbReviewSurveyObjectiveSummaryByProd(
                prodNo = 1.toBigInteger(),
                questionSeq = 1L,
                chosenObjectiveAttrSeq = 0,
                totalChosenCount = 0,
                regDt = Date(),
                chgDt = Date()
        )

    val getTbReviewSurveyRatingSummaryByChannelProd
        get() = TbReviewSurveyRatingSummaryByChannelProd(
                prodNo = 1.toBigInteger(),
                reviewChannel = ReviewChannel.WMP.constant,
                questionSeq = 1,
                ratingValue = 0,
                totalRatingCount = 0,
                regDt = Date(),
                chgDt = Date()
        )

    val getTbReviewSurveyObjectiveSummaryByChannelProd
        get() = TbReviewSurveyObjectiveSummaryByChannelProd(
                prodNo = 1.toBigInteger(),
                reviewChannel = ReviewChannel.WMP.constant,
                questionSeq = 1L,
                chosenObjectiveAttrSeq = 0,
                totalChosenCount = 0,
                regDt = Date(),
                chgDt = Date()
        )

    val getTbViewCategorySmall
        get() = TbViewCategorySmall(
                scateCd = 3101949,
                lcateCd = 1100024,
                mcateCd = 2100400,
                scateNm = "스키니/슬림핏",
                priority = 2,
                dispYn = UpperYnFlag.Const.Y,
                useYn = UpperYnFlag.Const.Y,
                regDt = "2019-08-10 02:31:40".toDate(),
                chgDt = "2019-09-05 02:20:00".toDate()
        )

    val getTbViewCategoryMiddle
        get() = TbViewCategoryMiddle(
                mcateCd = 2100400,
                lcateCd = 1100024,
                mcateNm = "청바지",
                priority = 4,
                dispYn = UpperYnFlag.Const.Y,
                useYn = UpperYnFlag.Const.Y,
                regDt = "2019-08-10 02:10:09".toDate(),
                chgDt = "2019-09-05 02:21:41".toDate()
        )

    val getTbViewCategoryLarge
        get() = TbViewCategoryLarge(
                lcateCd = 1100024,
                lcateNm = "여성의류",
                priority = 77,
                dispYn = UpperYnFlag.Const.Y,
                useYn = UpperYnFlag.Const.Y,
                regDt = "2018-02-25 11:26:15".toDate(),
                chgDt = "2020-07-28 11:13:12".toDate()
        )

    val getWishlist
        get() = Wishlist(
                wishNo = BigInteger("1"),
                mId = 73742548,
                linkInfo = BigInteger("10001875"),
                linkType = "PROD",
                platform = "Y",
                useYn = "Y",
                regDt = "2020-01-02 01:01:01".toDate(),
                chgDt = "2020-01-02 01:01:01".toDate()
        )

    val getTbViewCategoryGroupLarge
        get() = TbViewCategoryGroupLarge(
                gcateCd = 1111,
                lcateCd = 1100024,
                priority = 1,
                useYn = YnFlag.Const.Y,
                imgUrl = "",
                imgNm = "",
                imgWidth = 0,
                imgHeight = 0,
                regDt = "2018-02-25 11:26:15".toDate(),
                chgDt = "2020-07-28 11:13:12".toDate()
        )

    val getTbUserBan
        get() = TbUserBan(
                banSeq = null,
                bannedMId = 73742549,
                banMId = 73742548,
                useYn = YnFlag.Const.Y,
                regDate = "2020-01-02 01:01:01".toDate(),
                modifyDate = "2020-01-02 01:01:01".toDate()
        )

    val getTbTopic
        get() = TbTopic(
                topicSeq = null,
                topicName = "토픽1",
                priority = 0,
                dispStartDt = "2022-01-01 01:01:01".toDate(),
                dispEndDt = LocalDate.now().plusDays(1).toDate(),
                useYn = YnFlag.Const.Y,
                regEmpNo = "2020100001",
                regEmpNm = "테스트등록자",
                chgEmpNo = "2020100001",
                chgEmpNm = "테스트수정자",
                regDt = Date(),
                chgDt = Date()
        )

    val getTbTopicReview
        get() = TbTopicReview(
                topicSeq = 0.toBigInteger(),
                reviewSeq = 0.toBigInteger(),
                delYn = "n",
                regDt = Date(),
                chgDt = Date()
        )

    val getTbRecommendUser
        get() = TbRecommendUser(
                recommendSeq = null,
                priority = 1,
                user = getTbUser,
                dispStartDt = LocalDateTime.now().minusDays(1).toDate(),
                dispEndDt = LocalDateTime.now().plusDays(1).toDate(),
                useYn = YnFlag.Const.Y,
                regEmpNo = "2010100001",
                chgEmpNo = "2010100001",
                regEmpNm = "테스트등록자",
                chgEmpNm = "테스트수정자",
                regDt = "2020-08-07 15:37:16".toDate(),
                chgDt = "2020-08-07 15:37:16".toDate()
        )

    val getTbUserFollow
        get() = TbUserFollow(
                mId = 1L,
                mIdFollow = getTbUser.mId,
                latestRead = 0,
                regDt = "2020-08-07 15:37:16".toDate(),
                chgDt = "2020-08-07 15:37:16".toDate()
        )

    val getTbUserRecommendStore
        get() = TbUserRecommendStore(
                recommendSeq = null,
                mId = 1L,
                brandStoreSeq = 1.toBigInteger(),
                partnerId = null,
                priority = 1,
                regDt = "2020-08-07 15:37:16".toDate()
        )

    val getTbUserMarketingChannel
        get() = TbUserMarketingChannel(
                marketingSeq = null,
                mId = 1L,
                type = MarketingChannelType.INSTAGRAM.name,
                url = "bluespinell",
                priority = 1,
                regDt = "2020-08-07 15:37:16".toDate()
        )

    val getTbRecommendReview
        get() = TbRecommendReview(
                recommendSeq = null,
                priority = 1,
                reviewSeq = BigInteger.valueOf(0),
                dispStartDt = LocalDateTime.now().minusDays(1).toDate(),
                dispEndDt = LocalDateTime.now().plusDays(1).toDate(),
                useYn = YnFlag.Const.Y,
                regEmpNo = "2020100001",
                regEmpNm = "테스트등록자",
                chgEmpNo = "2020100001",
                chgEmpNm = "테스트수정자",
                regDt = "2020-08-07 15:37:16".toDate(),
                chgDt = "2020-08-07 15:37:16".toDate()
        )

    val getTbReply
        get() = TbReply(
                replySeq = null,
                reviewSeq = 1.toBigInteger(),
                comment = "댓글",
                helpfulCount = 0,
                delYn = YnFlag.Const.N,
                mId = 1234,
                depth = 0,
                replySeqParent = 1.toBigInteger(),
                blindYn = YnFlag.Const.N,
                reportCount = 0,
                regDt = "2020-08-07 15:37:16".toDate(),
                chgDt = "2020-08-07 15:37:16".toDate()
        )

    val getTbReplyReport
        get() = TbReplyReport(
                reportSeq = null,
                replySeq = 1.toBigInteger(),
                reportMId = 1234,
                reportTypeCd = 101101L,
                delYn = YnFlag.Const.N,
                regDt = "2020-08-07 15:37:16".toDate(),
                chgDt = "2020-08-07 15:37:16".toDate()
        )

    val getEmployee
        get() = Employee(
                empNo = "2010100001",
                empNm = "홍길동",
                email = "test@naver.com",
                positionCd = "10000",
                positionNm = "매니저",
                deptCd = "1004",
                deptNm = "리뷰/쿠폰팀",
                workStatus = "001",
                registDt = Date(),
                updateDt = Date(),
                mId = 2010100001.toLong(),
                joinDt = Date(),
                retireDt = Date()
        )

    val getTbUserReport
        get() = TbUserReport(
                reportSeq = null,
                reportedMId = 10L,
                reportTypeCd = 101100,
                reportContent = "욕설 또는 비방",
                reportMId = 100L,
                delYn = YnFlag.Const.N,
                regDt = "2023-01-01 15:37:16".toDate(),
                chgDt = "2023-01-10 15:37:16".toDate()
        )

    val getTbProdParentMapping
        get() = TbProdParentMapping(
                prodNo = BigInteger.TEN,
                parentProdNo = BigInteger.ONE,
                regDt = Date()
        )
}
