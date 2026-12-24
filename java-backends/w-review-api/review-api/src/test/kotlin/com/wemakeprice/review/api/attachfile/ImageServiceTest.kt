package com.wemakeprice.review.api.attachfile

import com.nhaarman.mockitokotlin2.whenever
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicMemberInfo
import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.api.mobile.controller.MyPageReviewData
import com.wemakeprice.review.common.ReviewUtil
import com.wemakeprice.review.constants.UserStatus
import com.wemakeprice.review.core.exception.ReviewImageUploadFailException
import com.wemakeprice.review.core.exception.ReviewNotFoundUserException
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewAttachFileRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbUserRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbViewBasicMemberInfoRepository
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.mocker.Upload20ApiMocker
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.http.HttpStatus
import org.springframework.mock.web.MockMultipartFile
import org.springframework.mock.web.MockMultipartHttpServletRequest
import java.io.File
import java.io.FileInputStream
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.fail

class ImageServiceTest : ReviewTestAbstract() {
    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var imageService: ImageService

    @Autowired
    private lateinit var upload20ApiMocker: Upload20ApiMocker

    @MockBean
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    fun cleanUp() {
        tbReviewAttachFileRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
    }

    @Before
    fun dataSetUp() {
        cleanUp()

        upload20ApiMocker.reset()
    }

    @After
    fun tearDown() {
        cleanUp()
    }

    /**
     * 의존성이 있는 외부 호출 API
     * http://wmpReview-Dev-ELB-55381410.ap-northeast-2.elb.amazonaws.com/image
     */
    @Test
    fun `리뷰 이미지 업로드 - reviewImageUpload20`() {
        val mId = 1234L

        whenever(
                tbViewBasicMemberInfoRepository.findByMIdAndUserStatusNotIn(mId, UserStatus.withdrawStatus())
        ).then {
            getTbViewBasicMemberInfo.apply {
                this.mId = mId
            }
        }

        upload20ApiMocker.setMyPageReviewGetUploadFileSeq(
                HttpStatus.OK,
                MyPageReviewData.getReviewImageUpload20AWSResponse
        )

        imageService.reviewImageUpload20(
                mId,
                MockMultipartHttpServletRequest().apply {
                    this.addFile(MockMultipartFile("file",
                                                   FileInputStream(File("src/test/resources/data/mobile/dog_image_sample.jpg"))))
                }
        )!!.run {
            assertNotNull(this.attachSeq, "attachSeq")
            assertEquals(uri, ReviewUtil.getRoutedReviewImageUrl("58/202002/14/vcj65ptnu5xoxed1.jpg", 1), "uri")
            assertEquals(width, 320L, "width")
            assertEquals(height, 332L, "height")

            tbReviewAttachFileRepository.findByAttachSeq(this.attachSeq)!!.run {
                assertEquals(0.toBigInteger(), reviewSeq, "reviewSeq")
                assertEquals(ReviewUtil.getRoutedReviewImageUrl("58/202002/14/vcj65ptnu5xoxed1.jpg", 1),
                             attachUrl,
                             "attachUrl")
                assertEquals(12559L, attachSize, "attachSize")
                assertEquals(320L, attachWidth, "attachWidth")
                assertEquals(332L, attachHeight, "attachHeight")
                assertEquals(ReviewUtil.getRoutedReviewImageUrl("58/202002/14/vcj65ptnu5xoxed1.jpg/resize/180x180", 1),
                             thumbPcUrl,
                             "thumbPcUrl")
                assertEquals(ReviewUtil.getRoutedReviewImageUrl("58/202002/14/vcj65ptnu5xoxed1.jpg/resize/450x450", 1),
                             thumbMobileUrl,
                             "thumbMobileUrl")
                assertEquals(YnFlag.Const.N, delYn, "delYn")
                assertEquals("0.96", this.aspectRatio.toString())
            }
        }
    }

    /**
     * 의존성이 있는 외부 호출 API
     * http://wmpReview-Dev-ELB-55381410.ap-northeast-2.elb.amazonaws.com/image
     */
    @Test
    fun `프로필 이미지 업로드 - profileImageUpload20 - OK`() {
        val mId = 123456789L

        whenever(
                tbViewBasicMemberInfoRepository.findByMIdAndUserStatusNotIn(mId, UserStatus.withdrawStatus())
        ).then {
            getTbViewBasicMemberInfo.apply {
                this.mId = mId
            }
        }

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            this.mId = mId
        })

        upload20ApiMocker.setMyPageReviewGetUploadFileSeq(
                HttpStatus.OK,
                MyPageReviewData.getProfileImageUpload20AWSResponse
        )

        imageService.profileImageUpload20(
                MockMultipartHttpServletRequest().apply {
                    this.addFile(MockMultipartFile("file",
                                                   FileInputStream(File("src/test/resources/data/mobile/dog_image_sample.jpg"))))
                },
                mId
        )!!.run {
            assertEquals(uri, ReviewUtil.getRoutedProfileImageUrl("MTQ5ODg4MTU=/5e09f44ab55b9.jpg", 1), "uri")
            assertEquals(width, 990L, "width")
            assertEquals(height, 550L, "height")
        }
    }

    @Test
    fun `프로필 이미지 업로드 - profileImageUpload20 - ReviewNotFoundUserException`() {
        val mId = 123456789L

        whenever(
                tbViewBasicMemberInfoRepository.findByMIdAndUserStatusNotIn(mId, UserStatus.withdrawStatus())
        ).then {
            getTbViewBasicMemberInfo.apply {
                this.mId = mId
            }
        }

        upload20ApiMocker.setMyPageReviewGetUploadFileSeq(
                HttpStatus.OK,
                MyPageReviewData.getProfileImageUpload20AWSResponse
        )

        try {
            imageService.profileImageUpload20(
                    MockMultipartHttpServletRequest().apply {
                        this.addFile(MockMultipartFile("file",
                                                       FileInputStream(File("src/test/resources/data/mobile/dog_image_sample.jpg"))))
                    },
                    mId
            )
        } catch (e: ReviewNotFoundUserException) {
            return // success
        }

        fail("ReviewNotFoundUserException 이 발생해야 한다.")
    }

    @Test
    fun `리뷰 이미지 업로드 Fail - Internal Server Error`() {
        val mId = 1234L

        whenever(
                tbViewBasicMemberInfoRepository.findByMIdAndUserStatusNotIn(mId, UserStatus.withdrawStatus())
        ).then {
            getTbViewBasicMemberInfo.apply {
                this.mId = mId
            }
        }

        upload20ApiMocker.setMockerForError(
                HttpStatus.INTERNAL_SERVER_ERROR
        )

        var beforeCount = tbReviewAttachFileRepository.count()
        try {
            imageService.reviewImageUpload20(
                    mId,
                    MockMultipartHttpServletRequest().apply {
                        this.addFile(MockMultipartFile("file",
                                                       FileInputStream(File("src/test/resources/data/mobile/dog_image_sample.jpg"))))
                    }
            )
        } catch (e: ReviewImageUploadFailException) {
            var afterCount = tbReviewAttachFileRepository.count()
            assertEquals(beforeCount, afterCount)
            return
        }
        fail("ReviewImageUploadFailException 이 발생해야 한다.")
    }
}
