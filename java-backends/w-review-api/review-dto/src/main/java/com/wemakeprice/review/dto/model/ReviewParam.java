package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "구매후기 입력 데이터 파라미터용")
public class ReviewParam implements Serializable {
    private static final long serialVersionUID = 549687178440472772L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "주문번호 (DataType Long)", required = true)
    @NotNull
    private Long orderNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기내용", required = true)
    private String content;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "주문만족도", required = true)
    @Min(value = 1, message = "주문 만족도는 1 ~ 5점 사이로 입력 가능합니다.")
    @Max(value = 5, message = "주문 만족도는 1 ~ 5점 사이로 입력 가능합니다.")
    @NotNull(message = "주문 만족도는 필수 입력 값입니다.")
    private Integer orderSatisfaction;

    @JsonProperty
    @ApiModelProperty(notes = "배송만족도")
    @Min(value = 1, message = "배송 만족도는 1 ~ 5점 사이로 입력 가능합니다.")
    @Max(value = 5, message = "배송 만족도는 1 ~ 5점 사이로 입력 가능합니다.")
    @NotNull(message = "배송 만족도는 필수 입력 값입니다.")
    private Integer shipSatisfaction;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "옵션 번호 (DataType Long)", required = true)
    @NotNull(message = "optNo 파라미터는 필수 입력 항목입니다.")
    private Long optNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "주문 옵션 번호 (DataType Long)", required = true)
    @NotNull(message = "orderOptNo 파라미터는 필수 입력 항목입니다.")
    private Long orderOptNo;

    @JsonProperty
    @ApiModelProperty(notes = "첨부 파일 ID - 1단계를 통해 업로드한 이미지의 SEQ (DataType Long)")
    private Long attachSeq;

    @JsonProperty
    @ApiModelProperty(notes = "구매후기 노출여부(P:평점만 노출, N:제한없음) - 구매후기 작성 창 정보에서 받은 정보 그대로 전달.")
    private String reviewDispYn;

    @JsonProperty
    @ApiModelProperty(notes = "포인트 적립 사용 여부 작성 창 호출시 받은 값 그대로 전달<br/>true - 포인트 적립 사용<br/>false - 포인트 적립 미사용(default : false)")
    private boolean usePointSave = false;

    @JsonProperty
    @ApiModelProperty(notes = "첨부파일이 있을 경우 넘어오는 썸네일 파일 정보(FRONT 서버에서 추가하는 정보)", hidden = true)
    private ThumbnailDataParam thumbData;

    @JsonProperty
    @ApiModelProperty(notes = "신고자 ID(마스킹 된 상태 - FRONT 서버에서 추가)", hidden = true)
    private String userId;

    @JsonProperty
    @ApiModelProperty(notes = "신고자 명(마스킹 된 상태 - FRONT 서버에서 추가)", hidden = true)
    private String userName;

    @JsonProperty(required = false)
    @ApiModelProperty(notes = "사용자 agent 정보 (FRONT 서버에서 추가)", hidden = true)
    private String userAgent;

}
