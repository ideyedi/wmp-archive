package com.wemakeprice.review.dto.model.front;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Created by KwakJaeeun on 2016. 8. 4..
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Api(description = "프론트 API 에서 받아오는 상품 정보 (1개) 맵핑")
public class ProdInfoResponse extends FrontCommon {
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "실세 사용할 data 정보", required = true)
    private List<ProdInfoData> data;
}
