package com.wemakeprice.review.api.attachfile

import com.nhaarman.mockitokotlin2.any
import com.nhaarman.mockitokotlin2.whenever
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicMemberInfo
import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.api.attachfile.dto.Vod
import com.wemakeprice.review.api.mobile.controller.MyPageReviewData
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewInActiveUserException
import com.wemakeprice.review.core.exception.ReviewVodUploadAwsFailException
import com.wemakeprice.review.core.exception.ReviewVodUploadFailException
import com.wemakeprice.review.core.exception.ReviewVodUploadImageFailException
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewAttachFileRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbViewBasicMemberInfoRepository
import com.wemakeprice.review.enums.AttachType
import com.wemakeprice.review.lib.mocker.Upload20ApiMocker
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.mock.web.MockMultipartFile
import org.springframework.mock.web.MockMultipartHttpServletRequest
import software.amazon.awssdk.core.exception.SdkException
import software.amazon.awssdk.core.sync.RequestBody
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.model.PutObjectRequest
import software.amazon.awssdk.services.s3.model.PutObjectResponse
import java.io.FileInputStream
import kotlin.test.assertEquals
import kotlin.test.fail

class VodServiceTest : ReviewControllerTestAbstract() {

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var vodService: VodService

    @MockBean
    private lateinit var awsS3Client: S3Client

    @Autowired
    private lateinit var upload20ApiMocker: Upload20ApiMocker

    private val headerMid = 14988815L

    @Before
    fun dataSetUp() {
        cleanUp()
        upload20ApiMocker.reset()
    }

    fun cleanUp() {
        tbReviewAttachFileRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
    }

    private val mockFiles: Pair<MockMultipartFile, MockMultipartFile> = run {
        val vodPath = "src/test/resources/data/mobile/aos_sample.mp4"
        val imgPath = "src/test/resources/data/mobile/dog_image_sample.jpg"

        val mockFile1 = MockMultipartFile("file", "aos_sample.mp4", "video/mp4", FileInputStream(vodPath))
        val mockFile2 =
                MockMultipartFile("thumb",
                                  "dog_image_sample.jpg",
                                  MediaType.IMAGE_JPEG_VALUE,
                                  FileInputStream(imgPath))

        Pair(mockFile1, mockFile2)
    }

    @Test
    fun `동영상 업로드 - 사용하지 않는 유저 mId 입력시 에러`() {
        //given
        val mId = 1234L

        val mockHttpServletRequest = MockMultipartHttpServletRequest()

        // aws 실제 업로드는 안한다.
        whenever(awsS3Client.putObject(any<PutObjectRequest>(),
                                       any<RequestBody>())).thenReturn(PutObjectResponse.builder().build())

        upload20ApiMocker.setMyPageReviewGetUploadFileSeq(
                HttpStatus.OK,
                MyPageReviewData.getReviewImageUpload20AWSResponse
        )

        // when
        try {
            vodService.upload(mId, mockHttpServletRequest, 30)
        } catch (e: Exception) {
            assertEquals(ReviewInActiveUserException::class, e::class)
            return
        }

        fail("Exception 이 발생해야 한다.")
    }

    @Test
    fun `동영상 업로드 - multipart request 중 file 이 들어오지 않았을때 에러`() {
        //given
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            this.mId = headerMid
        })

        val mockHttpServletRequest = MockMultipartHttpServletRequest()

        // aws 실제 업로드는 안한다.
        whenever(awsS3Client.putObject(any<PutObjectRequest>(),
                                       any<RequestBody>())).thenReturn(PutObjectResponse.builder().build())

        upload20ApiMocker.setMyPageReviewGetUploadFileSeq(
                HttpStatus.OK,
                MyPageReviewData.getReviewImageUpload20AWSResponse
        )

        // when
        try {
            vodService.upload(headerMid, mockHttpServletRequest, 30)
        } catch (e: Exception) {
            assertEquals(ReviewVodUploadFailException::class, e::class)
            assertEquals(ResponseCode.VOD_UPLOAD_FAIL_EXCEPTION.message, e.message)
            return
        }

        fail("Exception 이 발생해야 한다.")
    }

    @Test
    fun `동영상 업로드 - multipart request 중 thumb 이 들어오지 않았을때 에러`() {
        //given
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            this.mId = headerMid
        })

        val mockHttpServletRequest = MockMultipartHttpServletRequest().apply {
            addFile(mockFiles.first)
        }

        // aws 실제 업로드는 안한다.
        whenever(awsS3Client.putObject(any<PutObjectRequest>(),
                                       any<RequestBody>())).thenReturn(PutObjectResponse.builder().build())

        upload20ApiMocker.setMyPageReviewGetUploadFileSeq(
                HttpStatus.OK,
                MyPageReviewData.getReviewImageUpload20AWSResponse
        )

        // when
        try {
            vodService.upload(headerMid, mockHttpServletRequest, 30)
        } catch (e: Exception) {
            assertEquals(ReviewVodUploadFailException::class, e::class)
            assertEquals(ResponseCode.VOD_UPLOAD_FAIL_EXCEPTION.message, e.message)
            return
        }

        fail("Exception 이 발생해야 한다.")
    }

    @Test
    fun `동영상 업로드 - AWS S3 업로드 Exception 발생시 에러 처리`() {
        //given
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            this.mId = headerMid
        })

        val mockHttpServletRequest = MockMultipartHttpServletRequest().apply {
            addFile(mockFiles.first)
            addFile(mockFiles.second)
        }

        whenever(awsS3Client.putObject(any<PutObjectRequest>(), any<RequestBody>())).thenThrow(SdkException::class.java)

        upload20ApiMocker.setMyPageReviewGetUploadFileSeq(
                HttpStatus.OK,
                MyPageReviewData.getReviewImageUpload20AWSResponse
        )

        // when
        try {
            vodService.upload(headerMid, mockHttpServletRequest, 30)
        } catch (e: Exception) {
            assertEquals(ReviewVodUploadAwsFailException::class, e::class)
            assertEquals(ResponseCode.VOD_UPLOAD_FAIL_EXCEPTION.message, e.message)
            return
        }

        fail("Exception 이 발생해야 한다.")
    }

    @Test
    fun `동영상 업로드 - 썸네일 이미지 업로드 Exception 발생시 에러 처리`() {
        //given
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            this.mId = headerMid
        })

        val mockHttpServletRequest = MockMultipartHttpServletRequest().apply {
            addFile(mockFiles.first)
            addFile(mockFiles.second)
        }

        // aws 실제 업로드는 안한다.
        whenever(awsS3Client.putObject(any<PutObjectRequest>(),
                                       any<RequestBody>())).thenReturn(PutObjectResponse.builder().build())

        upload20ApiMocker.setMockerForError(
                HttpStatus.INTERNAL_SERVER_ERROR
        )

        // when
        try {
            vodService.upload(headerMid, mockHttpServletRequest, 30)
        } catch (e: Exception) {
            assertEquals(ReviewVodUploadImageFailException::class, e::class)
            assertEquals(ResponseCode.VOD_UPLOAD_IMAGE_FAIL_EXCEPTION.message, e.message)
            return
        }

        fail("Exception 이 발생해야 한다.")
    }

    @Test
    fun `동영상 업로드 - 성공`() {
        //given
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            this.mId = headerMid
        })

        val mockHttpServletRequest = MockMultipartHttpServletRequest().apply {
            addFile(mockFiles.first)
            addFile(mockFiles.second)
        }

        // aws 실제 업로드는 안한다.
        whenever(awsS3Client.putObject(any<PutObjectRequest>(),
                                       any<RequestBody>())).thenReturn(PutObjectResponse.builder().build())

        upload20ApiMocker.setMyPageReviewGetUploadFileSeq(
                HttpStatus.OK,
                MyPageReviewData.getReviewImageUpload20AWSResponse
        )

        // when
        try {
            val uploadResponse = vodService.upload(headerMid, mockHttpServletRequest, 30)

            tbReviewAttachFileRepository.findByAttachSeq(uploadResponse!!.attachSeq)!!.let {
                assertEquals(uploadResponse.attachSeq, it.attachSeq)
                assertEquals(uploadResponse.uri, it.thumbMobileUrl)
                assertEquals(uploadResponse.width, MyPageReviewData.getReviewImageUpload20AWSResponse.width.toLong())
                assertEquals(uploadResponse.height, MyPageReviewData.getReviewImageUpload20AWSResponse.height.toLong())
                assertEquals(uploadResponse.attachType, AttachType.Const.VOD)
                val vod = Vod(it.attachUrl, it.vodDuration!!)
                assertEquals(uploadResponse.vod.uri, vod.uri)
                assertEquals(uploadResponse.vod.duration, vod.duration)
                assertEquals("0.96", it.aspectRatio.toString())
            }
        } catch (e: Exception) {
            assertEquals(ReviewVodUploadAwsFailException::class, e::class)
            assertEquals(ResponseCode.VOD_UPLOAD_FAIL_EXCEPTION.message, e.message)
            fail("실패. Exception 발생.")
        }
    }
}
