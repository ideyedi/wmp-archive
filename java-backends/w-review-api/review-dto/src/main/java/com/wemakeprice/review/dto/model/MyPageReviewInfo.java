package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@Api(description = "구매후기 마이페이지 뷰 모델 - 모바일")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MyPageReviewInfo implements Serializable {

    private static final long serialVersionUID = 7019738041526382570L;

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
    @ApiModelProperty(notes = "주문 정보", required = true)
    private OrderInfo orderInfo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "섬네일 이미지 정보", required = true)
    private Image thumbImage;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "블라인드 여부 (default:false)", required = true)
    private Boolean isBlocked = false;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "성인 상품 여부 (default:false)", required = true)
    private Boolean isAdult = false;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "좋아요 건수", required = true)
    private Integer likeCount;

    @JsonProperty
    @ApiModelProperty(notes = "구매후기 노출여부(P:평점만 노출, N:제한없음)")
    private String reviewDispYn;
}
