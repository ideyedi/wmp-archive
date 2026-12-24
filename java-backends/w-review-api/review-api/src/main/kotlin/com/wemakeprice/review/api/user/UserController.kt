package com.wemakeprice.review.api.user

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.api.attachfile.ImageService
import com.wemakeprice.review.api.user.constant.UserConstant.defaultWebReviewLimit
import com.wemakeprice.review.api.user.constant.UserConstant.defaultWebWritableLimit
import com.wemakeprice.review.api.user.dto.*
import com.wemakeprice.review.api.user.enums.UserProfileKey
import com.wemakeprice.review.common.constants.API_VERSION_2_2
import com.wemakeprice.review.core.Response
import io.swagger.annotations.Api
import io.swagger.annotations.ApiOperation
import io.swagger.annotations.ApiParam
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import javax.servlet.http.HttpServletRequest

@RestController
@RequestMapping("/user")
@Api(tags = ["리뷰2.0 - 유저 도메인 API"], description = "유저 정보를 관리")
class UserController(
        private val userService: UserService,
        private val imageService: ImageService
) {
    private val isApp = false

    @ApiOperation(value = "유저 닉네임 유효성 검사")
    @GetMapping(value = ["/valid/{nickname}", "/valid"], produces = ["application/json"])
    fun getValidNickname(
            @RequestHeader(name = WmpHeaderKey.MID, required = true)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
            headerMId: Long,

            @PathVariable(required = false)
            @ApiParam(name = "nickname", value = "유저 닉네임", defaultValue = "")
            nickname: String?
    ): Response<UserValidResponse> {
        userService.validNickname(headerMId, nickname)

        return Response(
                data = UserValidResponse()
        )
    }

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "작성가능 후기", notes = "작성가능 후기")
    @GetMapping("/product/writable", produces = ["application/json"])
    fun getUserWritableProductList(
            @RequestHeader(name = WmpHeaderKey.MID, required = true)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
            headerMId: Long,

            @RequestParam(name = "page", required = false, defaultValue = "1")
            @ApiParam(value = "페이지", required = false, defaultValue = "1")
            page: Long,

            @RequestParam(name = "limit", required = false, defaultValue = "$defaultWebWritableLimit")
            @ApiParam(value = "리턴 개수", required = false, defaultValue = "$defaultWebWritableLimit")
            limit: Long
    ): Response<UserWritableProductList> =
            Response(
                    data = userService.getUserWritableProductListByPage(headerMId, page, limit)
            )

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "작성한 후기", notes = "작성한 후기")
    @GetMapping("/review/{mId}", produces = ["application/json"])
    fun getUserReviewList(
            @RequestHeader(name = WmpHeaderKey.MID, required = false)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false)
            headerMId: Long?,

            @PathVariable(name = "mId", required = true)
            @ApiParam(name = "mId", value = "유저 mId", required = true)
            mId: String,

            @RequestParam(name = "page", required = false, defaultValue = "1")
            @ApiParam(value = "페이지", required = false, defaultValue = "1")
            page: Long,

            @RequestParam(name = "limit", required = false, defaultValue = "$defaultWebReviewLimit")
            @ApiParam(value = "리턴 개수", required = false, defaultValue = "$defaultWebReviewLimit")
            limit: Long
    ): Response<UserReviewList> =
            Response(
                    data = userService.getUserReviewListByPage(mId, page, limit)
            )

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "작성한 후기", notes = "작성한 후기")
    @GetMapping("/review", produces = ["application/json"])
    fun getUserReviewList(
            @RequestHeader(name = WmpHeaderKey.MID, required = true)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
            headerMId: Long,

            @RequestParam(name = "page", required = false, defaultValue = "1")
            @ApiParam(value = "페이지", required = false, defaultValue = "1")
            page: Long,

            @RequestParam(name = "limit", required = false, defaultValue = "$defaultWebReviewLimit")
            @ApiParam(value = "리턴 개수", required = false, defaultValue = "$defaultWebReviewLimit")
            limit: Long
    ): Response<UserReviewList> =
            Response(
                    data = userService.getUserReviewListByPage(headerMId, page, limit)
            )

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "유저 프로필", notes = "유저 프로필")
    @GetMapping("/profile/{mId}", produces = ["application/json"])
    fun getUserProfileInfo(
            @RequestHeader(name = WmpHeaderKey.MID, required = false)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false)
            headerMId: Long?,

            @PathVariable("mId", required = true)
            @ApiParam(name = "mId", value = "유저 mId (base64 encoded)", required = true)
            mId: String,

            @RequestParam(name = "reviewPage", required = false, defaultValue = "1")
            @ApiParam(value = "작성한 리뷰 페이지", required = false, defaultValue = "1")
            reviewPage: Long,

            @RequestParam(name = "writableProductPage", required = false, defaultValue = "1")
            @ApiParam(value = "작성 가능한 리뷰 페이지", required = false, defaultValue = "1")
            writableProductPage: Long,

            @RequestParam(name = "limit", required = false)
            @ApiParam(value = "리턴 개수", required = false)
            limit: Long?
    ): Response<UserProfileInfo> =
            Response(
                    data = userService.getUserProfileInfoByPage(mId, headerMId, reviewPage, writableProductPage, limit)
            )

    @ApiOperation(value = "유저 프로필 특정 항목", notes = "유저 프로필 특정 항목")
    @GetMapping("/profile/{mId}/{userProfileKey}", produces = ["application/json"])
    fun getUserProfileInfoByKey(
            @PathVariable("mId", required = true)
            @ApiParam(name = "mId", value = "유저 mId", required = true)
            mId: Long,

            @PathVariable("userProfileKey", required = true)
            @ApiParam(name = "userProfileKey", value = "유저 정보 중 필요한 값의 키", required = true)
            userProfileKey: UserProfileKey
    ): Response<Any> =
            Response(
                    data = userService.getUserProfileInfoByKey(mId, userProfileKey)
            )

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "유저 프로필", notes = "유저 프로필")
    @GetMapping("/profile", produces = ["application/json"])
    fun getUserProfileInfo(
            @RequestHeader(name = WmpHeaderKey.MID, required = true)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
            headerMId: Long,

            @RequestParam(name = "reviewPage", required = false, defaultValue = "1")
            @ApiParam(value = "작성한 리뷰 페이지", required = false, defaultValue = "1")
            reviewPage: Long,

            @RequestParam(name = "writableProductPage", required = false, defaultValue = "1")
            @ApiParam(value = "작성 가능한 리뷰 페이지", required = false, defaultValue = "1")
            writableProductPage: Long,

            @RequestParam(name = "limit", required = false)
            @ApiParam(value = "리턴 개수", required = false)
            limit: Long?
    ): Response<UserProfileInfo> =
            Response(
                    data = userService.getUserProfileInfoByPage(headerMId, reviewPage, writableProductPage, limit)
            )

    @ApiOperation(value = "유저 작성 가능한 구매후기 개수")
    @GetMapping("/product/writable/count")
    fun getUserWritableProductCount(
            @RequestHeader(name = WmpHeaderKey.MID, required = true)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
            headerMId: Long
    ): Response<Long> =
            Response(
                    data = userService.getUserWritableProductCount(headerMId)
            )

    @ApiOperation(value = "유저 구매후기 개수")
    @GetMapping("/review/count")
    fun getUserReviewCount(
            @RequestHeader(name = WmpHeaderKey.MID, required = true)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
            headerMId: Long
    ): Response<Long> =
            Response(
                    data = userService.getUserReviewCount(headerMId)
            )

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "유저 정보 수정")
    @PutMapping("/profile/modify")
    fun putUserProfile(
            @RequestHeader(name = WmpHeaderKey.MID, required = true)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
            headerMId: Long,

            @RequestBody
            @ApiParam(name = "reviewRequest", value = "등록 파라미터", required = true)
            userRequest: UserRequest
    ): Response<UserProfileModifyResponse> =
            Response(
                    data = userService.putUserProfile(isApp, headerMId, userRequest)
            )

    @ApiOperation(value = "유저 프로파일 이미지 업로드")
    @PostMapping("/profile/image")
    fun imageUpload(
            request: HttpServletRequest,
            @RequestHeader(name = WmpHeaderKey.MID, required = true)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
            headerMId: Long,

            @RequestParam(name = "file")
            @ApiParam(value = "이미지 파일") file: MultipartFile
    ): Response<UserProfileImageResponse> =
            Response(
                    data = imageService.profileImageUpload20(request, headerMId)
            )

    @ApiOperation(value = "$API_VERSION_2_2 WStyle App 마이페이지내 작성 가능한 구매후기 개수와 프로필이미지")
    @GetMapping("/$API_VERSION_2_2/wstyle/mypage/info", produces = ["application/json"])
    fun getWritableCountAndProfileImg(
            @RequestHeader(name = WmpHeaderKey.MID, required = true)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
            headerMId: Long
    ): Response<UserWStyle> =
            Response(
                    data = userService.getWritableCountAndProfileImg(headerMId)
            )
}
