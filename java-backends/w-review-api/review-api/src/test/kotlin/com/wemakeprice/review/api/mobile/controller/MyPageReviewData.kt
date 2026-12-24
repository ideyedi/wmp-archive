package com.wemakeprice.review.api.mobile.controller

import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.api.attachfile.dto.ImageUploadAWSResponse
import com.wemakeprice.review.dto.model.OptionInfo
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.toDate

class MyPageReviewData {
    companion object {
        const val wmpMId = 14988815L
        val orderNo = 123456789.toBigInteger()
        val prodNo = 987654321.toBigInteger()
        const val prodNm = "[슈에무라] 파트너에서 슈에무라"
        val optNo = 11305.toBigInteger()
        val orderOptNo = 99366351.toBigInteger()

        val getTbReview
            get() = DefaultObjectCreator.getTbReview.apply {
                reviewSeq = null
                orderNo = MyPageReviewData.orderNo
                prodNo = MyPageReviewData.prodNo
                prodNm = MyPageReviewData.prodNm
                optNo = MyPageReviewData.optNo
                orderOptNo = MyPageReviewData.orderOptNo
                optTitle = "옐로우 | 스몰"
                reviewContent = "배송 빠릅니다. 구매한 다음날 잘받았습니다."
                reviewMId = wmpMId
                reviewUserId = "yol****@nate.com"
                reviewUserName = "양*열"
                companyId = "wondershop"
                companyName = "원더배송"
                blindYn = YnFlag.Const.N
                exposureYn = YnFlag.Const.Y
                reportCount = 0
                likeCount = 0
                totalSatisfaction = 10
                orderSatisfaction = 5
                shipSatisfaction = 5
                userAgentCd = 2
                attachCount = 1
                delYn = YnFlag.Const.N
                serviceCd = 1
                regDate = "2019-11-20 08:37:26".toDate()
                modifyDate = "2019-11-20 08:37:26".toDate()
            }

        val getOptionInfo = OptionInfo().also {
            it.orderOptNo = orderOptNo.toLong()
            it.optNo = optNo.toLong()
            it.sopt1Title = ""
            it.sopt1Val = ""
            it.sopt2Title = ""
            it.sopt2Val = ""
            it.topt1Title = ""
            it.topt1Val = ""
            it.topt2Title = ""
            it.topt2Val = ""
        }

        val getProfileImageUpload20AWSResponse = ImageUploadAWSResponse(
                name = "MTQ5ODg4MTU=/5e09f44ab55b9.jpg",
                extension = "JPG",
                width = 990,
                height = 550,
                size = 302725,
                mimeType = "image/jpeg",
                uri = "https://internal.example.com/profile/MTQ5ODg4MTU=/5e09f44ab55b9.jpg"
        )

        val getReviewImageUpload20AWSResponse = ImageUploadAWSResponse(
                name = "58/202002/14/vcj65ptnu5xoxed1.jpg",
                extension = "JPG",
                width = 320,
                height = 332,
                size = 12559,
                mimeType = "image/jpeg",
                uri = "https://internal.example.com/review/58/202002/14/vcj65ptnu5xoxed1.jpg"
        )
    }
}