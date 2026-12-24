package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@Api(description = "상품 상세 구매후기 탭 구매후기 정보")
public class ProdInfoReviewTabInfo implements Serializable {
    private static final long serialVersionUID = 3480292108589504132L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 SEQ(dataType Long)", required = true)
    private Long reviewSeq;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기내용", required = true)
    private String content;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "전체만족도", required = true)
    private Integer totalSatisfaction;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "전체만족도 / 2 = 평점.", required = true)
    private Float totalSatisfactionPoint;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "생성일시", required = true)
    private String regDate;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 좋아요 개수", required = true)
    private Integer reviewLikeCount;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "주문 정보", required = true)
    private OrderInfo orderInfo;

    @JsonInclude(JsonInclude.Include.NON_DEFAULT)
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "원본 이미지 정보", required = true)
    private Image image;

    @JsonInclude(JsonInclude.Include.NON_DEFAULT)
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "PC 섬네일 이미지 정보", required = true)
    private Image thumbImage;

    @JsonInclude(JsonInclude.Include.NON_DEFAULT)
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "MOBILE 섬네일 이미지 정보", required = true)
    private Image mobileThumbImage;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "좋아요 선택 여부 (default:false)", required = true)
    private Boolean isFavorited = false;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "자신이 쓴 구매후기 여부", required = true)
    private Boolean isMine = false;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "자신이 신고한 구매후기 여부(신고한 구매후기일 경우 : true)", required = true)
    private Boolean isReported = false;

    @JsonProperty(value = "isAdult", required = true)
    @ApiModelProperty(notes = "현재 리뷰의 상품이 성인딜인지 여부", required = true)
    private Boolean isAdult = false;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 작성자 ID(마스킹 적용 후 상태)", required = true)
    private String userId;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "체험단 여부", required = true)
    private Boolean isExperienceGroup;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "랭킹 뱃지", required = true)
    private String rankingBadge;
}
