package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "구매후기 등록 시 포인트 관련 안내 문구 배너 등의 정보")
public class PointSaveInformationView {

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "포인트 적립 안내문구 큰 글자", required = true)
    private String guide;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "포인트 적립 안내문구 작은 글자", required = true)
    private String subGuide;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 작성 창의 하단에 나오는 구매후기 작성 시 포인트 적립 안내 배너 정보", required = true)
    private LinkData link;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 작성창에 나오는 사진첨부 마크 옆의 문구", required = true)
    private String photoInformation;
}
