package com.wemakeprice.review.dto.model.view;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.review.dto.model.DefaultJsonView;
import com.wemakeprice.review.dto.model.PcProdInfoReviewTabListData;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@Api(description = "상품 상세 구매후기 탭 구매후기 리스트")
public class PcProdInfoReviewTabList extends DefaultJsonView implements Serializable {
    private static final long serialVersionUID = 7806718983466176831L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품 상세 구매후기 탭 구매후기 리스트", required = true)
    private PcProdInfoReviewTabListData data;

}
