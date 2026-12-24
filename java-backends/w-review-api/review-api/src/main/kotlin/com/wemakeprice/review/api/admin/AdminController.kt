package com.wemakeprice.review.api.admin

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.api.config.constants.Constants
import com.wemakeprice.review.api.error.ErrorStatus
import com.wemakeprice.review.api.util.WmpUriUtils
import com.wemakeprice.review.constants.AdminHeaderKey
import com.wemakeprice.review.dto.model.*
import io.swagger.annotations.*
import org.springframework.boot.autoconfigure.EnableAutoConfiguration
import org.springframework.web.bind.annotation.*
import springfox.documentation.swagger2.annotations.EnableSwagger2

@RestController
@EnableSwagger2
@RequestMapping("admin")
@EnableAutoConfiguration
@Api(tags = ["어드민 API"], description = "어드민에서 사용하는 API")
@ApiResponses(value = [
    ApiResponse(code = 401, message = "Unauthorized", response = ErrorStatus::class),
    ApiResponse(code = 404, message = "Not Found"),
    ApiResponse(code = 500, message = "Failure")
])
class AdminController(
        private val adminService: AdminService
) {

    @ApiResponses(value = [ApiResponse(code = 200,
                                       message = "Success",
                                       response = ReviewAdminRegistedView::class)])
    @RequestMapping(method = [RequestMethod.GET],
                    path = ["/registered"],
                    produces = ["application/json"])
    @ApiOperation(value = "등록된 구매후기 목록", notes = "구매후기 조회 화면 출력")
    fun adminProdInfoReviewList(
            @RequestHeader(name = AdminHeaderKey.EMPLOYEE_NUMBER, defaultValue = "")
            empNo: String?,
            param: AdminSearchParam?
    ): ReviewAdminRegistedView {
        return adminService.getAdminReviewList(param!!)
    }

    //구매후기 히스토리
    @ApiResponses(value = [ApiResponse(code = 200,
                                       message = "Success",
                                       response = ReviewAdminRegistedHistoryView::class)])
    @RequestMapping(method = [RequestMethod.GET],
                    path = ["/registered/{reviewSeq}/history"],
                    produces = ["application/json"])
    @ApiOperation(value = "구매후기 전시상태 변경 히스토리 목록", notes = "구매후기 전시상태 변경 히스토리 팝업 출력")
    fun adminProdInfoReviewHistoryList(
            @RequestHeader(name = AdminHeaderKey.EMPLOYEE_NUMBER, defaultValue = "")
            empNo: String?,
            @PathVariable
            @ApiParam(name = "reviewSeq", value = "구매후기 SEQ", required = true) reviewSeq: Long?
    ): ReviewAdminRegistedHistoryView {
        return adminService.getAdminReviewHistoryList(reviewSeq)
    }

    @ApiResponses(value = [ApiResponse(code = 200,
                                       message = "Success",
                                       response = ReviewAdminReportedView::class)])
    @RequestMapping(method = [RequestMethod.GET],
                    path = ["/reported"],
                    produces = ["application/json"])
    @ApiOperation(value = "신고된 구매후기 목록", notes = "구매후기 조회 화면 출력")
    fun adminReportReviewList(
            @RequestHeader(name = AdminHeaderKey.EMPLOYEE_NUMBER, defaultValue = "")
            empNo: String?,

            @RequestParam(name = "startDate")
            @ApiParam(value = "작성기간 시작(ex - '20160101')", required = true)
            startDate: String?,

            @RequestParam(name = "endDate")
            @ApiParam(value = "작성기간 끝(ex - '20160101')", required = true)
            endDate: String?,

            @RequestParam(name = "reportTypeCd", required = false)
            @ApiParam(value = "신고유형코드") reportTypeCd: String?,

            @RequestParam(name = "searchKey", required = false)
            @ApiParam(value = "상세검색(null or '' or '0' = all, '1' = report mid, '2' = prodNo, '3' = reviewMId, '4' = 신고번호, '5' = reviewSeq, '6' = orderNo")
            searchKey: String?,

            @RequestParam(name = "searchValue", required = false)
            @ApiParam(value = "검색 값") searchValue: String?,

            @RequestParam(name = "viewStatus", required = false)
            @ApiParam(value = "전시 상태(null or '' or '0' = all, '1' = 노출, '2' = 삭제, '3' = 블라인드, '4' = 노출중지")
            viewStatus: String?,

            @RequestParam(name = "page", required = false)
            @ApiParam(value = "현재 페이지") page: Int?,

            @RequestParam(name = "limit", required = false)
            @ApiParam(value = "페이지당 출력 개수") limit: Int?,

            @RequestParam(name = "excel", required = false)
            @ApiParam(value = "엑셀 다운로드 여부(null or '' or '0' = 엑셀 아님, '1' = 엑셀 다운로드)")
            excel: String?
    ): ReviewAdminReportedView {
        return AdminReportSearchParam().apply {
            this.empNo = empNo
            this.startDate = startDate
            this.endDate = endDate
            this.reportTypeCd = if (reportTypeCd.isNullOrEmpty()) 0 else reportTypeCd.toInt()
            this.searchKey = if (searchKey.isNullOrEmpty()) 0 else searchKey.toInt()
            this.searchValue = if (searchValue.isNullOrEmpty()) "" else searchValue
            this.viewStatus = if (viewStatus.isNullOrEmpty()) 0 else viewStatus.toInt()
            this.page = page ?: 1
            this.limit = limit ?: Constants.ADMIN_REVIEW_LIMIT
            this.excel = if (excel.isNullOrEmpty()) 0 else excel.toInt()
        }.let {
            adminService.getAdminReviewReportedList(it)
        }
    }

    @ApiResponses(value = [ApiResponse(code = 200,
                                       message = "Success",
                                       response = DefaultJsonView::class)])
    @RequestMapping(method = [RequestMethod.POST],
                    path = ["/review/modify"],
                    produces = ["application/json"])
    @ApiOperation(value = "구매후기 상세에서 저장 처리", notes = "블라인드 요청 처리, 전시상태 변경 처리")
    @ResponseBody
    fun blindRequestApproval(
            @RequestHeader(name = AdminHeaderKey.EMPLOYEE_NUMBER, defaultValue = "")
            empNo: String?,
            @RequestHeader(name = AdminHeaderKey.EMPLOYEE_NAME, defaultValue = "")
            empNm: String?,
            @RequestHeader(name = AdminHeaderKey.EMPLOYEE_EMAIL, defaultValue = "")
            empEmail: String?,
            @RequestBody reviewAdminModifyParam: ReviewAdminModifyParam
    ): DefaultJsonView {
        return reviewAdminModifyParam.apply {
            this.empNo = empNo
            this.empNm = WmpUriUtils.decode(empNm)
            this.empEmail = empEmail
        }.let {
            adminService.modifyReviewDetail(it)
        }.let { result ->
            DefaultJsonView().apply {
                data = result
            }
        }
    }

    @ApiResponses(value = [ApiResponse(code = 200,
                                       message = "Success",
                                       response = ReviewInfo::class)])
    @RequestMapping(method = [RequestMethod.GET],
                    path = ["/detail/{reviewSeq}"],
                    produces = ["application/json"])
    @ApiOperation(value = "구매후기 정보 및 팝업 정보.", notes = "구매후기의 상세 정보 반환")
    fun reviewSnsInfo(
            @RequestHeader(name = WmpHeaderKey.MID,
                           defaultValue = "0",
                           required = false) mId: Long,
            @PathVariable
            @ApiParam(name = "reviewSeq", value = "구매후기 SEQ", required = true) reviewSeq: Long?
    ): ReviewInfo {
        return ReviewInfo().apply {
            setData(adminService.getReviewInfo(ReviewSnsInfoParam(reviewSeq).apply { this.mId = mId }))
        }
    }
}