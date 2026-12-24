package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import org.apache.ibatis.type.Alias;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api("구매후기 어드민 전시상태값 변경에 필요한 파라미터")
@Alias("adminStatusChangeParam")
public class AdminStatusChangeParam implements Serializable{
    private static final long serialVersionUID = 2578929107108255578L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "admin empNo", required = true)
    private String empNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "admin empNm", required = true)
    private String empNm;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "admin empEmail", required = true)
    private String empEmail;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "전시상태 변경 사유", required = true)
    private String reasonContent;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "변경될 블라인드 여부", required = true)
    private String blindYn;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "변경될 노출중지 여부", required = true)
    private String exposureYn;

}
