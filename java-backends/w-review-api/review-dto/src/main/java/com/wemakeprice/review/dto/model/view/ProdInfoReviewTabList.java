package com.wemakeprice.review.dto.model.view;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.review.dto.model.ProdInfoReviewTabListData;
import com.wemakeprice.review.dto.model.DefaultJsonView;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Created by khw on 2016. 7. 24..
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Api(description = "상품 상세 구매후기 탭 구매후기 리스트")
public class ProdInfoReviewTabList extends DefaultJsonView implements Serializable{
    private static final long serialVersionUID = 7514709063313734126L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품 상세 구매후기 탭 구매후기 리스트", required = true)
    private ProdInfoReviewTabListData data;
}
