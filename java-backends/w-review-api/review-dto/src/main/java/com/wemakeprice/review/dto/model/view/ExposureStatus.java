package com.wemakeprice.review.dto.model.view;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import java.io.Serializable;
import lombok.Data;

@Data
@Api(value = "블라인드 처리에 따른 게시 여부에 대한 정보")
public class ExposureStatus implements Serializable {

    private static final long serialVersionUID = -7999260060548039695L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "블라인드 처리된 상태의 노출 텍스트", required = true)
    private String exposureStatusTitle;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "노출 여부에 대한 플래그 정보", required = true)
    private boolean exposureYn;
}
