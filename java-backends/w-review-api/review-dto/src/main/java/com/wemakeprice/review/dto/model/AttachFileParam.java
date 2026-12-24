package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by we on 2016. 7. 25..
 */
@Data
@Api(description = "첨부 파일 기본 정보")
public class AttachFileParam implements Serializable{
    private static final long serialVersionUID = 4215163407850735320L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "파일 저장 경로", required = true)
    private String path;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "파일명", required = true)
    private String name;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "썸네일 PC 용 확장자", required = true)
    private String thumbPcExt;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "썸네일 모바일 용 확장자", required = true)
    private String thumbMobileExt;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "가로 사이즈 pixel", required = true)
    private Integer width;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "세로 사이즈 pixel", required = true)
    private Integer height;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "첨부 파일 SEQ (DataType Long)", required = true)
    private Long attachSeq;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 SEQ (DataType Long)", required = true)
    private Long reviewSeq;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "첨부파일이 있을 경우 썸네일 파일 정보", required = true)
    private ThumbnailDataParam thumbData;

}
