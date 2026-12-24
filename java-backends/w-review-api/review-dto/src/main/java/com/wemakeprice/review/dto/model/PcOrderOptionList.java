package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.review.dto.model.OrderOption;

import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "구매후기 작성 페이지에서 사용하는 옵션 리스트")
public class PcOrderOptionList implements Serializable {
    private static final long serialVersionUID = 1539163951880257732L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "옵션 리스트", required = true)
    private List<OrderOption> list;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "선택 옵션 사용 여부 - Y or N", required = true)
    private String optSelUseYn;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "텍스트 옵션 사용 여부 - Y or N", required = true)
    private String optTxtUseYn;
}
