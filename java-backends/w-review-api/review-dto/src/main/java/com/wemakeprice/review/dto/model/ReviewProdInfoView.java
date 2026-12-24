package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Created by we on 2016. 8. 14..
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Api("상품 상세에서 뿌려줄 구매후기 총 개수와 상품 평점을 반환.")
public class ReviewProdInfoView extends DefaultJsonView implements Serializable{
    private static final long serialVersionUID = -1277717744171380841L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품에 대한 구매후기 정보", required = true)
    private ReviewProdInfo data;
}
