package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@Api(description = "상품 상세 구매후기 리스트 정보")
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class PcProdInfoReviewList implements Serializable {
    private static final long serialVersionUID = -1869072976571194349L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품 상세 구매후기 리스트", required = true)
    private List<ProdInfoReviewTabInfo> list;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "PC 타입일 경우 페이징 정보", required = true)
    private PcPaging paging;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "MOBILE 타입일 경우 페이징 정보", required = true)
    private MPaging mobilePaging;

}
