package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "첨부파일 썸네일 저장 후 넘어오는 데이터")
public class ThumbnailDataParam implements Serializable {
    private static final long serialVersionUID = 8998027047762449391L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "PC 용 썸네일 파일명", required = true)
    private String pcThumbFilePath;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "PC 용 썸네일 파일 사이즈", required = true)
    private Integer pcThumbFileSize;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "모바일용 썸네일 파일명", required = true)
    private String mobileThumbFilePath;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "모바일 용 썸네일 파일 사이즈", required = true)
    private Integer mobileThumbFileSize;

}
