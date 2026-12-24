package com.wemakeprice.review.api.mapper;

import com.wemakeprice.review.api.config.db.annotation.SlaveConnection;
import com.wemakeprice.review.dto.model.*;

import java.math.BigInteger;
import java.util.List;

/**
 * Created by we on 2016. 8. 14..
 */
@SlaveConnection
public interface ProdInfoSlaveMapper {
    ReviewProdInfo getReviewProdInfo(Long prodNo);

    //상품상세 > 구매후기 탭리스트 총 카운트
    Integer getProdReviewListTotalCnt(ProdInfoParam param);

    // 상품 상세 > 구매후기 탭 리스트
    List<ProdInfoReviewTabInfo> getProdReviewList(ProdInfoParam param);

    /**
     * 딜에 맵핑되어 있는 상품들의 카운트 정보를 조회한다.
     * 미사용 상품 혹은 판매 종료된 상품에 대한 정보는 제외하고 조회한다.
     *
     * @param dealNo
     * @return
     */
    ReviewProdInfo getReviewDealInfo(Long dealNo);

    /**
     * 딜에 해당하는 구매후기의 전체 건수를 조회한다.
     *
     * @param param
     * @return
     */
    Integer getDealReviewListTotalCnt(ProdInfoParam param);

    /**
     * 딜에 해당하는 구매후기 목록을 조회한다.
     * 페이징 처리도 포함됨.
     *
     * @param param
     * @return
     */
    List<ProdInfoReviewTabInfo> getDealReviewList(ProdInfoParam param);

    /**
     * 승계 상품에 해당하는 레거시 구매후기 작성 건수를 조회한다.
     *
     * @param prodNo
     * @return
     */
    InheritedLegacyReviewCount getInheritedProdReviewCount(Long prodNo);

    /**
     * 승계 상품이 포함된 배송2.0 딜의 레거시 구매후기 작성 건수를 조회한다.
     *
     * @param dealNo
     * @return
     */
    Integer getInheritedDealReviewCount(Long dealNo);

    ViewBasicProdInfo getViewBasicProdInfo(BigInteger prodNo);

    List<ViewBasicProdInfo> getViewBasicProdInfoList(List<BigInteger> prodNoList);

}
