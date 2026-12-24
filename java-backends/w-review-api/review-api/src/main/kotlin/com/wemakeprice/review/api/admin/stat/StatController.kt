package com.wemakeprice.review.api.admin.stat

import com.wemakeprice.review.api.admin.stat.dto.StatWeeklyResult
import com.wemakeprice.review.api.error.ErrorStatus
import com.wemakeprice.review.core.Response
import io.swagger.annotations.*
import org.springframework.boot.autoconfigure.EnableAutoConfiguration
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestMethod
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import springfox.documentation.swagger2.annotations.EnableSwagger2
import java.time.LocalDate

@RestController
@EnableSwagger2
@RequestMapping("admin/stat")
@EnableAutoConfiguration
@Api(tags = ["어드민 API - 통계"], description = "통계 API")
@ApiResponses(value = [
    ApiResponse(code = 401, message = "Unauthorized", response = ErrorStatus::class),
    ApiResponse(code = 404, message = "Not Found"),
    ApiResponse(code = 500, message = "Failure")
])
class StatController(
        private val statService: StatService
) {
    @RequestMapping(method = [RequestMethod.GET], path = ["/weekly"], produces = ["application/json"])
    @ApiOperation(value = "구매후기 주간 지표", notes = "구매후기 주간 지표 조회")
    fun weekly(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            @ApiParam(name = "startDate", value = "집계 시작 날짜", required = false)
            startDate: LocalDate?,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            @ApiParam(name = "endDate", value = "집계 종료 날짜", required = false)
            endDate: LocalDate?
    ): Response<List<StatWeeklyResult>> {
        return Response(
                data = statService.getWeekly(startDate, endDate)
        )
    }
}