package com.wemakeprice.review.api.service.impl;

import com.wemakeprice.green.util.config.ImageType;
import com.wemakeprice.review.api.config.constants.Constants;
import com.wemakeprice.review.api.config.properties.ApiProperties;
import com.wemakeprice.review.api.exception.ProdInfoNotExistException;
import com.wemakeprice.review.api.exception.ReviewInfoDelOrBlindException;
import com.wemakeprice.review.api.exception.ReviewInfoNotExistException;
import com.wemakeprice.review.api.exception.SpecNotAllowException;
import com.wemakeprice.review.api.mapper.MyPageSlaveMapper;
import com.wemakeprice.review.api.mapper.ReviewSlaveMapper;
import com.wemakeprice.review.api.service.ApiService;
import com.wemakeprice.review.api.service.DealProdInfoService;
import com.wemakeprice.review.api.service.ReviewService;
import com.wemakeprice.review.api.service.helper.ReviewPopService;
import com.wemakeprice.review.api.util.PointUtils;
import com.wemakeprice.review.api.util.ProductImageUtils;
import com.wemakeprice.review.api.util.ReviewStringUtils;
import com.wemakeprice.review.dto.model.*;
import com.wemakeprice.review.dto.model.front.OptionData;
import com.wemakeprice.review.dto.model.view.SnsShareMetaInfoView;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * 구매후기 SNS 공유, 팝업을 위한 서비스 제공.
 */
@Slf4j
@Service
public class ReviewServiceImpl implements ReviewService {
    @Autowired
    private ReviewSlaveMapper reviewSlaveMapper;

    @Autowired
    private ApiProperties apiProperties;

    @Autowired
    private ReviewPopService reviewPopService;

    @Autowired
    private MyPageSlaveMapper myPageSlaveMapper;

    @Autowired
    private ApiService apiService;

    @Autowired
    private DealProdInfoService dealProdInfoService;

    @Value("${spring.profiles.active}")
    private String activeProfile;

    @Override
    public ReviewInfoDto getReviewInfoDtoForMyPage(ReviewSnsInfoParam reviewSnsInfoParam) {
        ReviewInfoDto reviewInfoDto = getReviewInfoDto(reviewSnsInfoParam);
        if (Constants.Y_FLAG.equals(reviewInfoDto.getDelYn())) {
            throw new ReviewInfoDelOrBlindException("삭제 처리된 구매후기 조회 시도 (reviewSeq: "
                    + reviewSnsInfoParam.getReviewSeq() + ", mid: " + reviewSnsInfoParam.getMId() + ")");
        }

        return reviewInfoDto;
    }

    @Override
    public ReviewInfoDto getReviewInfoDto(ReviewSnsInfoParam reviewSnsInfoParam) {
        ReviewSnsInfoParamV4 reviewSnsInfoParamV4 = new ReviewSnsInfoParamV4(reviewSnsInfoParam, true);
        ReviewInfoDto reviewInfoDto = reviewSlaveMapper.selectReviewInfo(reviewSnsInfoParamV4);

        // 구매후기가 없을 경우.
        if (reviewInfoDto == null) {
            throw new ReviewInfoNotExistException();
        }

        // 구매후기 1건에 대한 평점 계산.
        reviewInfoDto.setTotalSatisfactionPoint(PointUtils.calcTotalPoint(reviewInfoDto.getTotalSatisfaction(), 1));

        // 옵션 및 마스킹 처리 추가.
        reviewInfoDto.setOptTitle(ReviewStringUtils.getReplaceOptTitle(reviewInfoDto.getOptTitle()));
        reviewInfoDto.setReviewUserId(ReviewStringUtils.getMaskingUserId(reviewInfoDto.getReviewUserId()));

        // 링크 정보 추가.
        reviewInfoDto.setActionLinkList(reviewPopService.getActionLinkListService());

        // 블라인드 사유 정보 설정
        if (Constants.Y_FLAG.equals(reviewInfoDto.getBlindYn())) {
            reviewInfoDto.setBlindReason(myPageSlaveMapper.getLastBlindReason(reviewInfoDto.getReviewSeq()));
        }

        // 상품 대표 이미지 및 성인 상품 확인 후 변경 사항 적용.
        ViewBasicProdInfo basicProdInfo = dealProdInfoService.getViewBasicProdInfo(BigInteger.valueOf(reviewInfoDto.getProdNo()));
        if (basicProdInfo == null) {
            throw new ProdInfoNotExistException("prod info is not exist! PROD_NO:" + reviewInfoDto.getProdNo());
        }
        setAdditionalProdInfo(reviewInfoDto, basicProdInfo);

        // SNS 공유 사용 여부 세팅.
        reviewInfoDto.setUseSnsShare(apiProperties.isUseSnsShare());

        // shipping-api 로 부터 조회한 주문 옵션 정보.
        OptionListParam optionListParam = new OptionListParam();
        optionListParam.setOrderNo(reviewInfoDto.getOrderNo()); //주문번호 세팅
        optionListParam.setOptNo(reviewInfoDto.getOptNo()); //옵션 번호 세팅
        optionListParam.setOrderOptNo(reviewInfoDto.getOrderOptNo()); //주문 옵션 번호 세팅
        OptionData optionData = apiService.getOptionData(optionListParam, true);

        // shipping-api로 부터 조회한 주문 옵션 정보를 반환정보 DTO에 다시 세팅
        if (optionData != null) {
            reviewInfoDto.setOptTitle(optionData.getOptTitle());
        }

        // SNS공유(페이스북)시 캐시 갱신을 위해 필요한 수정일자 timestamp
        long latestModifiedTimestamp = getLatestModifiedDateTime(reviewInfoDto);
        reviewInfoDto.setSnsShareTimestamp(latestModifiedTimestamp);

        return reviewInfoDto;
    }

    @Override
    public ReviewInfoDto getReviewInfoDtoV4(ReviewSnsInfoParam reviewSnsInfoParam) {
        ReviewSnsInfoParamV4 reviewSnsInfoParamV4 = new ReviewSnsInfoParamV4(reviewSnsInfoParam, false);

        ReviewInfoDto reviewInfoDto = reviewSlaveMapper.selectReviewInfo(reviewSnsInfoParamV4);

        // 구매후기가 없을 경우.
        if (reviewInfoDto == null) {
            throw new ReviewInfoNotExistException();
        }

        reviewInfoDto.setTotalSatisfactionPoint(PointUtils.calcTotalPoint(reviewInfoDto.getTotalSatisfaction(), 1));

        // 옵션 및 마스킹 처리 추가.
        reviewInfoDto.setOptTitle(ReviewStringUtils.getReplaceOptTitle(reviewInfoDto.getOptTitle()));
        reviewInfoDto.setReviewUserId(ReviewStringUtils.getMaskingUserId(reviewInfoDto.getReviewUserId()));

        // 링크 정보 추가.
        reviewInfoDto.setActionLinkList(reviewPopService.getActionLinkListService());

        // 블라인드 사유 정보 설정
        if (Constants.Y_FLAG.equals(reviewInfoDto.getBlindYn())) {
            reviewInfoDto.setBlindReason(myPageSlaveMapper.getLastBlindReason(reviewInfoDto.getReviewSeq()));
        }

        // 상품 대표 이미지 및 성인 상품 확인 후 변경 사항 적용.
        if (reviewInfoDto.getProdNo() != null) {
            ViewBasicProdInfo basicProdInfo = dealProdInfoService.getViewBasicProdInfo(BigInteger.valueOf(reviewInfoDto.getProdNo()));
            if (basicProdInfo != null) {
                setAdditionalProdInfo(reviewInfoDto, basicProdInfo);
            }
        }

        // SNS 공유 사용 여부 세팅.
        reviewInfoDto.setUseSnsShare(apiProperties.isUseSnsShare());

        // shipping-api 로 부터 조회한 주문 옵션 정보.
        if (reviewInfoDto.getOrderNo() > 0) {
            OptionListParam optionListParam = new OptionListParam();
            optionListParam.setOrderNo(reviewInfoDto.getOrderNo()); //주문번호 세팅
            optionListParam.setOptNo(reviewInfoDto.getOptNo()); //옵션 번호 세팅
            optionListParam.setOrderOptNo(reviewInfoDto.getOrderOptNo()); //주문 옵션 번호 세팅
            OptionData optionData = apiService.getOptionData(optionListParam, true);

            // shipping-api로 부터 조회한 주문 옵션 정보를 반환정보 DTO에 다시 세팅
            if (optionData != null) {
                reviewInfoDto.setOptTitle(optionData.getOptTitle());
            }
        }

        // SNS공유(페이스북)시 캐시 갱신을 위해 필요한 수정일자 timestamp
        long latestModifiedTimestamp = getLatestModifiedDateTime(reviewInfoDto);
        reviewInfoDto.setSnsShareTimestamp(latestModifiedTimestamp);

        return reviewInfoDto;
    }

    /**
     * front 에서 노출하면 안되는 구매후기를 체크하여 노출하면 안될 경우 true 반환.
     *
     * @param reviewInfoDto
     * @return
     */
    private boolean isUnavailableOnDisplay(ReviewInfoDto reviewInfoDto) {
        boolean isDeleted = Constants.Y_FLAG.equals(reviewInfoDto.getDelYn());
        boolean isBlind = Constants.Y_FLAG.equals(reviewInfoDto.getBlindYn());
        boolean isNotExposure = Constants.N_FLAG.equals(reviewInfoDto.getExposureYn());

        return isDeleted || isBlind || isNotExposure;
    }

    /**
     * 구매후기 DB 에서 조회할 수 없는 상품에 관련된 정보들을 조회하여 ReviewInfoDto 에 세팅.
     *
     * @param reviewInfoDto
     */
    private void setAdditionalProdInfo(ReviewInfoDto reviewInfoDto, ViewBasicProdInfo basicProdInfo) {
        reviewInfoDto.setReviewDispYn(basicProdInfo.getReviewDisp());

        // 성인 상품 여부를 설정.
        String isAdultYn = basicProdInfo.getAdultLimitYn();
        if (isAdultYn.equalsIgnoreCase("Y")) {
            reviewInfoDto.setAdultProd(true);
        }

        ProdInfoDto prodInfoDto = new ProdInfoDto(reviewInfoDto.getProdNo());

        // 직사각형 이미지 정보 (app onecut)
        Image wideImage = ProductImageUtils.getProductImage(reviewInfoDto.getProdNo(), activeProfile, ImageType.PRODUCT_LIST_WIDE);
        prodInfoDto.setImgAppOnecut(wideImage.getUrl());

        // 정사각형 이미지 정보 (onecut)
        Image largeImage = ProductImageUtils.getProductImage(reviewInfoDto.getProdNo(), activeProfile, ImageType.PRODUCT_MAIN_LARGE);
        prodInfoDto.setOnecut(largeImage.getUrl());

        setNotAdultProdImage(reviewInfoDto, prodInfoDto);
    }

    /**
     * 상품 대표 이미지 설정.
     *
     * @param reviewInfoDto
     * @param prodInfoDto
     */
    private void setNotAdultProdImage(ReviewInfoDto reviewInfoDto, ProdInfoDto prodInfoDto) {
        reviewInfoDto.setProdAppOnecutImageUrl(prodInfoDto.getImgAppOnecut());
        reviewInfoDto.setProdAppOnecutImageWidth(460);
        reviewInfoDto.setProdAppOnecutImageHeight(236);

        reviewInfoDto.setProdOnecutImageUrl(prodInfoDto.getOnecut());
        reviewInfoDto.setProdOnecutImageWidth(368);
        reviewInfoDto.setProdOnecutImageHeight(368);
    }

    /**
     * SNS 공유용 메타 정보 모델 객체를 반환.
     *
     * @param reviewSnsInfoParam
     * @return
     */
    public SnsShareMetaInfoView getReviewForSnsMetaData(ReviewSnsInfoParam reviewSnsInfoParam) {
        if (reviewSnsInfoParam == null) {
            throw new SpecNotAllowException("ReviewSnsInfoParam is null or empty.");
        }

        // 구매후기 정보 조회
        ReviewInfoDto reviewInfoDto = reviewSlaveMapper.selectReviewInfo(new ReviewSnsInfoParamV4(reviewSnsInfoParam, true));
        // 요청한 구매후기가 존재하지 않을 경우 예외 발생
        if (reviewInfoDto == null) {
            throw new ReviewInfoNotExistException(String.format("Not exists a review requested. (reviewSeq: %s)",
                    reviewSnsInfoParam.getReviewSeq()));
        }

        /*
        반환 결과 데이터 모델 맵핑
         */
        SnsShareMetaData metaInfo = new SnsShareMetaData();
        // 구매후기 번호 세팅
        metaInfo.setReviewSeq(reviewInfoDto.getReviewSeq());
        // 상품번호 세팅
        metaInfo.setProdNo(reviewInfoDto.getProdNo());
        // 오픈그래프 태그 타이틀 세팅 (상품명)
        metaInfo.setOgTitle(reviewInfoDto.getProdNm());
        // 오픈그래프 태그 상세설명 세팅 (구매후기 내용)
        metaInfo.setOgDescription(reviewInfoDto.getReviewContent());
        // 오픈그래프 태그 이미지 처리
        setSnsShareImage(reviewInfoDto, metaInfo);

        SnsShareMetaInfoView snsShareMetaInfoView = new SnsShareMetaInfoView();
        snsShareMetaInfoView.setData(metaInfo);

        return snsShareMetaInfoView;
    }

    /**
     * SNS 공유시 사용되는 이미지 정보를 처리.
     *
     * @param reviewInfoDto
     * @param metaInfo
     */
    private void setSnsShareImage(ReviewInfoDto reviewInfoDto, SnsShareMetaData metaInfo) {
        // (1) 구매후기 첨부 이미지
        ReviewFileInfoDto reviewAttach = getAttachImage(reviewInfoDto);
        if (reviewAttach != null) {
            metaInfo.setOgImage(reviewAttach.getImageUrl());
            metaInfo.setOgImageWidth(reviewAttach.getAttachWidth());
            metaInfo.setOgImageHeight(reviewAttach.getAttachHeight());
        } else {
            // (2) 구매후기 첨부 이미지 없는 경우, 상품 이미지 대체

            // 추가 상품 정보 조회
            setAdditionalProdInfoForSns(reviewInfoDto);

            metaInfo.setOgImage(reviewInfoDto.getProdAppOnecutImageUrl());
            metaInfo.setOgImageWidth(reviewInfoDto.getProdAppOnecutImageWidth());
            metaInfo.setOgImageHeight(reviewInfoDto.getProdAppOnecutImageHeight());
        }
    }

    /**
     * 구매후기 SNS 공유에 사용되는 이미지 정보를 세팅.
     * fdeal-api 에서 제공하는 상품 정보를 그대로 사용하며, 19금 상품의 경우 19금 대체이미지가 제공됨.
     *
     * @param reviewInfoDto
     */
    private void setAdditionalProdInfoForSns(ReviewInfoDto reviewInfoDto) {
        ViewBasicProdInfo basicProdInfo = dealProdInfoService.getViewBasicProdInfo(BigInteger.valueOf(reviewInfoDto.getProdNo()));
        if (null == basicProdInfo) {
            throw new ProdInfoNotExistException("prod info is not exist! PROD_NO:" + reviewInfoDto.getProdNo());
        }

        reviewInfoDto.setReviewDispYn(basicProdInfo.getReviewDisp());

        // 성인 상품 여부를 설정.
        String isAdultYn = basicProdInfo.getAdultLimitYn();
        if (isAdultYn.equalsIgnoreCase("Y")) {
            reviewInfoDto.setAdultProd(true);
        }

        Image largeImage = ProductImageUtils.getProductImage(reviewInfoDto.getProdNo(), activeProfile, ImageType.PRODUCT_MAIN_LARGE);
        reviewInfoDto.setProdAppOnecutImageUrl(largeImage.getUrl());
        reviewInfoDto.setProdAppOnecutImageWidth(largeImage.getWidth());
        reviewInfoDto.setProdAppOnecutImageHeight(largeImage.getWidth());
    }

    /**
     * 구매후기 첨부 이미지 리스트 객체로 부터, 유효한 첨부 이미지를 추출.
     * 없으면 null 이 반환됨.
     *
     * @param reviewInfoDto
     * @return
     */
    private ReviewFileInfoDto getAttachImage(ReviewInfoDto reviewInfoDto) {
        List<ReviewFileInfoDto> reviewAttachList = reviewInfoDto.getReviewFileInfoDtoList();
        ReviewFileInfoDto attach = null;

        if (reviewAttachList != null && (reviewAttachList.size() > 0)) {
            attach = reviewAttachList.get(0);
        }

        return attach;
    }

    /**
     * 구매후기 최신 수정일자를 반환한다.
     * 본문 수정일자와 첨부 수정일자 두가지가 존재하므로, 두 날짜간 비교하여 최신 일자를 반환한다.
     * 첨부는 없을 수도 있으므로, 이 경우엔 본문 수정일을 반환.
     *
     * @param reviewInfoDto
     * @return
     */
    @Override
    public long getLatestModifiedDateTime(ReviewInfoDto reviewInfoDto) {
        long latestTimestamp = 0L;

        // (1) 구매후기 내용 수정일자
        String reviewModifiedDate = reviewInfoDto.getModifyDate();

        // (2) 구매후기 첨부 이미지 수정일자
        String attachModifiedDate = "";
        ReviewFileInfoDto attachImage = getAttachImage(reviewInfoDto);
        if (attachImage != null) {
            attachModifiedDate = attachImage.getAttachModifyDate();
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm:ss", Locale.KOREA);

        if (org.apache.commons.lang3.StringUtils
                .isNotEmpty(reviewModifiedDate) && org.apache.commons.lang3.StringUtils.isNotEmpty(attachModifiedDate)) {
            // 본문 수정일자 및 첨부 수정일자 모두 있는 경우
            LocalDateTime reviewModifiedDateTime = LocalDateTime.parse(reviewModifiedDate, formatter);
            LocalDateTime attachModifiedDateTime = LocalDateTime.parse(attachModifiedDate, formatter);

            int compared = reviewModifiedDateTime.compareTo(attachModifiedDateTime);
            if (compared > 0) {
                // 본문 수정일자가 첨부 수정일보다 최신
                latestTimestamp = getTimestamp(reviewModifiedDateTime);
            } else if (compared < 0) {
                // 첨부 수정일자가 본문 수정일보다 최신
                latestTimestamp = getTimestamp(attachModifiedDateTime);
            } else {
                // 둘다 동일하면, 본문 수정일 반환
                latestTimestamp = getTimestamp(reviewModifiedDateTime);
            }
        } else if (org.apache.commons.lang3.StringUtils
                .isNotEmpty(reviewModifiedDate) && org.apache.commons.lang3.StringUtils.isEmpty(attachModifiedDate)) {
            // 본문 수정일자는 있으나, 첨부 수정일자가 없는 경우
            latestTimestamp = getTimestamp(LocalDateTime.parse(reviewModifiedDate, formatter));
        } else if (org.apache.commons.lang3.StringUtils
                .isEmpty(reviewModifiedDate) && org.apache.commons.lang3.StringUtils.isNotEmpty(attachModifiedDate)) {
            // 본문 수정일자는 없고, 첨부 수정일자는 있는 경우
            latestTimestamp = getTimestamp(LocalDateTime.parse(attachModifiedDate, formatter));
        } else {
            // 본문 및 첨부 수정일자 모두 없는 경우 (현재 날짜를 반환한다)
            latestTimestamp = Instant.now().toEpochMilli();
        }

        return latestTimestamp;
    }

    private long getTimestamp(LocalDateTime dateTime) {
        Instant instant = dateTime.toInstant(ZoneOffset.UTC);
        return instant.toEpochMilli();
    }
}
