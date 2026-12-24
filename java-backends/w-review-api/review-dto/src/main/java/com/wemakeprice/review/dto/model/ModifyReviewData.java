package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "구매후기 수정 반환 데이터")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ModifyReviewData implements Serializable {
    private static final long serialVersionUID = 3097380696009245533L;

    @JsonProperty
    @ApiModelProperty(notes = "작성 시 유의 사항")
    private GuideContent writeWarning;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 SEQ(dataType Long)", required = true)
    private Long reviewSeq;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기내용", required = true)
    private String content;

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
    @ApiModelProperty(notes = "생성일시", required = true)
    private String regDate;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "옵션 명", required = true)
    private String optTitle;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "섬네일 이미지 정보", required = true)
    private Image thumbImage;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "모바일 섬네일 이미지 정보", required = true)
    private Image mobileThumbImage;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 내용 제한 정보", required = true)
    private ContentLimit contentLimit;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품 ID", required = true)
    private Long prodNo;

    @JsonProperty
    @ApiModelProperty(notes = "구매후기 등록 혜택 안내")
    private RegistBenefitGuide registBenefitGuide;

    @JsonProperty
    @ApiModelProperty(notes = "구매후기 수정 시 포인트 관련 안내 문구 배너 등의 정보(모바일 사용)")
    private PointSaveInformationView pointSaveInformation;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 작성자 mid", required = true)
    private Long reviewMId;

}
