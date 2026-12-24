package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;

@Data
@Api(description = "구매후기 마이페이지 뷰 모델 - 모바일")
public class WriteReviewData implements Serializable {
    private static final long serialVersionUID = -4843920518089620439L;

    @JsonProperty
    @ApiModelProperty(notes = "작성 시 유의 사항")
    private GuideContent writeWarning;

    @JsonProperty
    @ApiModelProperty(notes = "구매후기 등록 혜택 안내")
    private RegistBenefitGuide registBenefitGuide;

    @JsonProperty
    @ApiModelProperty(notes = "옵션 리스트")
    private OrderOptionList orderOptionList;

    @JsonProperty
    @ApiModelProperty(notes = "글자 입력수 제한")
    private ContentLimit contentLimit;

    @JsonProperty
    @ApiModelProperty(notes = "옵션 합계 금액이 포인트 지급 하한선보다 낮은지 여부<br/>true - 지급 하한선 미만<br/>false - 지급 하한선 이상<br/>default = false")
    private boolean isMinPrice = false;

    @JsonProperty
    @ApiModelProperty(notes = "포인트 적립 사용 여부<br/>true - 포인트 적립 사용<br/>false - 포인트 적립 미사용(default : false)")
    private boolean usePointSave = false;

    @JsonProperty
    @ApiModelProperty(notes = "구매후기 등록 시 포인트 관련 안내 문구 배너 등의 정보")
    private PointSaveInformationView pointSaveInformation;

    @JsonProperty
    @ApiModelProperty(notes = "상품 대표 썸네일 정보")
    private Image prodThumbImg;

    @JsonProperty
    @ApiModelProperty(notes = "상품명")
    private String prodNm;

    @JsonProperty
    @ApiModelProperty(notes = "구매후기 노출여부(P:평점만 노출, N:제한없음)")
    private String reviewDispYn;

}
