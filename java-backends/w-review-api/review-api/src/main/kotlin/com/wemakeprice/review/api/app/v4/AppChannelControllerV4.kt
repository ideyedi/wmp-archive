package com.wemakeprice.review.api.app.v4

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.api.channel.ChannelService
import com.wemakeprice.review.api.topic.v4.TopicServiceV4
import com.wemakeprice.review.api.topic.v4.dto.FilterChipType
import com.wemakeprice.review.api.user.v4.UserFollowService
import com.wemakeprice.review.common.constants.API_VERSION_4_0
import com.wemakeprice.review.common.constants.TopicConstant
import com.wemakeprice.review.core.Response
import io.swagger.annotations.Api
import io.swagger.annotations.ApiOperation
import io.swagger.annotations.ApiParam
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/app/channel")
@Api(tags = ["리뷰4.0 - (APP) 채널 메인 API"], description = "채널 메인")
class AppChannelControllerV4(
        private val topicServiceV4: TopicServiceV4,
        private val userFollowService: UserFollowService,
        private val channelService: ChannelService
) {
    private val isApp = true

    @ApiOperation(value = "$API_VERSION_4_0 채널 메인")
    @GetMapping("/$API_VERSION_4_0/main")
    fun getChannelMain(
            @RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
            headerMId: Long,

            @RequestParam(required = false, defaultValue = "0")
            @ApiParam(value = "토픽 코드", required = false, defaultValue = "0")
            topicCd: Long,

            @RequestParam(required = false, defaultValue = "0")
            @ApiParam(value = "마지막 리뷰 키", required = false, defaultValue = "0")
            lastReviewSeq: Long,

            @RequestParam(required = false, defaultValue = "${TopicConstant.defaultAppTopicFeedLimit}")
            @ApiParam(value = "리턴 개수", required = false, defaultValue = "${TopicConstant.defaultAppTopicFeedLimit}")
            limit: Long,

            @RequestParam(required = false, defaultValue = "ALL")
            @ApiParam(value = "마지막 리뷰 키", required = false, defaultValue = "ALL")
            filterChipType: FilterChipType,

            @RequestParam(required = false, defaultValue = "true")
            @ApiParam(name = "photoReviewOnly",
                      value = "포토 리뷰만",
                      required = false)
            photoReviewOnly: Boolean
    ) = Response(
            data = channelService.getChannelMain(headerMId,
                                                 topicCd,
                                                 lastReviewSeq,
                                                 limit,
                                                 filterChipType,
                                                 photoReviewOnly,
                                                 isApp)
    )

    @ApiOperation(value = "$API_VERSION_4_0 채널 메인")
    @GetMapping("/$API_VERSION_4_0/feeds")
    fun getChannelTopicFeedList(
            @RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
            headerMId: Long,

            @RequestParam(required = false, defaultValue = "0")
            @ApiParam(value = "토픽 코드", required = false, defaultValue = "0")
            topicCd: Long,

            @RequestParam(required = false, defaultValue = "0")
            @ApiParam(value = "마지막 리뷰 키", required = false, defaultValue = "0")
            lastReviewSeq: Long,

            @RequestParam(required = false, defaultValue = "${TopicConstant.defaultAppTopicFeedLimit}")
            @ApiParam(value = "리턴 개수", required = false, defaultValue = "${TopicConstant.defaultAppTopicFeedLimit}")
            limit: Long,

            @RequestParam(required = false, defaultValue = "ALL")
            @ApiParam(value = "마지막 리뷰 키", required = false, defaultValue = "ALL")
            filterChipType: FilterChipType,

            @RequestParam(required = false, defaultValue = "true")
            @ApiParam(name = "photoReviewOnly",
                      value = "포토 리뷰만",
                      required = false)
            photoReviewOnly: Boolean
    ) = Response(
            data = topicServiceV4.getTopicFeedListByLastSeq(headerMId,
                                                            topicCd,
                                                            lastReviewSeq,
                                                            limit,
                                                            filterChipType,
                                                            photoReviewOnly,
                                                            isApp)
    )

    @ApiOperation(value = "$API_VERSION_4_0 채널 메인 - 팔로우 리스트")
    @GetMapping("/$API_VERSION_4_0/followings")
    fun getChannelFollowings(
            @RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
            headerMId: Long
    ) = Response(
            data = userFollowService.getChannelFollowings(headerMId, true)
    )
}