package com.wemakeprice.review.api.app.v4

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.api.review.dto.ReportRequest
import com.wemakeprice.review.api.review.v4.ReplyService
import com.wemakeprice.review.api.review.v4.dto.ReplyRequest
import com.wemakeprice.review.common.constants.API_VERSION_4_0
import com.wemakeprice.review.core.Response
import io.swagger.annotations.Api
import io.swagger.annotations.ApiOperation
import io.swagger.annotations.ApiParam
import org.springframework.web.bind.annotation.*
import java.math.BigInteger

@RestController
@RequestMapping("/app/reply")
@Api(tags = ["리뷰4.0 - (APP) 댓글/대댓글 도메인 API"], description = "댓글 대댓글 데이터를 관리")
class AppReplyController(
        private val replyService: ReplyService
) {
    private val isApp = true

    @ApiOperation(value = "$API_VERSION_4_0 피드에 대한 댓글 대댓글 조회")
    @GetMapping("/$API_VERSION_4_0/review/{reviewSeq}")
    fun getReplyList(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                     @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                     mId: Long,

                     @PathVariable
                     @ApiParam(name = "reviewSeq", value = "리뷰 번호", required = true)
                     reviewSeq: BigInteger,

                     @RequestParam
                     @ApiParam(name = "lastReplySeq", value = "마지막으로 읽은 댓글 번호", required = false, defaultValue = "0")
                     lastReplySeq: BigInteger,

                     @RequestParam
                     @ApiParam(name = "lastReReplySeq", value = "마지막으로 읽은 대댓글 번호", required = false, defaultValue = "0")
                     lastReReplySeq: BigInteger,

                     @RequestParam
                     @ApiParam(name = "limit", value = "제한 갯수", required = false, defaultValue = "20")
                     limit: Int
    ) = Response(
            data = replyService.getReplyList(reviewSeq, mId, lastReplySeq, lastReReplySeq, limit)
    )

    @ApiOperation(value = "$API_VERSION_4_0 피드에 대한 댓글 작성")
    @PostMapping("/$API_VERSION_4_0/review/{reviewSeq}")
    fun postReply(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                  @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                  mId: Long,

                  @PathVariable
                  @ApiParam(name = "reviewSeq", value = "리뷰 번호", required = true)
                  reviewSeq: BigInteger,

                  @RequestBody
                  @ApiParam(name = "replyRequest", value = "댓글 내용", required = true)
                  replyRequest: ReplyRequest
    ) = Response(
            data = replyService.postReply(reviewSeq, mId, replyRequest)
    )

    @ApiOperation(value = "$API_VERSION_4_0 피드댓글에 대한 대댓글 작성")
    @PostMapping("/$API_VERSION_4_0/{replySeq}")
    fun postReReply(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                    @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                    mId: Long,

                    @PathVariable
                    @ApiParam(name = "replySeq", value = "댓글 번호", required = true)
                    replySeq: BigInteger,

                    @RequestBody
                    @ApiParam(name = "replyRequest", value = "대댓글 내용", required = true)
                    replyRequest: ReplyRequest
    ) = Response(
            data = replyService.postReReply(mId, replyRequest, replySeq)
    )

    @ApiOperation(value = "$API_VERSION_4_0 피드에 대한 댓글 삭제")
    @DeleteMapping("/$API_VERSION_4_0/{replySeq}")
    fun deleteReply(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                    @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                    mId: Long,

                    @PathVariable
                    @ApiParam(name = "replySeq", value = "댓글 번호", required = true)
                    replySeq: BigInteger
    ) = Response(
            data = replyService.deleteReply(mId, replySeq)
    )

    @ApiOperation(value = "$API_VERSION_4_0 피드에 대한 댓글 대댓글 좋아요")
    @PutMapping("/$API_VERSION_4_0/{replySeq}/helpful")
    fun putHelpfulReply(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                        @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                        mId: Long,

                        @PathVariable
                        @ApiParam(name = "replySeq", value = "댓글 번호", required = true)
                        replySeq: BigInteger
    ) = Response(
            data = replyService.putHelpfulReply(replySeq, mId)
    )

    @ApiOperation(value = "$API_VERSION_4_0 댓글/답글 신고")
    @PostMapping("/$API_VERSION_4_0/{replySeq}/report")
    fun postReplyReport(@RequestHeader(name = WmpHeaderKey.MID, required = true)
                        @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
                        mId: Long,

                        @PathVariable
                        @ApiParam(name = "replySeq", value = "댓글/답글 번호", required = true)
                        replySeq: BigInteger,

                        @RequestBody
                        @ApiParam(name = "reportRequest", value = "신고 파라미터", required = true)
                        reportRequest: ReportRequest
    ) =
            Response(
                    data = replyService.postReplyReport(mId, replySeq, reportRequest)
            )

    @ApiOperation(value = "$API_VERSION_4_0 댓글/답글 신고 해제")
    @PutMapping("/$API_VERSION_4_0/{replySeq}/report/cancel")
    fun putReplyReportCancel(@RequestHeader(name = WmpHeaderKey.MID, required = true)
                             @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
                             mId: Long,

                             @PathVariable
                             @ApiParam(name = "replySeq", value = "댓글/답글 번호", required = true)
                             replySeq: BigInteger
    ) =
            Response(
                    data = replyService.putReplyReportCancel(mId, replySeq, isApp)
            )
}