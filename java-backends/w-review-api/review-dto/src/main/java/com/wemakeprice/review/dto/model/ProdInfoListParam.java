package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import org.apache.ibatis.type.Alias;

import java.util.List;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by kihoonkim on 2016. 9. 6..
 */
@Data
@Api(description = "상품 관련 정보 파라미터")
@Alias("prodInfoListParam")
public class ProdInfoListParam {

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품 아이디 리스트", required = true)
    private List<Long> prodNoList;
}
