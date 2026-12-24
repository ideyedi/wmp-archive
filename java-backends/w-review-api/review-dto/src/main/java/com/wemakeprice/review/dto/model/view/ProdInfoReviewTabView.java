package com.wemakeprice.review.dto.model.view;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.review.dto.model.ProdInfoReviewTabViewData;
import com.wemakeprice.review.dto.model.DefaultJsonView;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@Api(description = "상품 상세 구매후기 탭 뷰 반환 모델")
public class ProdInfoReviewTabView extends DefaultJsonView implements Serializable {
    private static final long serialVersionUID = 3126564959244091365L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품 상세 구매후기 탭 뷰 데이터", required = true)
    private ProdInfoReviewTabViewData data;
}
