package com.wemakeprice.review.api.attachfile

import com.wemakeprice.green.util.WmpMultipartFileUtils
import com.wemakeprice.review.api.attachfile.dto.ImageUploadAWSResponse
import com.wemakeprice.review.api.attachfile.dto.ImageUploadInfo
import com.wemakeprice.review.api.constants.ResourceRouteName
import com.wemakeprice.review.api.review.dto.ReviewImageResponse
import com.wemakeprice.review.api.user.dto.UserProfileImageResponse
import com.wemakeprice.review.common.ApiCallService
import com.wemakeprice.review.common.constants.Env
import com.wemakeprice.review.common.constants.ProfileImage
import com.wemakeprice.review.common.constants.Review20Image
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.core.exception.ReviewImageUploadFailException
import com.wemakeprice.review.core.exception.ReviewNotFoundUserException
import com.wemakeprice.review.dao.wmp_review.entity.TbReviewAttachFile
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewAttachFileRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbUserRepository
import com.wemakeprice.review.enums.AttachType
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.ReviewCryptoUtil
import com.wemakeprice.review.lib.ValidatorUtil
import org.springframework.core.ParameterizedTypeReference
import org.springframework.core.env.Environment
import org.springframework.core.io.ByteArrayResource
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import org.springframework.util.LinkedMultiValueMap
import org.springframework.util.MultiValueMap
import java.io.IOException
import java.math.BigInteger
import java.util.*
import javax.servlet.http.HttpServletRequest

@Transactional(transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
               propagation = Propagation.REQUIRES_NEW,
               readOnly = true)
@Service
class ImageService(
        private val env: Environment,
        private val resourceClient: ApiCallService,
        private val tbReviewAttachFileRepository: TbReviewAttachFileRepository,
        private val tbUserRepository: TbUserRepository,
        private val validatorUtil: ValidatorUtil
) {

    @Transactional
    fun reviewImageUpload20(mId: Long,
                            request: HttpServletRequest,
                            reviewSeq: BigInteger = 0.toBigInteger()
    ): ReviewImageResponse? =
            try {
                validatorUtil.validateMIdOrThrowException(mId)

                WmpMultipartFileUtils.getResourceFromRequest(request, "file").let { fileResources ->
                    val imageUploadInfo = ImageUploadInfo(
                            uploadImageKey = Review20Image.UPLOAD_IMAGE_KEY,
                            uploadImageValue = Review20Image.UPLOAD_IMAGE_VALUE,
                            uploadResourceKey = Review20Image.UPLOAD_RESOURCE_KEY,
                            uploadPath = Review20Image.UPLOAD_PATH
                    )

                    uploadToImageOrigin(imageUploadInfo, fileResources[0])?.let { result ->
                        TbReviewAttachFile(
                                attachSeq = null,
                                reviewSeq = reviewSeq,
                                sortNo = 0,
                                attachUrl = result.uri,
                                attachSize = result.size.toLong(),
                                attachWidth = result.width.toLong(),
                                attachHeight = result.height.toLong(),
                                thumbPcUrl = with(StringJoiner("/")) {
                                    add(result.uri)
                                    add("resize")
                                    add("180x180")
                                }.toString(),
                                thumbPcSize = 0L,
                                thumbPcWidth = 180,
                                thumbPcHeight = 180,
                                thumbMobileUrl = with(StringJoiner("/")) {
                                    add(result.uri)
                                    add("resize")
                                    add("450x450")
                                }.toString(),
                                thumbMobileSize = 0L,
                                thumbMobileWidth = 450,
                                thumbMobileHeight = 450,
                                delYn = YnFlag.Const.N,
                                regDate = Date(),
                                modifyDate = Date(),
                                attachType = AttachType.IMG.name
                        ).run {
                            tbReviewAttachFileRepository.save(this)

                            return ReviewImageResponse(
                                    attachSeq = this.attachSeq!!,
                                    uri = result.uri,
                                    width = result.width.toLong(),
                                    height = result.height.toLong()
                            )
                        }
                    }
                }
            } catch (e: IOException) {
                throw ReviewImageUploadFailException()
            } catch (e: Exception) {
                throw ReviewImageUploadFailException()
            }

    @Transactional
    fun profileImageUpload20(request: HttpServletRequest, mId: Long = 0L): UserProfileImageResponse? {
        validatorUtil.validateMIdOrThrowException(mId)

        val tbUser = tbUserRepository.findByMId(mId) ?: throw ReviewNotFoundUserException()

        return try {
            WmpMultipartFileUtils.getResourceFromRequest(request, "file").let { fileResources ->
                val imageUploadInfo = ImageUploadInfo(
                        uploadImageKey = ProfileImage.UPLOAD_IMAGE_KEY,
                        uploadImageValue = ProfileImage.UPLOAD_IMAGE_VALUE,
                        uploadResourceKey = ProfileImage.UPLOAD_RESOURCE_KEY,
                        uploadPath = ProfileImage.UPLOAD_PATH,
                        uploadUniqKey = ProfileImage.UPLOAD_UNIQ_KEY
                )

                uploadToImageOrigin(imageUploadInfo, fileResources[0], mId)?.let { result ->
                    tbUser.profileImageUri = result.uri
                    tbUserRepository.save(tbUser)

                    return UserProfileImageResponse(
                            uri = result.uri,
                            width = result.width.toLong(),
                            height = result.height.toLong()
                    )
                }
            }
        } catch (e: IOException) {
            throw ReviewImageUploadFailException()
        } catch (e: Exception) {
            throw ReviewImageUploadFailException()
        }
    }

    fun uploadToImageOrigin(imageUploadInfo: ImageUploadInfo,
                            fileResource: ByteArrayResource,
                            mId: Long = 0
    ): ImageUploadAWSResponse? {
        try {
            val resources: MultiValueMap<String, Any> = LinkedMultiValueMap()
            // image 서버에서 체크함
            resources.add(imageUploadInfo.uploadImageKey, imageUploadInfo.uploadImageValue)

            // image 서버에서 체크함
            resources.add(imageUploadInfo.uploadResourceKey, fileResource)

            if (mId > 0L) {
                // image 서버에서 이미지 저장할 경로에 사용됨
                resources.add(imageUploadInfo.uploadUniqKey, ReviewCryptoUtil.encrypt(mId))
            }

            // prod 이외의 환경에서는 origin server 가 dev 환경만 있기 때문에 각 front domain 을 분기할 env 추가
            resources.add("env", Env.getEnv(env))

            return resourceClient.postForFileUploadResponseObject(
                    ResourceRouteName.UPLOAD_AWS,
                    resources,
                    imageUploadInfo.uploadPath,
                    object : ParameterizedTypeReference<ImageUploadAWSResponse>() {}
            )
        } catch (e: Exception) {
            throw ReviewImageUploadFailException()
        }
    }
}
