package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.review.dto.model.front.OptionInfoResponse;

import java.util.List;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * option list 정보를 호출하여 가져오는 리스트 정보.
 */
@Data
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class OptionListResponseDto {

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "주문 번호", required = true)
    private Long orderNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품 번호", required = true)
    private Long prodNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "옵션 합계 금액", required = true)
    private Integer totalAmount;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "옵션 총 개수", required = true)
    private Integer totalCount;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "선택 옵션 사용 여부 - Y or N", required = true)
    private String optSelUseYn;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "텍스트 옵션 사용 여부 - Y or N", required = true)
    private String optTxtUseYn;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "옵션 개별 정보", required = true)
    private List<OptionInfo> list;

}
