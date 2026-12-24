package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import org.apache.ibatis.type.Alias;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api("구매후기 수정 창에 필요한 인자")
@Alias("reviewInfoParam")
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class ReviewInfoParam implements Serializable{
    private static final long serialVersionUID = -8822840688109176654L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "유저 mid", required = true)
    private Long mId;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 seq", required = true)
    private Long reviewSeq;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "노출 여부", required = true)
    private String exposureYn;
}
