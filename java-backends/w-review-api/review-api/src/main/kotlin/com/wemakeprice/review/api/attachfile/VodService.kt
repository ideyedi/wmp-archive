package com.wemakeprice.review.api.attachfile

import com.wemakeprice.green.util.WmpMultipartFileUtils
import com.wemakeprice.review.api.attachfile.dto.ImageUploadInfo
import com.wemakeprice.review.api.attachfile.dto.Vod
import com.wemakeprice.review.api.review.dto.ReviewAttachFileResponse
import com.wemakeprice.review.common.constants.ALLOWED_MIME_TYPE
import com.wemakeprice.review.common.constants.Review20Image
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.core.exception.ReviewImageUploadFailException
import com.wemakeprice.review.core.exception.ReviewVodUploadAwsFailException
import com.wemakeprice.review.core.exception.ReviewVodUploadFailException
import com.wemakeprice.review.core.exception.ReviewVodUploadImageFailException
import com.wemakeprice.review.dao.wmp_review.entity.TbReviewAttachFile
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewAttachFileRepository
import com.wemakeprice.review.enums.AttachType
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.AwsS3VodUtil
import com.wemakeprice.review.lib.ValidatorUtil
import org.slf4j.LoggerFactory
import org.springframework.core.env.Environment
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import software.amazon.awssdk.core.internal.util.Mimetype
import software.amazon.awssdk.core.sync.RequestBody
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.model.PutObjectRequest
import software.amazon.awssdk.services.s3.model.PutObjectResponse
import java.io.File
import java.io.IOException
import java.util.*
import javax.servlet.http.HttpServletRequest

@Transactional(
        transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
        propagation = Propagation.REQUIRED,
        readOnly = true
)
@Service
class VodService(
        private val env: Environment,
        private val awsS3Client: S3Client,
        private val awsS3VodUtil: AwsS3VodUtil,
        private val tbReviewAttachFileRepository: TbReviewAttachFileRepository,
        private val validatorUtil: ValidatorUtil,
        private val imageService: ImageService
) {
    private val logger = LoggerFactory.getLogger(VodService::class.java)

    val bucketName = awsS3VodUtil.getBucketName(env)

    companion object {
        val imageUploadInfo = ImageUploadInfo(
                uploadImageKey = Review20Image.UPLOAD_IMAGE_KEY,
                uploadImageValue = Review20Image.UPLOAD_IMAGE_VALUE,
                uploadResourceKey = Review20Image.UPLOAD_RESOURCE_KEY,
                uploadPath = Review20Image.UPLOAD_PATH
        )
    }

    @Transactional
    fun upload(
            mId: Long,
            request: HttpServletRequest,
            duration: Int
    ): ReviewAttachFileResponse? {
        validatorUtil.validateMIdOrThrowException(mId)

        try {
            // upload vod
            val files = WmpMultipartFileUtils.getMultiPartFileFromRequest(request, "file")
            if (files.isEmpty()) {
                throw ReviewVodUploadFailException()
            }

            val vod = files[0]
            if (vod.originalFilename == null || vod.originalFilename!!.isBlank()) {
                throw ReviewVodUploadFailException()
            }

            val fileInfo = File(vod.originalFilename!!)
            val filename = "${UUID.randomUUID()}.${fileInfo.extension}"
            val objectKey = awsS3VodUtil.getObjectKey(env, filename)

            val mimeType = Mimetype.getInstance().getMimetype(fileInfo)
            if (!ALLOWED_MIME_TYPE.contains(mimeType)) {
                throw ReviewVodUploadFailException()
            }

            uploadAwsS3Object(objectKey, vod, mimeType)
            val vodUrl = awsS3VodUtil.getSrcUrl(objectKey)
            val vodSize = fileInfo.length()

            val vodResponse = Vod(vodUrl, duration)

            // upload thumbnail image
            val thumbFiles = WmpMultipartFileUtils.getResourceFromRequest(request, "thumb")
            return imageService.uploadToImageOrigin(imageUploadInfo, thumbFiles[0])?.let { imageResult ->
                TbReviewAttachFile(
                        attachSeq = null,
                        reviewSeq = 0.toBigInteger(),
                        sortNo = 0,
                        attachUrl = vodUrl,
                        attachSize = vodSize,
                        attachWidth = imageResult.width.toLong(),
                        attachHeight = imageResult.height.toLong(),
                        thumbPcUrl = imageResult.uri,
                        thumbPcSize = 0L,
                        thumbPcWidth = imageResult.width,
                        thumbPcHeight = imageResult.height,
                        thumbMobileUrl = imageResult.uri,
                        thumbMobileSize = 0L,
                        thumbMobileWidth = imageResult.width,
                        thumbMobileHeight = imageResult.height,
                        delYn = YnFlag.Const.N,
                        regDate = Date(),
                        modifyDate = Date(),
                        attachType = AttachType.VOD.name,
                        vodDuration = duration
                ).run {
                    tbReviewAttachFileRepository.save(this)
                    ReviewAttachFileResponse(
                            attachSeq = this.attachSeq!!,
                            uri = thumbMobileUrl,
                            width = thumbMobileWidth.toLong(),
                            height = thumbMobileHeight.toLong(),
                            attachType = AttachType.VOD.name,
                            vod = vodResponse
                    )
                }
            }
        } catch (e: IOException) {
            throw ReviewVodUploadFailException()
        } catch (e: ReviewVodUploadAwsFailException) {
            throw e
        } catch (e: ReviewImageUploadFailException) {
            throw ReviewVodUploadImageFailException()
        } catch (e: Exception) {
            logger.error(e.message, e)
            throw ReviewVodUploadFailException()
        }
    }

    private fun uploadAwsS3Object(objectKey: String, file: MultipartFile, mimeType: String): PutObjectResponse {
        try {
            val objectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectKey)
                    .contentType(mimeType)
                    .build()
            return awsS3Client.putObject(objectRequest, RequestBody.fromBytes(file.bytes))
        } catch (e: Exception) {
            logger.error(e.message, e)
            throw ReviewVodUploadAwsFailException()
        }
    }
}
