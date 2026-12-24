package com.wemakeprice.review.api.partner

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.api.config.constants.Constants
import com.wemakeprice.review.api.util.WmpUriUtils
import com.wemakeprice.review.common.ResourceConverter.Companion.toResponseObject
import com.wemakeprice.review.constants.AdminHeaderKey
import com.wemakeprice.review.dto.model.*
import io.swagger.annotations.*
import org.springframework.boot.autoconfigure.EnableAutoConfiguration
import org.springframework.util.StringUtils
import org.springframework.web.bind.annotation.*
import springfox.documentation.swagger2.annotations.EnableSwagger2
import java.io.UnsupportedEncodingException
import java.net.URLDecoder

@RestController
@EnableSwagger2
@RequestMapping("biz")
@EnableAutoConfiguration
@Api(tags = ["파트너 API"], description = "파트너에서 사용하는 API")
class PartnerController(
        private val partnerService: PartnerService
) {
    /**
     * 파트너 구매후기 목록 조회
     *
     * @param companyId
     * @param mId
     * @param startDate
     * @param endDate
     * @param blindRequestStatus
     * @param searchKey
     * @param searchValue
     * @param page
     * @param limit
     * @param excel
     * @return
     */
    @ApiResponses(value = [ApiResponse(code = 200,
                                       message = "Success",
                                       response = ReviewBizReviewListView::class)])
    @RequestMapping(method = [RequestMethod.GET],
                    path = ["/list/{companyId}"],
                    produces = ["application/json"])
    @ApiOperation(value = "비즈 구매후기 검색 목록", notes = "구매후기 목록 출력")
    fun adminProdInfoReviewList(
            @PathVariable
            @ApiParam(name = "companyId", value = "업체 ID", required = true)
            companyId: String?,

            @RequestHeader(name = WmpHeaderKey.MID, defaultValue = "0") mId: Long,

            @RequestParam(name = "startDate")
            @ApiParam(value = "작성기간 시작(ex - '20160101')", required = true)
            startDate: String?,

            @RequestParam(name = "endDate")
            @ApiParam(value = "작성기간 끝(ex - '20160101')", required = true)
            endDate: String?,

            @RequestParam(name = "blindRequestStatus", defaultValue = "0")
            @ApiParam(value = "블라인드 상태 코드 ( 1:'미신청', 2:'신청', 3:'반려', 4:'승인', 5:'미신청'-반려상태에서 노출여부 Y로 수정한 경우 )",
                      required = true) blindRequestStatus: String?,

            @RequestParam(name = "searchKey", required = false)
            @ApiParam(value = "상세검색(null or '' or '0' = all, '1' = prodNo, '2' = 작성자 mid, '3' = orderNo, '4' = prodNm, '5' = 작성자 ID")
            searchKey: String,

            @RequestParam(name = "searchValue", required = false)
            @ApiParam(value = "검색 값") searchValue: String?,

            @RequestParam(name = "page", required = false)
            @ApiParam(value = "현재 페이지") page: Int?,

            @RequestParam(name = "limit", required = false)
            @ApiParam(value = "페이지당 출력 개수") limit: Int?,

            @RequestParam(name = "excel", required = false)
            @ApiParam(value = "엑셀 다운로드 여부(null or '' or '0' = 엑셀 아님, '1' = 엑셀 다운로드)")
            excel: String
    ): ReviewBizReviewListView {
        return BizSearchParam().apply {
            this.mId = mId
            this.companyId = companyId
            this.startDate = startDate
            this.endDate = endDate
            this.searchKey = if (StringUtils.isEmpty(searchKey)) 0 else searchKey.toInt()
            this.searchValue = if (StringUtils.isEmpty(searchValue)) "" else searchValue
            this.searchValue = WmpUriUtils.decode(this.searchValue)
            this.blindRequestStatus = blindRequestStatus
            this.page = page ?: 1
            this.limit = limit ?: Constants.BIZ_REVIEW_LIMIT
            this.excel = if (StringUtils.isEmpty(excel)) 0 else excel.toInt()
        }.let {
            partnerService.getBizReviewList(it)
        }
    }


    /**
     * 파트너 구매후기 블라인드 요청 조회
     *
     * @param mId
     * @param reviewSeq
     * @return
     */
    @ApiResponses(value = [ApiResponse(code = 200,
                                       message = "Success",
                                       response = DefaultJsonView::class)])
    @RequestMapping(method = [RequestMethod.GET],
                    path = ["/request/blind/last"],
                    produces = ["application/json"])
    @ApiOperation(value = "파트너 구매후기 블라인드 요청 조회", notes = "구매후기 블라인드 요청 조회")
    fun searchRequestBlind(
            @RequestHeader(name = WmpHeaderKey.MID, defaultValue = "0") mId: Long,

            @RequestParam(name = "reviewSeq") reviewSeq: Long?
    ): Any? {
        return BlindRequestParam(reviewSeq).let {
            partnerService.getLastRequestBlind(it)
        }.let {
            toResponseObject(it)
        }
    }


    /**
     * 파트너 구매후기 블라인드 요청
     *
     * @param mId
     * @param companyId
     * @param companyName
     * @param param
     * @return
     * @throws UnsupportedEncodingException
     */
    @ApiResponses(value = [ApiResponse(code = 200,
                                       message = "Success",
                                       response = DefaultJsonView::class)])
    @RequestMapping(method = [RequestMethod.POST],
                    path = ["/request/blind"],
                    produces = ["application/json"])
    @ApiOperation(value = "파트너 구매후기 블라인드 요청", notes = "구매후기 블라인드 요청")
    @Throws(
            UnsupportedEncodingException::class)
    fun requestBlind(
            @RequestHeader(name = WmpHeaderKey.MID, defaultValue = "0") mId: Long,

            @RequestHeader(name = AdminHeaderKey.COMPANY_ID, defaultValue = "")
            companyId: String?,

            @RequestHeader(name = AdminHeaderKey.COMPANY_NAME, defaultValue = "")
            companyName: String?,

            @RequestBody @ApiParam(value = "블라인드 요청 사유")
            param: BlindRequestParam
    ): DefaultJsonView {
        param.apply {
            this.companyId = companyId
            this.companyName = URLDecoder.decode(companyName, "UTF-8")
            this.mId = mId
        }.let {
            partnerService.requestBlind(it)
        }
        return DefaultJsonView().apply {
            this.data = "success"
        }
    }


    /**
     * 구매후기 SNS 정보 및 팝업 정보 조회
     *
     * @param mId
     * @param reviewSeq
     * @return
     */
    @ApiResponses(value = [ApiResponse(code = 200,
                                       message = "Success",
                                       response = ReviewInfo::class)])
    @RequestMapping(method = [RequestMethod.GET],
                    path = ["/detail/{reviewSeq}"],
                    produces = ["application/json"])
    @ApiOperation(value = "구매후기 SNS 정보 및 팝업 정보.",
                  notes = "구매후기의 SNS 공유 및 구매후기의 팝업을 띄우기 위한 구매후기 정보들을 반환.")
    fun reviewSnsInfo(
            @RequestHeader(name = WmpHeaderKey.MID,
                           defaultValue = "0",
                           required = false) mId: Long,
            @PathVariable
            @ApiParam(name = "reviewSeq", value = "구매후기 SEQ", required = true) reviewSeq: Long?
    ): ReviewInfo {
        return ReviewInfo().apply {
            this.setData(
                    ReviewSnsInfoParam(reviewSeq).apply {
                        this.mId = mId
                    }.let {
                        partnerService.getReviewInfo(it)
                    }
            )
        }
    }
}