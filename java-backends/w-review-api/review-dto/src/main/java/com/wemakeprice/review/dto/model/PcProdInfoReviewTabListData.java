package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "상품 상세 구매후기 탭 구매후기 리스트")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PcProdInfoReviewTabListData implements Serializable {
    private static final long serialVersionUID = 546730844009672263L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 리스트", required = true)
    private PcProdInfoReviewList reviewList;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "전체 평점 및 별점 별 구매후기 개수", required = true)
    private SatisfactionInfo satisfactionInfo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "SNS 공유 기능의 사용 on/off (true - SNS 공유 기능 사용, false - SNS 공유 기능 미사용)", required = true)
    private boolean useSnsShare;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "포토 구매후기 전체 카운트", required = true)
    private int photoTotalCount;

    @JsonProperty
    @ApiModelProperty(notes = "포인트 적립 사용 여부<br/>true - 포인트 적립 사용<br/>false - 포인트 적립 미사용(default : false)")
    private boolean usePointSave = false;

    @JsonProperty
    @ApiModelProperty(notes = "포인트 적립 관련 정보")
    private PcPointSaveInformationView pointSaveInformation;

    @JsonProperty
    @ApiModelProperty(notes = "구매후기 노출여부(P:평점만 노출, N:제한없음)")
    private String reviewDispYn;

    @JsonProperty
    @ApiModelProperty(notes = "상품 승계여부 (Y:승계된 상품)")
    private String legacyProdYn;

    @JsonProperty
    @ApiModelProperty(notes = "승계된 상품의 딜 아이디")
    private Long dealId;

    @JsonProperty
    @ApiModelProperty(notes = "승계된 상품의 옵션 아이디")
    private Long optionId;

    @JsonProperty
    @ApiModelProperty(notes = "승계된 상품의 레거시 구매후기 작성 건수")
    private int legacyReviewCount;
}
