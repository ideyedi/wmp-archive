package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api("어드민에서 블라인드 요청 승인/반려할 경우의 param")
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class BlindApprovalParam {

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "블라인드 요청 테이블 seq", required = true)
    private Long blindSeq;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "수정한 admin 사번", required = true)
    private String empNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "수정한 admin 이름", required = true)
    private String empNm;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "수정한 admin email", required = true)
    private String empEmail;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "수정한 admin 승인/반려 y/n", required = true)
    private String approvalYn;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "수정한 admin 승인/반려 사유", required = true)
    private String reason;

    public BlindApprovalParam(Long blindSeq) {
        this.blindSeq = blindSeq;
    }

    public BlindApprovalParam() {
    }
}
