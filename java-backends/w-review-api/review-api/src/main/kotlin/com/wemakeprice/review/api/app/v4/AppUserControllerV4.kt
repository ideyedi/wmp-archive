package com.wemakeprice.review.api.app.v4

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.api.review.v4.dto.ReviewSaveResponse
import com.wemakeprice.review.api.topic.v4.dto.FilterChipType
import com.wemakeprice.review.api.user.constant.UserConstant
import com.wemakeprice.review.api.user.dto.UserValidResponse
import com.wemakeprice.review.api.user.v4.UserFollowService
import com.wemakeprice.review.api.user.v4.UserServiceV4
import com.wemakeprice.review.api.user.v4.dto.*
import com.wemakeprice.review.common.constants.API_VERSION_4_0
import com.wemakeprice.review.common.dto.DefaultResponse
import com.wemakeprice.review.core.Response
import com.wemakeprice.review.core.exception.ReviewRequireLoginException
import io.swagger.annotations.Api
import io.swagger.annotations.ApiOperation
import io.swagger.annotations.ApiParam
import org.springframework.web.bind.annotation.*
import java.math.BigInteger

@RestController
@RequestMapping("/app/user")
@Api(tags = ["리뷰4.0 - (APP) 유저 도메인 API"], description = "유저 정보를 관리")
class AppUserControllerV4(
        private val userServiceV4: UserServiceV4,
        private val userFollowService: UserFollowService
) {
    private val isApp = true

    @ApiOperation(value = "$API_VERSION_4_0 작성한 후기", notes = "작성한 후기")
    @GetMapping("/$API_VERSION_4_0/review/{mId}", produces = ["application/json"])
    fun getUserReviewList(
            @RequestHeader(name = WmpHeaderKey.MID, required = false)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false)
            headerMId: Long?,

            @PathVariable(name = "mId", required = true)
            @ApiParam(name = "mId", value = "유저 mId", required = true)
            mId: String,

            @RequestParam(name = "lastReviewSeq", required = false, defaultValue = "-1")
            @ApiParam(value = "마지막 리뷰 키", required = false, defaultValue = "-1")
            lastReviewSeq: Long,

            @RequestParam(name = "limit", required = false, defaultValue = "${UserConstant.defaultAppReviewLimit}")
            @ApiParam(value = "리턴 개수", required = false, defaultValue = "${UserConstant.defaultAppReviewLimit}")
            limit: Long,

            @RequestParam(name = "searchType", required = false, defaultValue = "ALL")
            @ApiParam(value = "검색 타입", required = false, defaultValue = "ALL")
            searchType: FilterChipType,

            @RequestParam(name = "searchValue", required = false, defaultValue = "")
            @ApiParam(value = "검색 타입", required = false, defaultValue = "")
            searchValue: String,

            @RequestParam(required = false, defaultValue = "${UserServiceV4.photoReviewOnlyDefault}")
            @ApiParam(name = "photoReviewOnly", required = false, value = "사진/동영상만")
            photoReviewOnly: Boolean
    ) =
            Response(
                    data = userServiceV4.getUserReviewListByLastReviewSeq(headerMId,
                                                                          mId,
                                                                          lastReviewSeq,
                                                                          limit,
                                                                          searchType,
                                                                          searchValue,
                                                                          photoReviewOnly)
            )

    @ApiOperation(value = "$API_VERSION_4_0 작성한 후기", notes = "작성한 후기")
    @GetMapping("/$API_VERSION_4_0/review", produces = ["application/json"])
    fun getUserReviewList(
            @RequestHeader(name = WmpHeaderKey.MID, required = true)
            @ApiParam(name = WmpHeaderKey.MID, required = true, value = "유저 mId")
            headerMId: Long,

            @RequestParam(name = "lastReviewSeq", required = false, defaultValue = "-1")
            @ApiParam(value = "마지막 리뷰 키", required = false, defaultValue = "-1")
            lastReviewSeq: Long,

            @RequestParam(name = "limit", required = false, defaultValue = "${UserConstant.defaultAppReviewLimit}")
            @ApiParam(value = "리턴 개수", required = false, defaultValue = "${UserConstant.defaultAppReviewLimit}")
            limit: Long,

            @RequestParam(name = "searchType", required = false, defaultValue = "ALL")
            @ApiParam(value = "검색 타입", required = false, defaultValue = "ALL")
            searchType: FilterChipType,

            @RequestParam(name = "searchValue", required = false, defaultValue = "")
            @ApiParam(value = "검색 타입", required = false, defaultValue = "")
            searchValue: String,

            @RequestParam(required = false, defaultValue = "${UserServiceV4.photoReviewOnlyDefault}")
            @ApiParam(name = "photoReviewOnly", required = false, value = "사진/동영상만")
            photoReviewOnly: Boolean
    ) =
            Response(
                    data = userServiceV4.getUserReviewListByLastReviewSeq(headerMId,
                                                                          lastReviewSeq,
                                                                          limit,
                                                                          searchType,
                                                                          searchValue,
                                                                          photoReviewOnly)
            )

    @ApiOperation(value = "$API_VERSION_4_0 유저 프로필", notes = "유저 프로필")
    @GetMapping("/$API_VERSION_4_0/profile/{mId}", produces = ["application/json"])
    fun getUserProfileInfo(
            @RequestHeader(name = WmpHeaderKey.MID, required = false)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false)
            headerMId: Long?,

            @PathVariable(name = "mId", required = true)
            @ApiParam(name = "mId", value = "유저 mId", required = true)
            mId: String,

            @RequestParam(name = "lastReviewSeq", required = false, defaultValue = "-1")
            @ApiParam(value = "마지막 리뷰 키", required = false, defaultValue = "-1")
            lastReviewSeq: Long,

            @RequestParam(name = "limit", required = false, defaultValue = "${UserConstant.defaultAppReviewLimit}")
            @ApiParam(value = "리턴 개수", required = false, defaultValue = "${UserConstant.defaultAppReviewLimit}")
            limit: Long
    ) =
            Response(
                    data = userServiceV4.getUserProfileInfoByLastSeq(isApp, mId, headerMId, lastReviewSeq, limit)
            )

    @ApiOperation(value = "$API_VERSION_4_0 유저 프로필", notes = "유저 프로필")
    @GetMapping("/$API_VERSION_4_0/profile", produces = ["application/json"])
    fun getUserProfileInfo(
            @RequestHeader(name = WmpHeaderKey.MID, required = true)
            @ApiParam(name = WmpHeaderKey.MID, required = true, value = "유저 mId")
            headerMId: Long?,

            @RequestParam(name = "lastReviewSeq", required = false, defaultValue = "-1")
            @ApiParam(value = "마지막 리뷰 키", required = false, defaultValue = "-1")
            lastReviewSeq: Long,

            @RequestParam(name = "orderOptNos", required = false)
            @ApiParam(value = "orderOptNo 리스트", required = false)
            orderOptNos: List<BigInteger>?,

            @RequestParam(name = "limit", required = false, defaultValue = "${UserConstant.defaultAppReviewLimit}")
            @ApiParam(value = "리턴 개수", required = false, defaultValue = "${UserConstant.defaultAppReviewLimit}")
            limit: Long
    ): Response<UserProfileInfoV4> {
        if (headerMId == null) {
            throw ReviewRequireLoginException()
        }

        return Response(
                data = userServiceV4.getUserProfileInfoByLastSeq(isApp, headerMId, lastReviewSeq, orderOptNos ?: emptyList(), limit)
        )
    }

    @ApiOperation(value = "$API_VERSION_4_0 유저 정보 수정")
    @PutMapping("/$API_VERSION_4_0/profile")
    fun putUserProfile(
            @RequestHeader(name = WmpHeaderKey.MID, required = true)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
            headerMId: Long?,

            @RequestBody
            @ApiParam(name = "reviewRequest", value = "등록 파라미터", required = true)
            userRequest: UserRequestV4
    ): Response<UserProfileModifyResponseV4> {
        if (headerMId == null) {
            throw ReviewRequireLoginException()
        }

        return Response(
                data = userServiceV4.putUserProfileV4(isApp, headerMId, userRequest)
        )
    }

    @ApiOperation(value = "$API_VERSION_4_0 유저 팔로우", notes = "유저 팔로우")
    @GetMapping("/$API_VERSION_4_0/profile/follow", produces = ["application/json"])
    fun getUserFollowInfo(
            @RequestHeader(name = WmpHeaderKey.MID, required = true)
            @ApiParam(name = WmpHeaderKey.MID, required = true, value = "유저 mId")
            headerMId: Long?
    ): Response<UserFollowListInfo> {
        if (headerMId == null) {
            throw ReviewRequireLoginException()
        }

        return Response(
                data = userServiceV4.getUserFollow(isApp, headerMId)
        )
    }

    @ApiOperation(value = "$API_VERSION_4_0 유저 팔로우", notes = "유저 팔로우")
    @GetMapping("/$API_VERSION_4_0/profile/follow/{mId}", produces = ["application/json"])
    fun getUserFollowInfo(
            @RequestHeader(name = WmpHeaderKey.MID, required = false)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false)
            headerMId: Long?,

            @PathVariable(name = "mId", required = true)
            @ApiParam(name = "mId", value = "유저 mId", required = true)
            mId: String
    ) =
            Response(
                    data = userServiceV4.getUserFollow(isApp, mId, headerMId)
            )

    @ApiOperation(value = "$API_VERSION_4_0 유저 팔로워", notes = "유저 팔로워 리스트 조회")
    @GetMapping("/$API_VERSION_4_0/profile/follow/follower", produces = ["application/json"])
    fun getUserFollowerList(
            @RequestHeader(name = WmpHeaderKey.MID, required = false)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false)
            headerMId: Long?,

            @RequestParam(required = false)
            @ApiParam(name = "lastFollowerSortKey",
                      value = "red_dt + mId 조합으로 만든 key",
                      required = false)
            lastFollowerSortKey: String
    ): Response<UserFollowerResponse> {
        if (headerMId == null) {
            throw ReviewRequireLoginException()
        }

        return Response(
                data = userServiceV4.getUserFollowerList(lastFollowerSortKey, headerMId)
        )
    }

    @ApiOperation(value = "$API_VERSION_4_0 유저 팔로워", notes = "유저 팔로워 리스트 조회")
    @GetMapping("/$API_VERSION_4_0/profile/follow/follower/{mId}", produces = ["application/json"])
    fun getUserFollowerList(
            @RequestHeader(name = WmpHeaderKey.MID, required = false)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false)
            headerMId: Long?,

            @PathVariable(name = "mId", required = true)
            @ApiParam(name = "mId", value = "유저 mId", required = true)
            mId: String,

            @RequestParam(required = false)
            @ApiParam(name = "lastFollowerSortKey",
                      value = "red_dt + mId 조합으로 만든 key",
                      required = false)
            lastFollowerSortKey: String
    ): Response<UserFollowerResponse> {
        if (headerMId == null) {
            throw ReviewRequireLoginException()
        }

        return Response(
                data = userServiceV4.getUserFollowerList(lastFollowerSortKey, mId, headerMId)
        )
    }

    @ApiOperation(value = "$API_VERSION_4_0 유저 프로필", notes = "유저 팔로우")
    @PutMapping("/$API_VERSION_4_0/profile/follow/{mId}")
    fun putUserFollow(
            @RequestHeader(name = WmpHeaderKey.MID, required = false)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false)
            headerMId: Long?,

            @PathVariable(name = "mId", required = true)
            @ApiParam(name = "mId", value = "유저 mId", required = true)
            mId: String
    ): Response<DefaultResponse> {
        if (headerMId == null) {
            throw ReviewRequireLoginException()
        }

        return Response(
                data = userServiceV4.putUserFollow(isApp, mId, headerMId)
        )
    }

    @ApiOperation(value = "$API_VERSION_4_0 유저 프로필", notes = "유저 언팔로우")
    @PutMapping("/$API_VERSION_4_0/profile/unfollow/{mId}")
    fun putUserUnfollow(
            @RequestHeader(name = WmpHeaderKey.MID, required = false)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false)
            headerMId: Long?,

            @PathVariable(name = "mId", required = true)
            @ApiParam(name = "mId", value = "유저 mId", required = true)
            mId: String
    ): Response<DefaultResponse> {
        if (headerMId == null) {
            throw ReviewRequireLoginException()
        }

        return Response(
                data = userServiceV4.putUserUnfollow(isApp, mId, headerMId)
        )
    }

    @ApiOperation(value = "$API_VERSION_4_0 유저 팔로우 최신글 읽음 처리")
    @PutMapping("/$API_VERSION_4_0/follow/{mId}/latestread")
    fun putUserFollowLatestRead(
            @RequestHeader(name = WmpHeaderKey.MID, required = false)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false)
            headerMId: Long?,

            @PathVariable(name = "mId", required = true)
            @ApiParam(name = "mId", value = "암호화된 유저 mId", required = true)
            mId: String
    ): Response<DefaultResponse> {
        if (headerMId == null) {
            throw ReviewRequireLoginException()
        }

        return Response(
                data = userFollowService.putLatestRead(headerMId, mId)
        )
    }

    @ApiOperation(value = "$API_VERSION_4_0 유저 닉네임 유효성 검사")
    @GetMapping("/$API_VERSION_4_0/valid/{nickname}")
    fun getValidNickname(
            @RequestHeader(name = WmpHeaderKey.MID, required = true)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
            headerMId: Long?,

            @PathVariable(required = false)
            @ApiParam(name = "nickname", value = "유저 닉네임", defaultValue = "")
            nickname: String?
    ): Response<UserValidResponse> {
        if (headerMId == null) {
            throw ReviewRequireLoginException()
        }
        userServiceV4.getValidNicknameV4(headerMId, nickname)

        return Response(
            data = UserValidResponse()
        )
    }

    @ApiOperation(value = "$API_VERSION_4_0 로그인 유저 MID")
    @GetMapping("/$API_VERSION_4_0/me")
    fun getMe(
            @RequestHeader(name = WmpHeaderKey.MID, required = true)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
            headerMId: Long?
    ): Response<UserInfoResponse> {
        if (headerMId == null) {
            throw ReviewRequireLoginException()
        }

        return Response(
                data = userServiceV4.getUserInfo(headerMId)
        )
    }

    @ApiOperation(value = "$API_VERSION_4_0 사용자 차단 해제", notes = "사용자 차단 해제")
    @PutMapping("/$API_VERSION_4_0/{mId}/ban/cancel")
    fun putUserBanCancel(
            @RequestHeader(name = WmpHeaderKey.MID, required = true)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
            headerMId: Long,

            @RequestParam(name = "reviewSeq", required = false)
            @ApiParam(value = "리뷰 키", required = false)
            reviewSeq: BigInteger?,

            @PathVariable(name = "mId", required = true)
            @ApiParam(name = "mId", value = "유저 mId", required = true)
            mId: String
    ): Response<ReviewSaveResponse> =
            Response(
                    data = userServiceV4.putUserBanCancel(mId, headerMId, reviewSeq, isApp)
            )
}
