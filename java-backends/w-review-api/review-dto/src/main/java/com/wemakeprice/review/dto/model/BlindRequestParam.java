package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api("Biz 에서 블라인드 요청한 경우의 param")
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class BlindRequestParam {

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "파트너 회사 ID", required = true)
    private String companyId;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "파트너 회사 명", required = true)
    private String companyName;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "작성자 mid", required = true)
    private Long mId;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "블라인드 요청 사유", required = true)
    private String blindReason;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "블라인드 요청 구매후기 seq", required = true)
    private Long reviewSeq;

    public BlindRequestParam(Long reviewSeq) {
        this.reviewSeq = reviewSeq;
    }

    public BlindRequestParam() {
    }
}
