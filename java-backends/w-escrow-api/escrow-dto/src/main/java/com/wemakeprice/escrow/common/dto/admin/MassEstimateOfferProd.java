package com.wemakeprice.escrow.common.dto.admin;

import com.wemakeprice.escrow.common.dto.prod.OptionSelValue;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.stream.Collectors;

@Data
@Api(description = "대량견적신청상품")
public class MassEstimateOfferProd {

    @ApiModelProperty(value = "상품번호", position = 1)
    private long prodNo;
    @ApiModelProperty(value = "상품명", position = 2)
    private String prodNm;
    @ApiModelProperty(value = "옵션번호", position = 3)
    private long optNo;
    @ApiModelProperty(value = "옵션1값", position = 4)
    private String opt1Val;
    @ApiModelProperty(value = "옵션2값", position = 5)
    private String opt2Val;

    public String getOpt1Val() {
        if (!ObjectUtils.isEmpty(selectedOptions)) {
            //todo bizmall 다음 배포때 삭제
            return selectedOptions.get(0).getOptVal();
        } else {
            if (!ObjectUtils.isEmpty(selOptVal)) {
                return selOptVal.get(0);
            } else {
                return opt1Val;
            }
        }
    }

    public String getOpt2Val() {
        if (!ObjectUtils.isEmpty(selectedOptions) && selectedOptions.size() > 1) {
            //todo bizmall 다음 배포때 삭제
            List<String> optVales = selectedOptions.subList(1, selectedOptions.size()).stream()
                    .filter(o -> !ObjectUtils.isEmpty(o.getOptVal()))
                    .map(OptionSelValue::getOptVal)
                    .collect(Collectors.toList());
            return String.join(" | ", optVales);
        } else {
            if (!ObjectUtils.isEmpty(selOptVal) && selOptVal.size() > 1) {
                List<String> optVales = selOptVal.subList(1, selOptVal.size()).stream()
                        .filter(o -> !ObjectUtils.isEmpty(o))
                        .collect(Collectors.toList());
                return String.join(" | ", optVales);
            } else {
                return opt2Val;
            }
        }
    }
    @Deprecated //todo bizmall 다음 배포때 삭제
    private List<OptionSelValue> selectedOptions;
    private List<String> selOptVal; //선택옵션목록
    @ApiModelProperty(value = "텍스트옵션1타이틀", position = 6)
    private String topt1Title;
    @ApiModelProperty(value = "텍스트옵션2타이틀", position = 7)
    private String topt2Title;
    @ApiModelProperty(value = "텍스트옵션1값", position = 8)
    private String topt1Val;
    @ApiModelProperty(value = "텍스트옵션2값", position = 9)
    private String topt2Val;
    @ApiModelProperty(value = "파트너ID", position = 10)
    private String partnerId;
    @ApiModelProperty(value = "파트너명", position = 11)
    private String partnerNm;
    @ApiModelProperty(value = "수량", position = 12)
    private long qty;
    @ApiModelProperty(value = "판매가격", position = 13)
    private long salePrice;
}