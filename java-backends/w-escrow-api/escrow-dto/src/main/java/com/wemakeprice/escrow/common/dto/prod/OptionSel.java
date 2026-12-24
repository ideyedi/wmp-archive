package com.wemakeprice.escrow.common.dto.prod;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.common.collect.Lists;
import com.wemakeprice.order.product.SelectedOption;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Data
@ApiModel("선택형옵션정보")
public class OptionSel {

    @ApiModelProperty(value = "사용여부 (Y:사용, N:미사용)", required = true, position = 1)
    private String optUseYn;
    @ApiModelProperty(value = "depth", position = 2)
    private int optDepth;
    @ApiModelProperty(value = "제목1")
    private String optTitle1;
    @ApiModelProperty(value = "제목2")
    private String optTitle2;
    @ApiModelProperty(value = "제목3")
    private String optTitle3;
    @ApiModelProperty(value = "제목4")
    private String optTitle4;
    @ApiModelProperty(value = "제목5")
    private String optTitle5;

    @ApiModelProperty(value = "선택형옵션정보-선택형옵션리스트 1뎁스", required = true, position = 5)
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<OptionSelValue> valueList = new ArrayList<>();


    public boolean isOptUse() {
        return "Y".equals(optUseYn);
    }

    public List<String> getOptTitles() {
        List<String> optTitles = Lists.newArrayList(optTitle1, optTitle2, optTitle3, optTitle4, optTitle5).stream()
            .filter(StringUtils::isNotEmpty)
            .collect(Collectors.toList());

        if (optTitles.size() >= optDepth) {
            return optTitles.subList(0, optDepth);
        } else {
            return optTitles;
        }
    }

    public SelectedOption getSelectedOption(long optNo) {
        return SelectedOption.create(valueList, optNo);
    }
}
