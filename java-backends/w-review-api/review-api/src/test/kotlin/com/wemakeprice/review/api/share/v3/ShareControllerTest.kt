package com.wemakeprice.review.api.share.v3

import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.abstracts.checkData
import com.wemakeprice.review.abstracts.checkError
import com.wemakeprice.review.common.constants.API_VERSION_3_0
import com.wemakeprice.review.constants.UserStatus
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.dao.wmp_review.entity.TbReviewAttachFile
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewAttachFileRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbUserRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbViewBasicMemberInfoRepository
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.ReviewCryptoUtil
import org.hamcrest.Matchers
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.restdocs.mockmvc.MockMvcRestDocumentation
import org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders
import org.springframework.restdocs.payload.PayloadDocumentation
import org.springframework.restdocs.request.RequestDocumentation
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers

class ShareControllerTest : ReviewControllerTestAbstract() {

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    fun cleanUp() {
        tbUserRepository.deleteAllInBatch()
        tbReviewRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
    }

    @Before
    fun dataSetUp() {
        cleanUp()
    }

    @Test
    fun `위메프쉐어 - getShareProfileInfo`() {
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo)

        var tbUser = tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
        })

        // 프로필 이미지 있을때는 그대로 노출
        mvc.perform(
                RestDocumentationRequestBuilders.get(
                        "/share/$API_VERSION_3_0/profile/{mId}", ReviewCryptoUtil.encrypt(tbViewBasicMemberInfo.mId)
                )
        )
                .andDo(MockMvcResultHandlers.print())
                .checkData("ogImage", "https://internal.example.com/profile/test.jpg")
                .checkData("ogTitle", "테스터의 위메프 채널 홈")

        tbUserRepository.save(tbUser.apply {
            profileImageUri = ""
        })

        // 프로필 이미지 없을떄 기본 이미지 노출
        mvc.perform(
                RestDocumentationRequestBuilders.get(
                        "/share/$API_VERSION_3_0/profile/{mId}", ReviewCryptoUtil.encrypt(tbViewBasicMemberInfo.mId)
                )
        )
                .andDo(MockMvcResultHandlers.print())
                .checkData("ogImage",
                           "https://internal.example.com/images/resources_v2/mobile/app/review/ic_reviewer.png")
                .checkData("ogTitle", "테스터의 위메프 채널 홈")
                .checkData("mId", "NzM3NDI1NDg=")
                .andDo(
                        MockMvcRestDocumentation.document(
                                "share-profile-$API_VERSION_3_0",
                                RequestDocumentation.pathParameters(
                                        RequestDocumentation.parameterWithName("mId").description("유저 mId(Base64 Encoded)")
                                ),
                                PayloadDocumentation.responseFields(
                                        PayloadDocumentation.fieldWithPath("data.ogImage").description("유저 프로필 이미지 uri"),
                                        PayloadDocumentation.fieldWithPath("data.ogTitle").description("유저 프로필 title"),
                                        PayloadDocumentation.fieldWithPath("data.mId").description("유저 mId (base64 encoded)")
                                )
                        )
                )

        tbViewBasicMemberInfoRepository.save(tbViewBasicMemberInfo.apply { userStatus = UserStatus.WITHDRAW })

        // 탈퇴유저 정상 처리(mId 빈값)
        mvc.perform(
                RestDocumentationRequestBuilders.get(
                        "/share/$API_VERSION_3_0/profile/{mId}", ReviewCryptoUtil.encrypt(tbViewBasicMemberInfo.mId)
                )
        )
                .andDo(MockMvcResultHandlers.print())
                .checkData("ogImage",
                           "https://internal.example.com/images/resources_v2/mobile/app/review/ic_reviewer.png")
                .checkData("ogTitle", "*****의 위메프 채널 홈")
                .checkData("mId", "")
    }

    @Test
    fun `위메프쉐어 - getShareReviewInfo`() {
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo)

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
        })

        val tbReview = tbReviewRepository.save(DefaultObjectCreator.getTbReview.apply {
            reviewMId = tbViewBasicMemberInfo.mId
        })

        // 리뷰 없을때 에러
        mvc.perform(
                RestDocumentationRequestBuilders.get(
                        "/share/$API_VERSION_3_0/review/{mId}/{reviewSeq}",
                        ReviewCryptoUtil.encrypt(tbViewBasicMemberInfo.mId),
                        1234
                )
        )
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_FOUND_REVIEW)

        // 첨부 이미지 없을때 null 노출
        mvc.perform(
                RestDocumentationRequestBuilders.get(
                        "/share/$API_VERSION_3_0/review/{mId}/{reviewSeq}",
                        ReviewCryptoUtil.encrypt(tbViewBasicMemberInfo.mId),
                        tbReview.reviewSeq
                )
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.ogImage", Matchers.nullValue()))
                .checkData("ogTitle", "테스터의 위메프 게시물")


        val tbReviewAttachFiles = mutableListOf<TbReviewAttachFile>().apply {
            add(DefaultObjectCreator.getTbReviewAttachFile.apply {
                reviewSeq = tbReview.reviewSeq!!
                sortNo = 1
                attachUrl = "https://1.png"
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.apply {
                reviewSeq = tbReview.reviewSeq!!
                sortNo = 2
                attachUrl = "https://2.png"
            })
        }
        tbReviewAttachFileRepository.saveAll(tbReviewAttachFiles)

        // 첨부 이미지 있을때 첫번쨰 첨부 이미지 노출
        mvc.perform(
                RestDocumentationRequestBuilders.get(
                        "/share/$API_VERSION_3_0/review/{mId}/{reviewSeq}",
                        ReviewCryptoUtil.encrypt(tbViewBasicMemberInfo.mId),
                        tbReview.reviewSeq
                )
        )
                .andDo(MockMvcResultHandlers.print())
                .checkData("ogImage", tbReviewAttachFiles[0].attachUrl)
                .checkData("ogTitle", "테스터의 위메프 게시물")
                .checkData("mId", "NzM3NDI1NDg=")
                .andDo(
                        MockMvcRestDocumentation.document(
                                "share-review-$API_VERSION_3_0",
                                RequestDocumentation.pathParameters(
                                        RequestDocumentation.parameterWithName("mId").description("유저 mId(Base64 Encoded)"),
                                        RequestDocumentation.parameterWithName("reviewSeq").description("리뷰 시퀀스")
                                ),
                                PayloadDocumentation.responseFields(
                                        PayloadDocumentation.fieldWithPath("data.ogImage").description("리뷰 이미지 uri"),
                                        PayloadDocumentation.fieldWithPath("data.ogTitle").description("리뷰 title"),
                                        PayloadDocumentation.fieldWithPath("data.mId").description("유저 mId (base64 encoded)"),
                                        PayloadDocumentation.fieldWithPath("data.reviewSeq").description("리뷰 시퀀스")
                                )
                        )
                )

        tbReviewRepository.save(tbReview.apply { delYn = YnFlag.Const.Y })

        // 삭제된 리뷰도 정상 리턴
        mvc.perform(
                RestDocumentationRequestBuilders.get(
                        "/share/$API_VERSION_3_0/review/{mId}/{reviewSeq}",
                        ReviewCryptoUtil.encrypt(tbViewBasicMemberInfo.mId),
                        tbReview.reviewSeq
                )
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.ogImage", Matchers.nullValue()))
                .checkData("ogTitle", "테스터의 위메프 게시물")
                .checkData("mId", "NzM3NDI1NDg=")

        tbViewBasicMemberInfoRepository.save(tbViewBasicMemberInfo.apply { userStatus = UserStatus.WITHDRAW })

        // 탈퇴유저 정상 처리(mId 빈값)
        mvc.perform(
                RestDocumentationRequestBuilders.get(
                        "/share/$API_VERSION_3_0/review/{mId}/{reviewSeq}",
                        ReviewCryptoUtil.encrypt(tbViewBasicMemberInfo.mId),
                        tbReview.reviewSeq
                )
        )
                .andDo(MockMvcResultHandlers.print())
                .checkData("ogTitle", "*****의 위메프 게시물")
                .checkData("mId", "")
    }
}