package com.wemakeprice.review.api.app

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.api.ranking.RankingService
import com.wemakeprice.review.core.Response
import io.swagger.annotations.Api
import io.swagger.annotations.ApiOperation
import io.swagger.annotations.ApiParam
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/app/ranking")
@Api(tags = ["리뷰2.0 - (APP) 랭킹 도메인 API"], description = "유저들의 랭킹 데이터")
class AppRankingController(
        private val rankingService: RankingService
) {

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "명예의 전당 기본 데이터", notes = """
        명예의 전당 기본 정보 세트를 반환한다. 반환 데이터에 포함된 [timestamp]의 경우에는 유저 랭킹 목록을 요청할 때 넘겨야 하는 값이다.
        [timestamp]의 경우에는 요청 날짜가 현재 날짜라 하더라도 현재 날짜에 해당하는 유저 랭킹이 산정되지 않았다면 
        어제 날짜의 [timestamp]를 돌려준다.
        
        이 데이터에 포함된 userRanking.items는 1페이지 [limit]에 해당하는 데이터이다.
        [limit]가 명시적으로 주어지지 않으면 기본 100개로 간주한다.
    """)
    @GetMapping("/info")
    fun getUserRankingInfo(@RequestHeader(name = WmpHeaderKey.MID, required = false)
                           @ApiParam(name = WmpHeaderKey.MID, required = false, value = "유저 mId")
                           headerMId: Long?,

                           @RequestParam(required = false, defaultValue = "100")
                           @ApiParam(name = "limit", value = "유저 랭킹 개수",
                                     required = false, defaultValue = "100")
                           limit: Long
    ) = Response(
            data = rankingService.getUserRankingInfoForApp(headerMId, limit)
    )

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "명예의 전당 유저 랭킹 목록", notes = """
        명예의 전당 유저 랭킹 목록을 반환한다. 주어진 [page]의 [limit]만큼 데이터를 반환한다. 
        [page]는 1 이상의 값이며 필수 값이다. [limit]가 명시적으로 주어지지 않으면 기본 100개로 간주한다.
         
        가용 가능한 [page] 개수를 초과하여 요청하면 6103(NOT_VALID_RANGE) 오류 코드가 반환된다. [page]가 0 이하일 경우에도 마차가지이다.
         
        [timestamp]의 경우에는 데이터의 기준이 되는 날짜로 ranking/info를 호출하여 얻을 수 있다.
        유저 랭킹이 산정되는 현재 날짜에 유저 랭킹 데이터가 존재하지 않으면 어제 날짜의 데이터를 반환한다. [timestamp]로 전달된 
        랭킹 일자와 현재 판별된 랭킬 일자 사이에 차이가 나는 경우 6104(NEED_INVALIDATE) 오류 코드가 반환되며, 
        이 경우 클라이언트는 /ranking/info를 다시 호출하고, 목록을 처음부터 다시 표시해줘야 한다.
    """)
    @GetMapping("")
    fun getUserRankings(@RequestHeader(name = WmpHeaderKey.MID, required = false)
                        @ApiParam(name = WmpHeaderKey.MID, required = false, value = "유저 mId")
                        headerMId: Long?,

                        @RequestParam(required = true)
                        @ApiParam(name = "page", value = "페이지", required = true)
                        page: Long,

                        @RequestParam(required = false, defaultValue = "100")
                        @ApiParam(name = "limit", value = "개수", required = false, defaultValue = "100")
                        limit: Long,

                        @RequestParam(required = true)
                        @ApiParam(name = "timestamp", value = "ranking/info를 호출했을 때 받은 타임스탬프", required = true)
                        timestamp: Long
    ) = Response(
            data = rankingService.getUserRankingForApp(headerMId, page, limit, timestamp)
    )

}