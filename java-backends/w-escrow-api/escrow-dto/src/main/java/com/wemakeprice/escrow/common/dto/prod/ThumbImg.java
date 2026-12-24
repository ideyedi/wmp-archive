package com.wemakeprice.escrow.common.dto.prod;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
@ApiModel("Front > 메인이미지정보 > 썸네일")
public class ThumbImg {
    @ApiModelProperty(value = "썸네일 이미지경로", required = true, position = 4)
    private String imgUrl;
    @ApiModelProperty(value = "썸네일 이미지가로사이즈", required = true, position = 5)
    private int imgWidth = 70;
    @ApiModelProperty(value = "썸네일 이미지세로사이즈", required = true, position = 6)
    private int imgHeight = 70;
}
