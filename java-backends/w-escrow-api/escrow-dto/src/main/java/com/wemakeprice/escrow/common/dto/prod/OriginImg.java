package com.wemakeprice.escrow.common.dto.prod;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
@ApiModel("Front > 메인이미지정보 > 원본")
public class OriginImg {
    @ApiModelProperty(value = "이미지경로", required = true, position = 1)
    private String imgUrl;
    @ApiModelProperty(value = "이미지가로사이즈", required = true, position = 2)
    private int imgWidth;
    @ApiModelProperty(value = "이미지세로사이즈", required = true, position = 3)
    private int imgHeight;
}
