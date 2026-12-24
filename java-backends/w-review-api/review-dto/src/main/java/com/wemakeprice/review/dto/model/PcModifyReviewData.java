package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.review.dto.model.Image;
import com.wemakeprice.review.dto.model.RegistBenefitGuide;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "구매후기 수정 반환 데이터")
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class PcModifyReviewData implements Serializable {
    private static final long serialVersionUID = -4737541897581442907L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 SEQ(dataType Long)", required = true)
    private Long reviewSeq;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기내용", required = true)
    private String content;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "주문만족도", required = true)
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
    @ApiModelProperty(notes = "섬네일 이미지 정보", required = true)
    private Image mobileThumbImage;

    @JsonProperty
    @ApiModelProperty(notes = "상품 대표 썸네일 정보")
    private Image prodThumbImg;

    @JsonProperty
    @ApiModelProperty(notes = "상품명")
    private String prodNm;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 등록 혜택 안내", required = true)
    private RegistBenefitGuide registBenefitGuide;

    @JsonProperty
    @ApiModelProperty(notes = "구매후기 노출여부(P:평점만 노출, N:제한없음)")
    private String reviewDispYn;

}
