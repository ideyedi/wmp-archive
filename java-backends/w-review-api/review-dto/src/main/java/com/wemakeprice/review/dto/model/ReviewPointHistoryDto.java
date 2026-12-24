package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import org.apache.ibatis.type.Alias;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api("구매후기 등록 시 포인트 적립이력을 저장하기 위한 DTO")
@Alias("pointHistory")
public class ReviewPointHistoryDto implements Serializable {
    private static final long serialVersionUID = -7277898201803705656L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "포인트 적립이력 SEQ(dataType Long)", required = true)
    private Long pointHistorySeq;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "포인트 적립 SEQ(dataType Long)", required = true)
    private Long reservePointId;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 SEQ(dataType Long)", required = true)
    private Long reviewSeq;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품 아이디 SEQ(dataType Long)", required = true)
    private Long prodNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 MId(dataType Long)", required = true)
    private Long reviewMId;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "포인트 타입(dataType String)", required = true)
    private String pointType;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "적립 포인트(dataType int)", required = true)
    private Integer pointValue;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "주문번호(Long)", required = true)
    private Long paymentId;

    @ApiModelProperty(notes = "삭제여부")
    private String delYn;

    @ApiModelProperty(notes = "생성일시")
    private String regDate;

    @ApiModelProperty(notes = "수정일시")
    private String modifyDate;
}
