package com.wemakeprice.review.api.pc.controller;

import com.wemakeprice.review.api.config.constants.Constants;
import com.wemakeprice.review.api.error.ErrorStatus;
import com.wemakeprice.review.api.service.DealProdInfoService;
import com.wemakeprice.review.dto.model.ProdInfoParam;
import com.wemakeprice.review.dto.model.view.PcProdInfoReviewTabList;
import io.swagger.annotations.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.servlet.http.HttpServletRequest;

@Slf4j
@RestController
@EnableSwagger2
@EnableAutoConfiguration
@Api(tags = "(Deprecated)", description = "삭제예정이며 더이상 지원하지 않습니다.")
@ApiResponses(value = {
        @ApiResponse(code = 401, message = "Unauthorized", response = ErrorStatus.class),
        @ApiResponse(code = 404, message = "Not Found"),
        @ApiResponse(code = 500, message = "Failure")
}
)
public class DealProdReviewController {

    private DealProdInfoService dealProdInfoService;

    @Autowired
    public DealProdReviewController(DealProdInfoService dealProdInfoService) {

        this.dealProdInfoService = dealProdInfoService;
    }

    private static final String SORT_SATISFACTION = "1";
    private static final String SORT_NEWEST = "2";
    private static final String SORT_BEST = "3";

    /**
     * HTTP Request param 으로 들어온 정렬 코드를 검증하고, 유효한 정렬 코드를 반환한다.
     * null 이면 1 반환, 1 혹은 2 가 아닌 경우에도 1 반환.
     * 그 외 1 혹은 2 이면 그대로 반환.
     *
     * @param sortCode
     * @return
     */
    private String rebuildSortCode(String sortCode) {
        // sortCode 가 1 이나 2 모두 아니면 1로 고정.
        // StringUtils.equalsAny() 는 null 일경우 false 를 반환하므로 기본값 처리됨.
        if (!StringUtils.equalsAny(sortCode, SORT_SATISFACTION, SORT_NEWEST, SORT_BEST)) {
            return SORT_SATISFACTION;
        } else {
            return sortCode;
        }
    }

    @Deprecated
    @ApiResponses(value = {@ApiResponse(code = 200, message = "Success", response = PcProdInfoReviewTabList.class)})
    @ApiOperation(value = "상품 상세 > 구매후기 탭 리스트", notes = "상품 상세 > 구매후기 리스트<br/>상품 상세 구매후기 탭 화면에서 사용할 구매후기 목록, 페이지 정보만 제공")
    @GetMapping(path = "/prod/{prodNo}/list", produces = "application/json")
    public PcProdInfoReviewTabList prodInfoReviewList(
            HttpServletRequest request,
            @RequestHeader(name = "wmp-mid", defaultValue = "0") long mId,
            @PathVariable @ApiParam(name = "prodNo", value = "상품 ID", required = true) Long prodNo,
            @RequestParam(name = "page", required = false, defaultValue = "1") @ApiParam(value = "페이지 1부터 시작", defaultValue = "1") Integer page,
            @RequestParam(name = "sortCd", required = false, defaultValue = "1") @ApiParam(value = "정렬 코드 - 1 : 평점순, 2 : 최신순, 3 : 베스트순 (default : 1)", defaultValue = "1") String sortCd,
            @RequestParam(name = "outputType", required = false, defaultValue = "1") @ApiParam(value = "출력 타입 - 1 : 전체, 2 : 포토 (default : 1)", defaultValue = "1") Integer outputType,
            @RequestParam(name = "type", required = false, defaultValue = "1") @ApiParam(value = "pc, mobile 구분 1 = pc, 2 = mobile (default : pc)", defaultValue = "1") int type,
            @RequestParam(name = "offset", required = false, defaultValue = "0") @ApiParam(value = "이전 최종 reviewSeq") Long offset
    ) {
        sortCd = rebuildSortCode(sortCd);

        ProdInfoParam param = ProdInfoParam.builder()
                .prodNo(prodNo)
                .mId(mId)
                .sortCd(sortCd)
                .page(page)
                .offset(offset)
                .limit(type == 1 ? Constants.PC_REVIEW_TAB_LIMIT : Constants.MOBILE_REVIEW_TAB_LIMIT)
                .clientType(type == 1 ? Constants.PC : Constants.MOBILE)
                .outputType(outputType).build();

        return dealProdInfoService.getProdReviewList(request, param);
    }

    @Deprecated
    @ApiResponses(value = {@ApiResponse(code = 200, message = "Success", response = PcProdInfoReviewTabList.class)})
    @ApiOperation(value = "딜 상세 > 구매후기 탭 리스트", notes = "딜 상세 > 구매후기 리스트<br/>딜 상세 구매후기 탭 화면에서 사용할 구매후기 목록, 페이지 정보만 제공")
    @GetMapping(path = "/deal/{dealNo}/list", produces = "application/json")
    public PcProdInfoReviewTabList dealInfoReviewList(
            HttpServletRequest request,
            @RequestHeader(name = "wmp-mid", defaultValue = "0") long mId,
            @PathVariable @ApiParam(name = "dealNo", value = "딜 ID", required = true) Long dealNo,
            @RequestParam(name = "page", required = false, defaultValue = "1") @ApiParam(value = "페이지 1부터 시작", defaultValue = "1") Integer page,
            @RequestParam(name = "sortCd", required = false, defaultValue = "1") @ApiParam(value = "정렬 코드 - 1 : 평점순, 2 : 최신순, 3 : 베스트순 (default : 1)", defaultValue = "1") String sortCd,
            @RequestParam(name = "outputType", required = false, defaultValue = "1") @ApiParam(value = "출력 타입 - 1 : 전체, 2 : 포토 (default : 1)", defaultValue = "1") Integer outputType,
            @RequestParam(name = "type", required = false, defaultValue = "1") @ApiParam(value = "pc, mobile 구분 1 = pc, 2 = mobile (default : pc)", defaultValue = "1") int type,
            @RequestParam(name = "offset", required = false, defaultValue = "0") @ApiParam(value = "이전 최종 reviewSeq") Long offset
    ) {
        sortCd = rebuildSortCode(sortCd);

        ProdInfoParam param = ProdInfoParam.builder()
                .dealNo(dealNo)
                .mId(mId)
                .sortCd(sortCd)
                .page(page)
                .offset(offset)
                .limit(type == 1 ? Constants.PC_REVIEW_TAB_LIMIT : Constants.MOBILE_REVIEW_TAB_LIMIT)
                .clientType(type == 1 ? Constants.PC : Constants.MOBILE)
                .outputType(outputType).build();

        return dealProdInfoService.getDealReviewList(request, param);
    }
}
