package com.wemakeprice.escrow.common.dto.prod;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("Front > 메인이미지정보 - 기획서 15P.7")
public class MainImg {
    public static final String DOCUMENT_PREFIX = "PROD_MAIN_IMG:";

    @ApiModelProperty(value = "메인이미지정보 > 원본", required = true, position = 1)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private OriginImg origin;
    @ApiModelProperty(value = "메인이미지정보 > 썸네일", required = true, position = 2)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private ThumbImg thumb;
}