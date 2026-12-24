package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import javax.validation.constraints.Size;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "구매후기 인자 기본 모델")
public class ReviewParamDefaultData implements Serializable {
    private static final long serialVersionUID = 8431776472171934358L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기내용", required = true)
    @Size(min = 10, max = 500, message = "문자열은 10자 이상 500자 미만 작성 가능합니다.")
    private String content;

    @JsonProperty
    @ApiModelProperty(notes = "첨부 파일 ID - 1단계를 통해 업로드한 이미지의 SEQ (DataType Long) - default = 0L")
    private Long attachSeq = 0L;

    @JsonProperty
    @ApiModelProperty(notes = "첨부파일이 있을 경우 넘어오는 썸네일 파일 정보(FRONT 서버에서 추가하는 정보)", hidden = true)
    private ThumbnailDataParam thumbData;

}
