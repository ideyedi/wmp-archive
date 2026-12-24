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
@Api(description = "구매후기 마이페이지 뷰 모델 - PC")
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class PcWriteReviewData implements Serializable {
    private static final long serialVersionUID = 4085269827411189720L;

    @JsonProperty
    @ApiModelProperty(notes = "옵션 리스트")
    private PcOrderOptionList orderOptionList;

//    @JsonProperty
//    @ApiModelProperty(notes = "일일 포인트 적립 구매후기 작성 개수 초과 여부<br/>true - 일일 작성 개수 초과<br/>false - 일일 작성 개수 이내<br/>default = false")
//    private boolean isOverDayLimit = false;

    @JsonProperty
    @ApiModelProperty(notes = "상품 당 포토후기 선착순에 포함되는지 여부<br/>true - 상품 당 포토후기 선착순에 포함<br/>false - 상품 당 포토후기 선착순에 포함되지 않음.<br/>default = false")
    private boolean isProdPhotoInclude = false;

    @JsonProperty
    @ApiModelProperty(notes = "옵션 합계 금액이 포인트 지급 하한선보다 낮은지 여부<br/>true - 지급 하한선 미만<br/>false - 지급 하한선 이상<br/>default = false")
    private boolean isMinPrice = false;

    @JsonProperty
    @ApiModelProperty(notes = "포인트 적립 사용 여부<br/>true - 포인트 적립 사용<br/>false - 포인트 적립 미사용(default : false)")
    private boolean usePointSave = false;

    @JsonProperty
    @ApiModelProperty(notes = "포인트 적립 관련 정보")
    private PcPointSaveInformationView pointSaveInformation;

    @JsonProperty
    @ApiModelProperty(notes = "구매후기 등록 혜택 안내")
    private RegistBenefitGuide registBenefitGuide;

    @JsonProperty
    @ApiModelProperty(notes = "상품 대표 썸네일 정보")
    private Image prodThumbImg;

    @JsonProperty
    @ApiModelProperty(notes = "상품명")
    private String prodNm;

    @JsonProperty
    @ApiModelProperty(notes = "구매후기 노출여부(P:평점만 노출, N:제한없음)")
    private String reviewDispYn;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "선택 옵션 사용 여부 - Y or N", required = true)
    private String optSelUseYn;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "텍스트 옵션 사용 여부 - Y or N", required = true)
    private String optTxtUseYn;
}
