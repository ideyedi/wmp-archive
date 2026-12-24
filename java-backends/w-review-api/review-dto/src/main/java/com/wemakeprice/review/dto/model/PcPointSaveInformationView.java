package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "구매후기 등록 시 포인트 관련 안내 문구 배너 등의 정보")
public class PcPointSaveInformationView implements Serializable {
    private static final long serialVersionUID = -561750719608778597L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "포인트 적립 안내문구", required = true)
    private String guide;

}
