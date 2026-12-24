package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.ibatis.type.Alias;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
@Api(description = "구매후기테이블 모델 클래스")
@Alias("review")
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class Review implements Serializable {
    private static final long serialVersionUID = -3976861584770449859L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 SEQ(dataType Long)", required = true)
    private Long reviewSeq;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "주문번호 (DataType Long)", required = true)
    private Long orderNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품 아이디 (DataType Long)", required = true)
    private Long prodNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품 명", required = true)
    private String prodNm;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "옵션 번호 (DataType Long)", required = true)
    private Long optNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "주문 옵션 번호 (DataType Long)", required = true)
    private Long orderOptNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "옵션명", required = true)
    private String optTitle;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 내용", required = true)
    private String reviewContent;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "작성자 mId", required = true)
    private Long reviewMId;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "작성자 user id 마스킹 된 상태", required = true)
    private String reviewUserId;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "작성자 user name 마스킹 된 상태", required = true)
    private String reviewUserName;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "업체 ID", required = true)
    private String companyId;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "업체 명", required = true)
    private String companyName;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "블라인드여부", required = true)
    private String blindYn;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "노출여부", required = true)
    private String exposureYn;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "누적신고건수", required = true)
    private Integer reportCount;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "도움 돼요 건수", required = true)
    private Integer helpfulCount;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "좋아요 건수", required = true)
    private Integer likeCount;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품 + 배송 만족도", required = true)
    private Integer totalSatisfaction;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품 + 배송 만족도 / 2 = 평점", required = true)
    private Float totalSatisfactionPoint;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품만족도", required = true)
    private Integer orderSatisfaction;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "배송만족도", required = true)
    private Integer shipSatisfaction;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "유저 에이전트 코드", required = true)
    private Integer userAgentCd;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "첨부파일 개수", required = true)
    private Integer attachCount;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "삭제여부", required = true)
    private String delYn;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "생성일시", required = true)
    private String regDate;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "수정일시", required = true)
    private String modifyDate;

    @JsonProperty
    @ApiModelProperty(notes = "구매후기첨부파일테이블 목록")
    private List<ReviewAttachFile> reviewAttachFileList;

    @JsonProperty
    @ApiModelProperty(notes = "구매후기좋아요테이블 목록")
    private List<ReviewLike> reviewLikeList;

    @JsonProperty
    @ApiModelProperty(notes = "구매후기신고테이블 목록")
    private List<ReviewReport> reviewReportList;

    @JsonProperty
    @ApiModelProperty(notes = "구매후기전시상태히스토리테이블 목록")
    private List<ReviewStatusHistory> reviewStatusHistoryList;

    @JsonProperty
    @ApiModelProperty(notes = "성인 상품 여부")
    private Boolean isAdult;

    @JsonProperty
    @ApiModelProperty(notes = "상품 상세일 경우 자신이 좋아요를 선택할 구매후기 여부")
    private Boolean isFavorited;

    @JsonProperty
    @ApiModelProperty(notes = "상품 상세에서 자신의 구매후기 여부")
    private Boolean isMine;

    @JsonProperty
    @ApiModelProperty(notes = "사용자 ID")
    private String userId;

    @JsonProperty
    @ApiModelProperty(notes = "추천수")
    private Integer reviewLikeCount;

    @JsonProperty
    @ApiModelProperty(notes = "자신이 신고한 구매후기인지 여부")
    private Boolean isReported;

    @JsonProperty
    @ApiModelProperty(notes = "주문에 대한 정보(서버에서 사용하기 위한 용도)")
    private OrderInfo orderInfo;

    @JsonProperty
    @ApiModelProperty(notes = "블라인드 요청에 관한 내용")
    private ReviewBlindRequestDto blindRequest;

    @JsonProperty
    @ApiModelProperty(notes = "상품 판매중 여부")
    private String saleStatus;

    @JsonProperty
    @ApiModelProperty(notes = "블라인드 상태 코드 ( 1:'미신청', 2:'신청', 3:'반려', 4:'승인', 5:'미신청'-반려상태에서 노출여부 Y로 수정한 경우 )")
    private Integer blindStatusCode;

    @JsonProperty
    @ApiModelProperty(notes = "블라인드 상태 명")
    private String blindStatusName;

    @JsonProperty
    @ApiModelProperty(notes = "서비스 구분 (1 = 위메프, 2 = 히든프라이스)")
    private Integer serviceCd;

    @JsonProperty
    @ApiModelProperty(notes = "리뷰 채널(WMP: 위메프리뷰, W_STYLE: W스타일 리뷰)")
    private String reviewChannel;

    /**
     * 생성자.
     */
    public Review() {
        init();
    }

    public Review(Long reviewSeq) {
        this.reviewSeq = reviewSeq;
        init();
    }

    private void init() {
        reviewAttachFileList = new ArrayList<>();
        reviewLikeList = new ArrayList<>();
        reviewReportList = new ArrayList<>();
        reviewStatusHistoryList = new ArrayList<>();
        isAdult = false;
    }
}
