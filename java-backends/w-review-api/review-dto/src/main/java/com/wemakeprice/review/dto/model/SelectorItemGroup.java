package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import java.io.Serializable;
import java.util.LinkedList;
import java.util.List;
import lombok.Data;

@Data
@Api(description = "모바일앱에서 선택형 옵션(SelectBox)을 구성하는데 사용되는 옵션 그룹 객체.")
public class SelectorItemGroup implements Serializable {

    private static final long serialVersionUID = -6175335953948750870L;

    public SelectorItemGroup(String groupName, int groupCode) {
        this.selectorItemGroupName = groupName;
        this.selectorItemGroupCode = groupCode;
    }

    @JsonProperty
    @ApiModelProperty(notes = "선택형 옵션의 명칭")
    private String selectorItemGroupName;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "선택형 옵션의 코드")
    private int selectorItemGroupCode;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "선택형 옵션의 아이템 리스트")
    private List<SelectorItem> selectorItemList = new LinkedList<>();

    public void addSelectorItem(SelectorItem selectorItem) {
        selectorItemList.add(selectorItem);
    }
}
