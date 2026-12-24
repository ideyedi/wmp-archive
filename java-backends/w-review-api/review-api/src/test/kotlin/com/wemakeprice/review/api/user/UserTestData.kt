package com.wemakeprice.review.api.user

import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewOrderShippingInfo
import com.wemakeprice.review.dao.wmp_review.entity.TbReviewAttachFile
import com.wemakeprice.review.enums.AttachType
import com.wemakeprice.review.enums.ExperienceGroupType
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.toDate
import java.math.BigInteger
import java.time.LocalDate

object UserTestData {
    val tbUsers = listOf(
            DefaultObjectCreator.getTbUser.apply {
                mId = 73742548
                nickname = "김소니아"
                profileImageUri = "https://internal.example.com/profile/30/202001/15/jhwdopvvqhn0kwf0.jpg"
                helpfulCount = 0
            },
            DefaultObjectCreator.getTbUser.apply {
                mId = 73742549
                nickname = "소니아"
                profileImageUri = "https://internal.example.com/profile/30/202001/15/jhwdopvvqhn0kwf0.jpg"
            }
    )

    val tbUserRankingDailys = listOf(
            DefaultObjectCreator.getTbUserRankingDaily.apply {
                mId = 73742548
                ranking = 104
                regDt = "2020-01-22 01:19:06".toDate()
                chgDt = "2020-01-22 01:19:06".toDate()
            },
            DefaultObjectCreator.getTbUserRankingDaily.apply {
                mId = 73742548
                rankingDate = LocalDate.now().minusDays(1).toDate()
                ranking = 200
                regDt = "2020-01-21 15:26:27".toDate()
                chgDt = "2020-01-21 15:26:27".toDate()
            },
            DefaultObjectCreator.getTbUserRankingDaily.apply {
                mId = 73742549
                rankingDate = LocalDate.now().minusDays(1).toDate()
                ranking = 970
                regDt = "2020-01-21 15:26:27".toDate()
                chgDt = "2020-01-21 15:26:27".toDate()
            }
    )

    val tbReviews = listOf(
            getTbReview.apply {
                reviewSeq = null
                orderNo = 106294635.toBigInteger()
                prodNo = 125855236.toBigInteger()
                prodNm = "천연 리얼 밍크퍼 투톤 카드지갑 동전지갑 명함지갑"
                optNo = 63206421.toBigInteger()
                orderOptNo = 113923558.toBigInteger()
                optTitle = "바이올렛"
                reviewContent = "좋아요\n저렴하게 잘 샀어요"
                content = null
                reviewMId = 73742548
                reviewUserId = "jus****"
                reviewUserName = "김*아"
                companyId = "wmpp23873"
                companyName = "이솔에프앤씨 주식회사"
                blindYn = YnFlag.Const.N
                exposureYn = YnFlag.Const.Y
                reportCount = 0
                likeCount = 0
                helpfulCount = 0
                unhelpfulCount = 0
                score = 0F
                experienceGroupYn = YnFlag.Const.N
                totalSatisfaction = 9
                orderSatisfaction = 5
                shipSatisfaction = 4
                userAgentCd = 3
                attachCount = 0
                delYn = YnFlag.Const.N
                serviceCd = 1
                regDate = "2020-01-15 10:15:02".toDate()
                modifyDate = "2020-01-15 10:15:02".toDate()
                experienceGroupType = ExperienceGroupType.Constants.NONE
            },
            getTbReview.apply {
                reviewSeq = null
                orderNo = 112386351.toBigInteger()
                prodNo = 405137209.toBigInteger()
                prodNm = "1+1 테리파머 7성 호텔 발매트 1장 북유럽 뽀송한 순면 100% 화장실발매트 욕실매트 현관발매트 주방매트 매트 발판 러그"
                optNo = 1042900553.toBigInteger()
                orderOptNo = 120570682.toBigInteger()
                optTitle = "레벨 - 코튼블루 1장 | 레벨 - 라떼 1장"
                reviewContent = "좋은 제품 빠르게 배송해주어 감사합니다."
                content = null
                reviewMId = 73742548
                reviewUserId = "msl******@naver.com"
                reviewUserName = "이*섭"
                companyId = "wmpp15721"
                companyName = "엠비언트라운지"
                blindYn = YnFlag.Const.N
                exposureYn = YnFlag.Const.Y
                reportCount = 0
                likeCount = 0
                helpfulCount = 0
                unhelpfulCount = 0
                score = 0F
                experienceGroupYn = YnFlag.Const.N
                totalSatisfaction = 10
                orderSatisfaction = 5
                shipSatisfaction = 5
                userAgentCd = 3
                attachCount = 0
                delYn = YnFlag.Const.N
                serviceCd = 1
                regDate = "2020-01-15 10:16:00".toDate()
                modifyDate = "2020-01-15 10:16:00".toDate()
                experienceGroupType = ExperienceGroupType.Constants.NONE
            },
            getTbReview.apply {
                reviewSeq = null
                orderNo = 115188393.toBigInteger()
                prodNo = 100364741.toBigInteger()
                prodNm = "예소담특총각김치5kg"
                optNo = 1579078.toBigInteger()
                orderOptNo = 123582663.toBigInteger()
                optTitle = ""
                reviewContent = "배추김치가 맛있어서 같이 구매햇는데 실망이네요~고추장에 버무린거 같아요~색깔도 허옇게 보기에도 맛이 없어보여요~"
                content = null
                reviewMId = 73742548
                reviewUserId = "jcm****@naver.com"
                reviewUserName = "최*숙"
                companyId = "wmpp80084"
                companyName = "농업회사법인(주)예소담"
                blindYn = YnFlag.Const.N
                exposureYn = YnFlag.Const.Y
                reportCount = 0
                likeCount = 0
                helpfulCount = 0
                unhelpfulCount = 0
                score = 0F
                experienceGroupYn = YnFlag.Const.N
                totalSatisfaction = 2
                orderSatisfaction = 1
                shipSatisfaction = 1
                userAgentCd = 2
                attachCount = 0
                delYn = YnFlag.Const.N
                serviceCd = 1
                regDate = "2020-01-15 10:27:08".toDate()
                modifyDate = "2020-01-15 10:27:08".toDate()
                experienceGroupType = ExperienceGroupType.Constants.NONE
            },
            getTbReview.apply {
                reviewSeq = null
                orderNo = 117798817.toBigInteger()
                prodNo = 397769510.toBigInteger()
                prodNm = "[하우스오브지니어스] 스크롤러캔들워머 3종 중 택1(리퍼상품)+전구1개"
                optNo = 1022447307.toBigInteger()
                orderOptNo = 126458605.toBigInteger()
                optTitle = "스크롤러화이트"
                reviewContent =
                        "가정집에서 초는 직접 불키우는 거 아니라는 말 듣규 원래 사려고 알아보는 중에 리퍼특가 떠서 9900원에 저렴하게 샀습니다. 다른 딜에 양초1개 포함에 12900원도 있었는데 집에 양초가 넉넉하여 이거 샀어요. 배송하루만에 왔어요. 상품상태도 리퍼인줄 모르겠어요. 딱히 거슬리는 부분 없이 동작 잘 되네요. 감사합니당"
                content = null
                reviewMId = 73742548
                reviewUserId = "tjs********"
                reviewUserName = "박*희"
                companyId = "naomiltd"
                companyName = "naomico"
                blindYn = YnFlag.Const.N
                exposureYn = YnFlag.Const.Y
                reportCount = 0
                likeCount = 0
                helpfulCount = 0
                unhelpfulCount = 0
                score = 0F
                experienceGroupYn = YnFlag.Const.N
                totalSatisfaction = 10
                orderSatisfaction = 5
                shipSatisfaction = 5
                userAgentCd = 2
                attachCount = 1
                delYn = YnFlag.Const.N
                serviceCd = 1
                regDate = "2020-01-15 10:30:13".toDate()
                modifyDate = "2020-01-15 10:30:13".toDate()
                experienceGroupType = ExperienceGroupType.Constants.NONE
            },
            getTbReview.apply {
                reviewSeq = null
                orderNo = 115786057.toBigInteger()
                prodNo = 465144862.toBigInteger()
                prodNm = "[스튜디오화이트]기모반폴라 슬림 티셔츠 (WECTSX523)"
                optNo = 1200333677.toBigInteger()
                orderOptNo = 124264853.toBigInteger()
                optTitle = "베이지 | F사이즈"
                reviewContent = "옷이 작네요..마른분들에게 맞겟어요..질감은 나쁘지않아요 가격이 저렴한거 생각하면^^"
                content = null
                reviewMId = 73742548
                reviewUserId = "yyg****@naver.com"
                reviewUserName = "손*서"
                companyId = "wmpp82821"
                companyName = "WMP_청량리점_스튜디오화이트"
                blindYn = YnFlag.Const.N
                exposureYn = YnFlag.Const.Y
                reportCount = 0
                likeCount = 0
                helpfulCount = 0
                unhelpfulCount = 0
                score = 0F
                experienceGroupYn = YnFlag.Const.N
                totalSatisfaction = 7
                orderSatisfaction = 3
                shipSatisfaction = 4
                userAgentCd = 2
                attachCount = 0
                delYn = YnFlag.Const.N
                serviceCd = 1
                regDate = "2020-01-15 10:32:49".toDate()
                modifyDate = "2020-01-15 10:32:49".toDate()
                experienceGroupType = ExperienceGroupType.Constants.NONE
            },
            getTbReview.apply {
                reviewSeq = null
                orderNo = 114735211.toBigInteger()
                prodNo = 467025872.toBigInteger()
                prodNm = "[풀무원] [풀무원] 얇은피꽉찬속 김치2봉+고기2봉+땡초2봉+(랜덤증정)납작지짐만두or육즙만두"
                optNo = 1205953256.toBigInteger()
                orderOptNo = 123091505.toBigInteger()
                optTitle = ""
                reviewContent = "맛있어요\n땡초 새로나온거 완전 굿"
                content = null
                reviewMId = 73742549
                reviewUserId = "zze***@nate.com"
                reviewUserName = "류*영"
                companyId = "wmpp50382"
                companyName = "(주)드림팩트"
                blindYn = YnFlag.Const.N
                exposureYn = YnFlag.Const.Y
                reportCount = 0
                likeCount = 0
                helpfulCount = 0
                unhelpfulCount = 0
                score = 0F
                experienceGroupYn = YnFlag.Const.N
                totalSatisfaction = 10
                orderSatisfaction = 5
                shipSatisfaction = 5
                userAgentCd = 3
                attachCount = 0
                delYn = YnFlag.Const.N
                serviceCd = 1
                regDate = "2020-01-15 14:32:50".toDate()
                modifyDate = "2020-01-15 14:32:50".toDate()
                experienceGroupType = ExperienceGroupType.Constants.NONE
            },
            getTbReview.apply {
                reviewSeq = null
                orderNo = 114909079.toBigInteger()
                prodNo = 362562889.toBigInteger()
                prodNm = "포켓용 손핫팩 80g 30매 /개당297원"
                optNo = 895045644.toBigInteger()
                orderOptNo = 123279928.toBigInteger()
                optTitle = ""
                reviewContent = "좋아요 배송도 상품도"
                content = null
                reviewMId = 73742549
                reviewUserId = "stj****@naver.com"
                reviewUserName = "성*진"
                companyId = "rla86"
                companyName = "hymall"
                blindYn = YnFlag.Const.N
                exposureYn = YnFlag.Const.Y
                reportCount = 0
                likeCount = 0
                helpfulCount = 0
                unhelpfulCount = 0
                score = 0F
                experienceGroupYn = YnFlag.Const.N
                totalSatisfaction = 10
                orderSatisfaction = 5
                shipSatisfaction = 5
                userAgentCd = 2
                attachCount = 0
                delYn = YnFlag.Const.N
                serviceCd = 1
                regDate = "2020-01-15 14:35:03".toDate()
                modifyDate = "2020-01-15 14:35:03".toDate()
                experienceGroupType = ExperienceGroupType.Constants.NONE
            },
            getTbReview.apply {
                reviewSeq = null
                orderNo = 117142614.toBigInteger()
                prodNo = 350494642.toBigInteger()
                prodNm = "이너스타일 기능성 기모 남성내의 상하의세트"
                optNo = 836394489.toBigInteger()
                orderOptNo = 125757676.toBigInteger()
                optTitle = "그레이 | XL"
                reviewContent = "내의 안쪽이 기모라 따뜻하고 색상도 아주 만족합니다"
                content = null
                reviewMId = 73742549
                reviewUserId = "rin*****@naver.com"
                reviewUserName = "김*희"
                companyId = "rezo4654760"
                companyName = "팬티입은고양이"
                blindYn = YnFlag.Const.N
                exposureYn = YnFlag.Const.Y
                reportCount = 0
                likeCount = 0
                helpfulCount = 0
                unhelpfulCount = 0
                score = 0F
                experienceGroupYn = YnFlag.Const.N
                totalSatisfaction = 10
                orderSatisfaction = 5
                shipSatisfaction = 5
                userAgentCd = 2
                attachCount = 0
                delYn = YnFlag.Const.N
                serviceCd = 1
                regDate = "2020-01-15 14:37:32".toDate()
                modifyDate = "2020-01-15 14:37:32".toDate()
                experienceGroupType = ExperienceGroupType.Constants.NONE
            },
            getTbReview.apply {
                reviewSeq = null
                orderNo = 103502332.toBigInteger()
                prodNo = 102860710.toBigInteger()
                prodNm = "몰티저스 초콜릿 878.9g 대용량"
                optNo = 8435735.toBigInteger()
                orderOptNo = 110848567.toBigInteger()
                optTitle = ""
                reviewContent =
                        "후기 보고 기대 많이 했는데 제 입엔 많이 달고 평범한 맛이네요ㅎㅎ 처음엔 좀 실망해서 한 열흘 안 먹다가 아까워서 한번씩 꺼내 먹는데 점점 적응 되긴 합니다. 초코 앞에서 망설여 본 적은 처음이었어요ㅋㅋ 애들은 진짜 좋아하겠네요.  몇 알씩 먹고 넣어두기 좋아요. 부드러운 킷캣 느낌. 포장은 깨진 곳 없이 잘 왔었어요."
                content = null
                reviewMId = 73742549
                reviewUserId = "she*****@hotmail.com"
                reviewUserName = "백*혜"
                companyId = "store5t"
                companyName = "스타일인덱스_해외정산"
                blindYn = YnFlag.Const.N
                exposureYn = YnFlag.Const.Y
                reportCount = 0
                likeCount = 0
                helpfulCount = 0
                unhelpfulCount = 0
                score = 0F
                experienceGroupYn = YnFlag.Const.N
                totalSatisfaction = 10
                orderSatisfaction = 5
                shipSatisfaction = 5
                userAgentCd = 3
                attachCount = 1
                delYn = YnFlag.Const.N
                serviceCd = 1
                regDate = "2020-01-15 14:42:16".toDate()
                modifyDate = "2020-01-15 14:42:16".toDate()
                experienceGroupType = ExperienceGroupType.Constants.NONE
            },
            getTbReview.apply {
                reviewSeq = null
                orderNo = 114991634.toBigInteger()
                prodNo = 399543508.toBigInteger()
                prodNm = "[원더배송] 오뚜기 육개장 사발면 6+6+6+6개 (총 24컵)"
                optNo = 1027266624.toBigInteger()
                orderOptNo = 120570683.toBigInteger()
                optTitle = ""
                reviewContent = "싸게 잘 샀어요 쟁여두고 먹기 좋아요"
                content = null
                reviewMId = 73742549
                reviewUserId = "dud****@naver.com"
                reviewUserName = "김*영"
                companyId = "wondershop"
                companyName = "원더배송"
                blindYn = YnFlag.Const.N
                exposureYn = YnFlag.Const.Y
                reportCount = 0
                likeCount = 0
                helpfulCount = 0
                unhelpfulCount = 0
                score = 0F
                experienceGroupYn = YnFlag.Const.N
                totalSatisfaction = 10
                orderSatisfaction = 5
                shipSatisfaction = 5
                userAgentCd = 2
                attachCount = 0
                delYn = YnFlag.Const.N
                serviceCd = 1
                regDate = "2020-01-15 14:44:15".toDate()
                modifyDate = "2020-01-15 14:44:15".toDate()
                experienceGroupType = ExperienceGroupType.Constants.NONE
            })

    val tbReviewAttachFiles = listOf(
            TbReviewAttachFile(
                    attachSeq = 683201.toBigInteger(),
                    reviewSeq = 3520570.toBigInteger(),
                    sortNo = 0,
                    attachUrl = "https://internal.example.com/review/30/202001/15/jhwdopvvqhn0kwf0.jpg",
                    attachSize = 1036616,
                    attachWidth = 974,
                    attachHeight = 2004,
                    thumbPcUrl = "https://internal.example.com/review/30/202001/15/jhwdopvvqhn0kwf0_pc.jpg",
                    thumbPcSize = 33280,
                    thumbPcWidth = 180,
                    thumbPcHeight = 180,
                    thumbMobileUrl = "https://internal.example.com/review/30/202001/15/jhwdopvvqhn0kwf0_mobile.jpg",
                    thumbMobileSize = 155750,
                    thumbMobileWidth = 450,
                    thumbMobileHeight = 450,
                    delYn = YnFlag.Const.N,
                    regDate = "2020-01-15 10:30:10".toDate(),
                    modifyDate = "2020-01-15 10:30:13".toDate(),
                    attachType = AttachType.IMG.name
            ))

    val tbViewOrderShippingInfos = listOf(
            getTbViewOrderShippingInfo.apply {
                orderNo = BigInteger.valueOf(190397)
                prodNo = BigInteger.valueOf(100075000)
                prodNm = "[test] 상품3"
                optNo = BigInteger.valueOf(3663372)
                orderOptNo = BigInteger.valueOf(64532)
                shippingCode = "D4"
                orderMId = 73742548
                companyId = ""
                companyName = ""
                orderDt = "2020-01-22 14:46:56".toDate()
                regDt = "2020-01-22 14:46:56".toDate()
                chgDt = "2020-01-22 14:46:56".toDate()
            },
            getTbViewOrderShippingInfo.apply {
                orderNo = BigInteger.valueOf(190396)
                prodNo = BigInteger.valueOf(100017825)
                prodNm = "[TEST]출고일미정 상품4"
                optNo = BigInteger.valueOf(3472981)
                orderOptNo = BigInteger.valueOf(64531)
                shippingCode = "D4"
                orderMId = 73742548
                companyId = ""
                companyName = ""
                orderDt = "2020-01-22 14:46:56".toDate()
                regDt = "2020-01-22 14:46:56".toDate()
                chgDt = "2020-01-22 14:46:56".toDate()
            },
            getTbViewOrderShippingInfo.apply {
                orderNo = BigInteger.valueOf(190395)
                prodNo = BigInteger.valueOf(100018396)
                prodNm = "[TEST/머핀] 아침식사대용 / 맛있는머핀"
                optNo = BigInteger.valueOf(3476630)
                orderOptNo = BigInteger.valueOf(64530)
                shippingCode = "D4"
                orderMId = 73742548
                companyId = ""
                companyName = ""
                orderDt = "2020-01-22 14:46:56".toDate()
                regDt = "2020-01-22 14:46:56".toDate()
                chgDt = "2020-01-22 14:46:56".toDate()
            },
            getTbViewOrderShippingInfo.apply {
                orderNo = BigInteger.valueOf(190394)
                prodNo = BigInteger.valueOf(100017825)
                prodNm = "[TEST]출고일미정 상품4"
                optNo = BigInteger.valueOf(3472981)
                orderOptNo = BigInteger.valueOf(64529)
                shippingCode = "D4"
                orderMId = 73742548
                companyId = ""
                companyName = ""
                orderDt = "2020-01-22 14:45:36".toDate()
                regDt = "2020-01-22 14:45:36".toDate()
                chgDt = "2020-01-22 14:45:36".toDate()
            },
            getTbViewOrderShippingInfo.apply {
                orderNo = BigInteger.valueOf(190393)
                prodNo = BigInteger.valueOf(100017825)
                prodNm = "[TEST]출고일미정 상품4"
                optNo = BigInteger.valueOf(3472981)
                orderOptNo = BigInteger.valueOf(64528)
                shippingCode = "D4"
                orderMId = 73742548
                companyId = ""
                companyName = ""
                orderDt = "2020-01-22 14:45:11".toDate()
                regDt = "2020-01-22 14:45:11".toDate()
                chgDt = "2020-01-22 14:45:11".toDate()
            },
            getTbViewOrderShippingInfo.apply {
                orderNo = BigInteger.valueOf(190392)
                prodNo = BigInteger.valueOf(100017825)
                prodNm = "[TEST]출고일미정 상품4"
                optNo = BigInteger.valueOf(3472981)
                orderOptNo = BigInteger.valueOf(126458605)
                shippingCode = "D4"
                orderMId = 73742548
                companyId = ""
                companyName = ""
                orderDt = "2020-01-22 14:45:11".toDate()
                regDt = "2020-01-22 14:45:11".toDate()
                chgDt = "2020-01-22 14:45:11".toDate()
            },
            getTbViewOrderShippingInfo.apply {
                orderNo = 106294635.toBigInteger()
                prodNo = 125855236.toBigInteger()
                prodNm = "천연 리얼 밍크퍼 투톤 카드지갑 동전지갑 명함지갑"
                optNo = 63206421.toBigInteger()
                orderOptNo = 113923558.toBigInteger()
                orderMId = 73742548
            },
            getTbViewOrderShippingInfo.apply {
                orderNo = 112386351.toBigInteger()
                prodNo = 405137209.toBigInteger()
                prodNm = "1+1 테리파머 7성 호텔 발매트 1장 북유럽 뽀송한 순면 100% 화장실발매트 욕실매트 현관발매트 주방매트 매트 발판 러그"
                optNo = 1042900553.toBigInteger()
                orderOptNo = 120570682.toBigInteger()
                orderMId = 73742548
            },
            getTbViewOrderShippingInfo.apply {
                orderNo = 115188393.toBigInteger()
                prodNo = 100364741.toBigInteger()
                prodNm = "예소담특총각김치5kg"
                optNo = 1579078.toBigInteger()
                orderOptNo = 123582663.toBigInteger()
                orderMId = 73742548
            },
            getTbViewOrderShippingInfo.apply {
                orderNo = 117798817.toBigInteger()
                prodNo = 397769510.toBigInteger()
                prodNm = "[하우스오브지니어스] 스크롤러캔들워머 3종 중 택1(리퍼상품)+전구1개"
                optNo = 1022447307.toBigInteger()
                orderOptNo = 126458605.toBigInteger()
                orderMId = 73742548
            },
            getTbViewOrderShippingInfo.apply {
                orderNo = 115786057.toBigInteger()
                prodNo = 465144862.toBigInteger()
                prodNm = "[스튜디오화이트]기모반폴라 슬림 티셔츠 (WECTSX523)"
                optNo = 1200333677.toBigInteger()
                orderOptNo = 124264853.toBigInteger()
                orderMId = 73742548
            },
            getTbViewOrderShippingInfo.apply {
                orderNo = 114735211.toBigInteger()
                prodNo = 467025872.toBigInteger()
                prodNm = "[풀무원] [풀무원] 얇은피꽉찬속 김치2봉+고기2봉+땡초2봉+(랜덤증정)납작지짐만두or육즙만두"
                optNo = 1205953256.toBigInteger()
                orderOptNo = 123091505.toBigInteger()
                orderMId = 73742549
            },
            getTbViewOrderShippingInfo.apply {
                orderNo = 114909079.toBigInteger()
                prodNo = 362562889.toBigInteger()
                prodNm = "포켓용 손핫팩 80g 30매 /개당297원"
                optNo = 895045644.toBigInteger()
                orderOptNo = 123279928.toBigInteger()
                orderMId = 73742549
            },
            getTbViewOrderShippingInfo.apply {
                orderNo = 117142614.toBigInteger()
                prodNo = 350494642.toBigInteger()
                prodNm = "이너스타일 기능성 기모 남성내의 상하의세트"
                optNo = 836394489.toBigInteger()
                orderOptNo = 125757676.toBigInteger()
                orderMId = 73742549
            },
            getTbViewOrderShippingInfo.apply {
                orderNo = 103502332.toBigInteger()
                prodNo = 102860710.toBigInteger()
                prodNm = "몰티저스 초콜릿 878.9g 대용량"
                optNo = 8435735.toBigInteger()
                orderOptNo = 110848567.toBigInteger()
                orderMId = 73742549
            },
            getTbViewOrderShippingInfo.apply {
                orderNo = 114991634.toBigInteger()
                prodNo = 399543508.toBigInteger()
                prodNm = "[원더배송] 오뚜기 육개장 사발면 6+6+6+6개 (총 24컵)"
                optNo = 1027266624.toBigInteger()
                orderOptNo = 120570683.toBigInteger()
                orderMId = 73742549
            }
    )

    val tbViewBasicProdInfos = listOf(
            getTbViewBasicProdInfo.apply {
                prodNo = 465144862.toBigInteger()
            },
            getTbViewBasicProdInfo.apply {
                prodNo = 397769510.toBigInteger()
            },
            getTbViewBasicProdInfo.apply {
                prodNo = 100364741.toBigInteger()
            },
            getTbViewBasicProdInfo.apply {
                prodNo = 405137209.toBigInteger()
            },
            getTbViewBasicProdInfo.apply {
                prodNo = 125855236.toBigInteger()
            },
            getTbViewBasicProdInfo.apply {
                prodNo = 100075000.toBigInteger()
            },
            getTbViewBasicProdInfo.apply {
                prodNo = 100017825.toBigInteger()
            },
            getTbViewBasicProdInfo.apply {
                prodNo = 100018396.toBigInteger()
            },
            getTbViewBasicProdInfo.apply {
                prodNo = 10002875.toBigInteger()
            }
    )
}