package com.wemakeprice.review.common.integration.deal

import com.fasterxml.jackson.annotation.JsonProperty
import java.math.BigDecimal

class ReviewDealIntegration {

        // 상품정보
        data class ProdDto(
                var prodNo: Long? = null,
                var prodStatus: String? = null,
                var saleStatus: String? = null,
                var prodNm: String? = null,
                var prodType: String? = null,
                var mallType: String? = "NOR",
                var dcateCd: Int? = null,
                var partnerId: String? = null,
                var transType: String? = null,
                var adultLimitYn: String? = null,
                var localLiquorYn: String? = null,
                var dispYn: String? = null,
                var detailType: String? = null,
                var brandNo: Long? = null,
                var makerNo: Long? = null,
                var optSelUseYn: String? = null,
                var optTxtUseYn: String? = null,
                var prodEtcDto: ProdEtcDto? = null,
                var prodSaleDto: ProdSaleDto? = null,
                var prodShipDto: ProdShipDto? = null,
                var prodDescDto: ProdDescDto? = null,
                var prodKeywordDto: ProdKeywordDto? = null,
                var prodOptTitleDto: ProdOptTitleDto? = null,
                var prodOptTextDto: ProdOptTextDto? = null,
                var prodImgDtoList: List<ProdImgDto>? = null,
                var prodOptionValueDtoList: List<ProdOptionValueDto>? = null,
                var prodLabelDtoList: List<ProdLabelDto>? = null,
                var prodFeesDtoList: List<ProdFeesDto>? = null,
                var prodFileDtoList: List<ProdFileDto>? = null,
                var prodNoticeGroupDtoList: List<ProdNoticeGroupDto>? = null,
                var prodCertDtoList: List<ProdCertDto>? = null,
                var removeProdImgNoList: List<String>? = null,
                var removeProdOptionNoList: List<String>? = null,
                var removeProdFileNoList: List<String>? = null,
                var removeProdGnoticeNoList: List<String>? = null,
                var userId: String? = null
        )

        // 상품 기타정보
        data class ProdEtcDto(
                var parallelImportYn: String? = null,
                var mdEmpNo: String? = null,
                var amdEmpNo: String? = null,
                var designerEmpNo: String? = null,
                var photographerEmpNo: String? = null,
                var sellerProdCd: String? = null,
                var epYn: String? = null,
                var contentsMakingType: String? = null,
                var dispOnlyDealYn: String? = null,
                var isbn13: String? = null,
                var isbn10: String? = null,
                var reviewDisp: String? = null
        )

        // 상품 판매정보
        data class ProdSaleDto(
                var salePeriod: String? = null,
                var saleStartDt: String? = null,
                var saleEndDt: String? = null,
                var originPrice: Long? = null,
                var salePrice: Long? = null,
                var taxYn: String? = null,
                var affiPurchaseLimitYn: String? = null,
                var basketLimitYn: String? = null,
                var purchaseMinCount: Int? = 1,
                var purchaseLimitYn: String? = null,
                var purchaseLimitDuration: String? = null,
                var purchaseLimitDay: Int? = null,
                var purchaseLimitCount: Int? = null,
                var refPriceType: String? = null,
                var stockCount: Int? = null,
                var commissionType: String? = null,
                var commissionRate: BigDecimal? = null,
                var commissionPrice: Int? = null,
                var changeStockCount: String? = "N"
        )

        // 상품 배송정보
        data class ProdShipDto(
                var shipPolicyNo: Long? = null,
                var releaseDay: Int? = null,
                var releaseTime: Int? = null,
                var holidayExceptYn: String? = null,
                var claimShipFee: Int? = null,
                var releaseZipcode: String? = null,
                var releaseAddr1: String? = null,
                var releaseAddr2: String? = null,
                var releaseRoadAddr1: String? = null,
                var releaseRoadAddr2: String? = null,
                var returnZipcode: String? = null,
                var returnAddr1: String? = null,
                var returnAddr2: String? = null,
                var returnRoadAddr1: String? = null,
                var returnRoadAddr2: String? = null
        )

        // 상품 상세정보
        data class ProdDescDto(
                var prodDesc: String? = null
        )

        // 상품 검색 키워드
        data class ProdKeywordDto(
                var keywordEp: String? = null,
                var keywordWmp: String? = null
        )

        // 옵션 자재정보 > 선택형옵션 > 옵션타이틀정보
        data class ProdOptTitleDto(
                var optType: String? = null,
                var depth: Int? = null,
                var opt1Title: String? = null,
                var opt2Title: String? = null,
                var opt3Title: String? = null,
                var opt4Title: String? = null,
                var opt5Title: String? = null
        )

        // 옵션 자재정보 > 텍스트형 옵션정보
        data class ProdOptTextDto(
                var optType: String? = null,
                var depth: Int? = null,
                var opt1Title: String? = null,
                var opt2Title: String? = null
        )

        // 상품 이미지정보
        data class ProdImgDto(
                var imgNo: Long? = 0,
                var imgType: String? = null,
                var imgNm: String? = null,
                var imgUrl: String? = null,
                var imgWidth: Int? = 0,
                var imgHeight: Int? = 0,
                var useYn: String? = null,
                var mainYn: String? = null
        )

        // 선택형 옵션정보
        data class ProdOptionValueDto(
                var optNo: Long? = null,
                var opt1Val: String? = null,
                var opt2Val: String? = null,
                var opt3Val: String? = null,
                var opt4Val: String? = null,
                var opt5Val: String? = null,
                var priority: Int? = null,
                var saleStatus: String? = null,
                var dispYn: String? = null,
                var stockCount: Int? = null,
                var sellerOptCd: String? = null,
                var dummyYn: String? = null,
                var useYn: String? = null,
                var optNoList: List<String>? = null
        )

        // 라벨정보
        data class ProdLabelDto(
                var labelNo: Int? = 0,
                var useYn: String? = null
        )

        // 수수료정보
        data class ProdFeesDto(
                var feeType: String? = null,
                var useYn: String? = null,
                var fee: Int? = null
        )

        // 파일정보
        data class ProdFileDto(
                var fileSeq: Long? = 0,
                var filePart: String? = null,
                var fileType: String? = null,
                var fileUrl: String? = null,
                var fileNm: String? = null,
                var useYn: String? = null
        )

        // 부가정보 > 상품별 고시상품군정보
        data class ProdNoticeGroupDto(
                var prodGnoticeNo: Long? = 0,
                var gnoticeNo: Int? = null,
                var useYn: String? = null,
                var prodNoticeDtos: List<ProdNoticeDto>? = null
        )

        // 상품 국가인증정보
        data class ProdCertDto(
                var prodCertSeq: Long? = 0,
                @get:JsonProperty("isCert")
                var isCert: String? = null,
                var certGroup: String? = null,
                var certType: String? = null,
                var certNo: String? = null,
                var useYn: String? = null
        )

        // 부가정보 > 상품정보고시
        data class ProdNoticeDto(
                var noticeNo: Int? = 0,
                var prodDesc: String? = null
        )

}