package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Api(description = "모바일앱에서 선택형 옵션(SelectBox)을 구성하는데 사용되는 옵션 아이템 객체.")
public class SelectorItem implements Serializable {

    private static final long serialVersionUID = -1482479569735927008L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "선택형 옵션의 명칭")
    private String selectorItemName;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "선택형 옵션의 값")
    private String selectorItemValue;
}
