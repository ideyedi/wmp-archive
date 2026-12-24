package com.wemakeprice.review.api.service;

import com.wemakeprice.review.dto.model.ProdInfoParam;
import com.wemakeprice.review.dto.model.ReviewProdInfo;
import com.wemakeprice.review.dto.model.ViewBasicProdInfo;
import com.wemakeprice.review.dto.model.view.PcProdInfoReviewTabList;

import javax.servlet.http.HttpServletRequest;
import java.math.BigInteger;
import java.util.List;


public interface DealProdInfoService {
    /**
     * 상품에 해당하는 구매후기 카운트 정보를 조회.
     * 카운트 집계 테이블에서 조회함.
     *
     * @param prodNo
     * @return
     */
    ReviewProdInfo getReviewProdInfo(Long prodNo);

    /**
     * <p>
     * 상품 상세 페이지에서 구매후기 탭을 선택했을 때 노출되어야 할 구매후기 목록을 반환한다.
     * </p>
     *
     * <ul>
     *     <li>화면 타입: PC</li>
     * </ul>
     *
     * @param request
     * @param param
     * @return
     */
    PcProdInfoReviewTabList getProdReviewList(HttpServletRequest request, ProdInfoParam param);

    /**
     * 딜에 해당하는 상품들의 구매후기 카운트 정보를 조회.
     * 카운트 집계 테이블에서 조회함.
     *
     * @param dealNo
     * @return
     */
    ReviewProdInfo getReviewDealInfo(Long dealNo);

    /**
     * <p>
     * 딜 상세 페이지에서 구매후기 탭을 선택했을 때 노출되어야 할 구매후기 목록을 반환한다.
     * </p>
     *
     * <ul>
     *     <li>화면 타입: PC</li>
     * </ul>
     *
     * @param request
     * @param param
     * @return
     */
    PcProdInfoReviewTabList getDealReviewList(HttpServletRequest request, ProdInfoParam param);

    ViewBasicProdInfo getViewBasicProdInfo(BigInteger prodNo);

    List<ViewBasicProdInfo> getViewBasicProdInfoList(List<BigInteger> prodNoList);

    ViewBasicProdInfo getBasicProdInfo(List<ViewBasicProdInfo> prodInfoList, BigInteger prodNo);
}
