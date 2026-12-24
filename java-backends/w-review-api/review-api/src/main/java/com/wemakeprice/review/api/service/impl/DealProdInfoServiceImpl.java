package com.wemakeprice.review.api.service.impl;

import com.wemakeprice.review.api.config.constants.Constants;
import com.wemakeprice.review.api.config.properties.ApiProperties;
import com.wemakeprice.review.api.constants.ReviewConstants;
import com.wemakeprice.review.api.exception.SpecNotAllowException;
import com.wemakeprice.review.api.mapper.MyPageMapper;
import com.wemakeprice.review.api.mapper.ProdInfoSlaveMapper;
import com.wemakeprice.review.api.service.ApiService;
import com.wemakeprice.review.api.service.DealProdInfoService;
import com.wemakeprice.review.api.service.MappingService;
import com.wemakeprice.review.api.service.helper.PointMessageService;
import com.wemakeprice.review.api.util.PointUtils;
import com.wemakeprice.review.api.util.ReviewStringUtils;
import com.wemakeprice.review.dao.wmp_review.entity.TbUserRankingDaily;
import com.wemakeprice.review.dao.wmp_review.repository.TbUserRankingDailyRepository;
import com.wemakeprice.review.dto.model.*;
import com.wemakeprice.review.dto.model.view.PcProdInfoReviewTabList;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import javax.servlet.http.HttpServletRequest;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;


@Slf4j
@Service
public class DealProdInfoServiceImpl implements DealProdInfoService {

    private ProdInfoSlaveMapper prodInfoSlaveMapper;
    private MyPageMapper myPageMapper;
    private ApiProperties apiProperties;
    private MappingService mappingService;
    private PointMessageService pointMessageService;
    private ApiService apiService;

    @Autowired
    private TbUserRankingDailyRepository tbUserRankingDailyRepository;

    @Autowired
    public DealProdInfoServiceImpl(ProdInfoSlaveMapper prodInfoSlaveMapper,
                                   MyPageMapper myPageMapper,
                                   ApiProperties apiProperties,
                                   MappingService mappingService,
                                   PointMessageService pointMessageService,
                                   ApiService apiService) {

        this.prodInfoSlaveMapper = prodInfoSlaveMapper;
        this.myPageMapper = myPageMapper;
        this.apiProperties = apiProperties;
        this.mappingService = mappingService;
        this.pointMessageService = pointMessageService;
        this.apiService = apiService;
    }

    private static final int DATA_TYPE_PROD = 0;
    private static final int DATA_TYPE_DEAL = 1;

    /**
     * 상품에 해당하는 구매후기 카운트 정보를 조회.
     * 카운트 집계 테이블에서 조회함.
     *
     * @param prodNo
     * @return
     */
    @Override
    public ReviewProdInfo getReviewProdInfo(Long prodNo) {
        ReviewProdInfo result = prodInfoSlaveMapper.getReviewProdInfo(prodNo);
        result = getDefaultReviewProdInfo(DATA_TYPE_PROD, prodNo, result);

        /*
         * 분모가 0일 경우는 에러 발생.
         * 상품 평점 계산 방식을 변경할 경우에는 검색팀에게 공유해야 함.
         * 상품 리스트의 구매후기 정보 점수 계산 방식에서 사용하고 있기 때문.
         */
        result.setAvgTotalPoint(PointUtils.calcTotalPointLong(result.getTotalPoint(), result.getTotalReviewCount()));

        // 구매후기 SNS 공유 기능 사용 여부 설정.
        result.setUseSnsShare(apiProperties.isUseSnsShare());

        return result;
    }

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
    @Override
    public PcProdInfoReviewTabList getProdReviewList(HttpServletRequest request, ProdInfoParam param) {

        PcProdInfoReviewTabListData data = new PcProdInfoReviewTabListData();
        PcProdInfoReviewTabList result = new PcProdInfoReviewTabList();
        PcProdInfoReviewList reviewList = new PcProdInfoReviewList();

        // 구매후기 노출 여부
        String reviewDisplayYn = "N";

        // 구매후기 평점 및 총합
        ReviewProdInfo prodInfo = getReviewProdInfo(param.getProdNo());
        SatisfactionInfo satisfactionInfo = getSatisfactionInfo(prodInfo);
        data.setSatisfactionInfo(satisfactionInfo);

        // PC 일 경우에는 전체 개수, 모바일일 경우에는 남은 개수가 됨.
        Integer totalCount = prodInfoSlaveMapper.getProdReviewListTotalCnt(param);
        setReviewPaging(param, reviewList, totalCount);

        // 상품 기본정보 조회 및 상품 승계정보 설정
        List<ViewBasicProdInfo> basicProdInfoList = getViewBasicProdInfoList(Arrays.asList(BigInteger.valueOf(param.getProdNo())));
        ViewBasicProdInfo basicProdInfo = getBasicProdInfo(basicProdInfoList, BigInteger.valueOf(param.getProdNo()));

        if (null == basicProdInfo) {
            if (totalCount > 0) {
                throw new SpecNotAllowException("상품 정보가 없습니다", "When search by requested product number, there is no data.");
            } else {
                data.setDealId(0L);
                data.setOptionId(0L);
            }
        } else {
            data.setDealId(basicProdInfo.getDealId() != null ? basicProdInfo.getDealId() : 0L);
            data.setOptionId(basicProdInfo.getOptionId() != null ? basicProdInfo.getOptionId() : 0L);
        }

        // 레거시 딜/옵션 승계 상품 여부
        data.setLegacyProdYn(data.getOptionId() == 0 ? ReviewConstants.BOOL_FLAG_N : ReviewConstants.BOOL_FLAG_Y);

        // 승계 상품일 경우 레거시 구매후기 작성 건수를 조회하여 반환 정보에 포함한다.
        if (data.getLegacyProdYn().equals(ReviewConstants.BOOL_FLAG_Y)) {
            InheritedLegacyReviewCount legacyReviewCount = Optional
                    .ofNullable(prodInfoSlaveMapper.getInheritedProdReviewCount(param.getProdNo()))
                    .orElse(new InheritedLegacyReviewCount());
            data.setLegacyReviewCount(legacyReviewCount.getTotalReviewCount());
        }

        String rankingDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        TbUserRankingDaily tbUserRankingDaily = tbUserRankingDailyRepository.findTopByOrderByRankingDateDesc();
        if (tbUserRankingDaily != null) rankingDate = tbUserRankingDaily.getRankingDate().toString();
        param.setRankingDate(rankingDate);

        // 구매후기 목록 조회
        List<ProdInfoReviewTabInfo> reviews = prodInfoSlaveMapper.getProdReviewList(param);
        if (!ObjectUtils.isEmpty(reviews)) {
            procReviewMetaInfo(reviews, basicProdInfoList);
            reviewDisplayYn = basicProdInfo.getReviewDisp();
        }
        data.setReviewDispYn(reviewDisplayYn);
        reviewList.setList(reviews);
        data.setReviewList(reviewList);

        // SNS 사용 여부 세팅.
        data.setUseSnsShare(apiProperties.isUseSnsShare());

        // 포토 구매후기 전체건수 조회
        data.setPhotoTotalCount(prodInfo.getPhotoCount());

        // 포인트 적립 관련 정보 설정.
        PcPointSaveInformationView pcPointSaveInformationView = new PcPointSaveInformationView();
        pcPointSaveInformationView.setGuide(pointMessageService.getReviewRegistPointPcGuide());
        data.setPointSaveInformation(pcPointSaveInformationView);
        result.setData(data);

        return result;
    }

    /**
     * 딜에 해당하는 상품들의 구매후기 카운트 정보를 조회.
     * 카운트 집계 테이블에서 조회함.
     *
     * @param dealNo 딜 번호
     * @return {@link ReviewProdInfo}
     */
    @Override
    public ReviewProdInfo getReviewDealInfo(Long dealNo) {
        ReviewProdInfo result = prodInfoSlaveMapper.getReviewDealInfo(dealNo);
        result = getDefaultReviewProdInfo(DATA_TYPE_DEAL, dealNo, result);

        /*
         * 분모가 0일 경우는 에러 발생.
         * 상품 평점 계산 방식을 변경할 경우에는 검색팀에게 공유해야 함.
         * 상품 리스트의 구매후기 정보 점수 계산 방식에서 사용하고 있기 때문.
         */
        result.setAvgTotalPoint(PointUtils.calcTotalPointLong(result.getTotalPoint(), result.getTotalReviewCount()));

        // 구매후기 SNS 공유 기능 사용 여부 설정.
        result.setUseSnsShare(apiProperties.isUseSnsShare());

        return result;
    }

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
    @Override
    public PcProdInfoReviewTabList getDealReviewList(HttpServletRequest request, ProdInfoParam param) {
        PcProdInfoReviewTabListData data = new PcProdInfoReviewTabListData();

        // 구매후기 평점 및 총합
        ReviewProdInfo reviewDealInfo = getReviewDealInfo(param.getDealNo());
        SatisfactionInfo satisfactionInfo = getSatisfactionInfo(reviewDealInfo);
        data.setSatisfactionInfo(satisfactionInfo);

        // PC 일 경우에는 전체 개수, 모바일일 경우에는 남은 개수가 됨.
        Integer totalCount = prodInfoSlaveMapper.getDealReviewListTotalCnt(param);

        // 레거시 구매후기 작성 건수 (승계 상품이 딜 내에 포함되어 있을 수 있음)
        int legacyTotalCount = Optional.ofNullable(prodInfoSlaveMapper.getInheritedDealReviewCount(param.getDealNo())).orElse(0);
        data.setLegacyReviewCount(legacyTotalCount);

        PcProdInfoReviewList reviewList = new PcProdInfoReviewList();

        // 단말 유형에 따라 페이징 객체(정보)를 세팅
        setReviewPaging(param, reviewList, totalCount);

        // 상품 목록에 해당하는 구매후기 목록 조회 (딜에 포함된 상품이 존재하는 경우에만)
        List<ProdInfoReviewTabInfo> reviews = new ArrayList<>();
        if (totalCount > 0) {
            String rankingDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            TbUserRankingDaily tbUserRankingDaily = tbUserRankingDailyRepository.findTopByOrderByRankingDateDesc();
            if (tbUserRankingDaily != null) rankingDate = tbUserRankingDaily.getRankingDate().toString();
            param.setRankingDate(rankingDate);

            reviews = prodInfoSlaveMapper.getDealReviewList(param);
        }

        // 구매후기가 존재하는 경우 상품정보도 조회하여 메타정보 처리.
        if (!ObjectUtils.isEmpty(reviews)) {
            procReviewMetaInfo(reviews);
        }

        // 딜상세일 경우에는 reviewDispYn 을 무조건 N 으로 내려준다
        data.setReviewDispYn(ReviewConstants.BOOL_FLAG_N);

        data.setPhotoTotalCount(reviewDealInfo.getPhotoCount());

        reviewList.setList(reviews);

        data.setReviewList(reviewList);

        // SNS 사용 여부 세팅.
        data.setUseSnsShare(apiProperties.isUseSnsShare());

        // 포인트 적립 관련 정보 설정.
        PcPointSaveInformationView pcPointSaveInformationView = new PcPointSaveInformationView();
        pcPointSaveInformationView.setGuide(pointMessageService.getReviewRegistPointPcGuide());

        data.setPointSaveInformation(pcPointSaveInformationView);

        // 최종 반환 결과
        PcProdInfoReviewTabList result = new PcProdInfoReviewTabList();
        result.setData(data);

        return result;
    }

    @Override
    public ViewBasicProdInfo getViewBasicProdInfo(BigInteger prodNo) {
        ViewBasicProdInfo viewBasicProdInfo = prodInfoSlaveMapper.getViewBasicProdInfo(prodNo);
        return viewBasicProdInfo;
    }

    @Override
    public List<ViewBasicProdInfo> getViewBasicProdInfoList(List<BigInteger> prodNoList) {
        return prodInfoSlaveMapper.getViewBasicProdInfoList(prodNoList);
    }

    @Override
    public ViewBasicProdInfo getBasicProdInfo(List<ViewBasicProdInfo> prodInfoList, BigInteger prodNo) {
        for (ViewBasicProdInfo prodInfo : prodInfoList) {
            if (prodNo.equals(BigInteger.valueOf(prodInfo.getProdNo()))) {
                return prodInfo;
            }
        }
        return null;
    }

    /**
     * <p>
     * 작성된 구매후기에 해당하는 상품 정보를 조회하여, 각 구매후기의 메타 정보를 설정한다.
     * </p>
     *
     * <strong><u>후처리 목록</u></strong>
     * <ol>
     *     <li>구매 옵션 타이틀 정보 설정</li>
     *     <li>사용자 아이디 마스킹 처리</li>
     *     <li>평점 처리</li>
     *     <li>성인 상품 여부 설정</li>
     *     <li>평점만 노출해야 하는 후기일 경우 내용 및 이미지 제거</li>
     * </ol>
     *
     * @param reviews
     */
    private void procReviewMetaInfo(List<ProdInfoReviewTabInfo> reviews) {
        procReviewMetaInfo(reviews, null);
    }

    /**
     * <p>
     * 작성된 구매후기에 해당하는 상품 정보를 조회하여, 각 구매후기의 메타 정보를 설정한다.
     * </p>
     *
     * <strong><u>후처리 목록</u></strong>
     * <ol>
     *     <li>구매 옵션 타이틀 정보 설정</li>
     *     <li>사용자 아이디 마스킹 처리</li>
     *     <li>평점 처리</li>
     *     <li>성인 상품 여부 설정</li>
     *     <li>평점만 노출해야 하는 후기일 경우 내용 및 이미지 제거</li>
     * </ol>
     *
     * @param reviews
     * @param basicProdInfoList
     */
    private void procReviewMetaInfo(List<ProdInfoReviewTabInfo> reviews, List<ViewBasicProdInfo> basicProdInfoList) {
        if (ObjectUtils.isEmpty(basicProdInfoList)) {
            List<BigInteger> prodNoList = new ArrayList<>();
            int len = reviews.size();
            for (int i = 0; i < len; i++) {
                prodNoList.add(BigInteger.valueOf(reviews.get(i).getOrderInfo().getProdNo()));
            }
            basicProdInfoList = getViewBasicProdInfoList(prodNoList);
        }

        for (int idx = 0; idx < reviews.size(); idx++) {
            ProdInfoReviewTabInfo review = reviews.get(idx);

            ViewBasicProdInfo basicProdInfo = getBasicProdInfo(basicProdInfoList, BigInteger.valueOf(review.getOrderInfo().getProdNo()));

            // 옵션 구분자 처리.
            review.getOrderInfo().setOptTitle(ReviewStringUtils.getReplaceOptTitle(review.getOrderInfo().getOptTitle()));
            // userId 마스킹 처리.
            review.setUserId(ReviewStringUtils.getMaskingUserId(review.getUserId()));
            // 평점 처리.
            review.setTotalSatisfactionPoint(PointUtils.calcTotalPoint(review.getTotalSatisfaction(), 1));

            // 성인 여부 추가.
            if (null != basicProdInfo) {
                review.setIsAdult(ReviewConstants.BOOL_FLAG_Y.equals(basicProdInfo.getAdultLimitYn()) ? true : false);
            } else {
                review.setIsAdult(false);
            }

            // 평점만 노출하는 후기일 경우 내용 및 이미지 제거.
            if (ReviewConstants.REVIEW_ONLY_POINT_VIEW_CODE.equals(basicProdInfo.getReviewDisp())) {
                review.setContent(StringUtils.EMPTY);
                review.setThumbImage(null);
                review.setImage(null);
                review.setMobileThumbImage(null);
            }
        }
    }

    /**
     * 기본 정보만 세팅된 상품 및 딜 정보 객체 반환.
     *
     * @param no 상품 혹은 딜 번호
     * @return
     */
    private ReviewProdInfo getDefaultReviewProdInfo(int dataType, Long no, ReviewProdInfo result) {
        if (result == null) {
            // 없을 경우에는 빈 결과를 반환. - 입력값과 같기 때문에 입력 객체 그대로 반환.
            result = new ReviewProdInfo();
            if (dataType == DATA_TYPE_PROD) {
                result.setProdNo(no);
            } else {
                result.setDealNo(no);
            }
            result.setTotalReviewCount(0);
            result.setAvgTotalPoint((float) 0.0);
            result.setPhotoCount(0);
            result.setDelYn(Constants.N_FLAG);
        }

        return result;
    }

    /**
     * 딜 혹은 상품 정보로 부터 평점 및 구매후기 총합계 정보 객체를 생성하여 반환.
     *
     * @param prodInfo
     * @return
     */
    private SatisfactionInfo getSatisfactionInfo(ReviewProdInfo prodInfo) {
        // 상품에 대한 정보가 없을 경우 빈 값을 반환.
        if (prodInfo == null) {
            prodInfo = new ReviewProdInfo();
        }

        SatisfactionInfo result = new SatisfactionInfo();
        result.setSatisfaction(prodInfo.getAvgTotalPoint());
        result.setTotal(prodInfo.getTotalReviewCount());

        return result;
    }

    /**
     * 모바일 디바이스에서 구매후기 목록 조회시,
     * 다음 페이지에 해당하는 구매후기 목록을 조회하기 위한 URL 을 생성.
     *
     * @param param
     * @param offset
     * @return
     */
    private String getNextUrl(ProdInfoParam param, Long offset) {
        String nextPage;
        nextPage = apiProperties.getMwebUrl();
        if (param.getProdNo() != null) {
            nextPage += "/prod/" + param.getProdNo();
        } else {
            nextPage += "/deal/" + param.getDealNo();
        }
        nextPage += "/list?offset=" + offset;
        nextPage += "&outputType=" + param.getOutputType() + "&sortCd=" + param.getSortCd();

        return nextPage;
    }

    /**
     * <p>
     * 단말 유형에 따라 페이징 정보를 세팅한다.
     * </p>
     * <p>
     * <strong><u>단말의 종류</u></strong>
     * <ul>
     *     <li>PC</li>
     *     <li>MOBILE</li>
     * </ul>
     * </p>
     *
     * @param param
     * @param reviewList
     * @param totalCount
     */
    private void setReviewPaging(ProdInfoParam param, PcProdInfoReviewList reviewList, Integer totalCount) {
        if (Constants.PC.equals(param.getClientType())) {
            param.setLimitStart((param.getPage() - 1) * param.getLimit());
            // paging
            reviewList.setPaging(mappingService.getPaging(totalCount, param.getLimit(), param.getPage()));
        } else if (Constants.MOBILE.equals(param.getClientType())) {
            // paging
            String nextUrl = "";
            // offset 방식일 경우에는 totalCount 가 실제 전체 개수가 아닌 offset 이후의 남은 개수를 가져온다.
            if (totalCount > Constants.MOBILE_REVIEW_TAB_LIMIT) {
                nextUrl = getNextUrl(param, param.getOffset());
            }
            reviewList.setMobilePaging(mappingService.getMPaging(totalCount, param.getLimit(), param.getOffset(), nextUrl));
        }
    }
}
