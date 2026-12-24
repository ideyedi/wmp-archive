package com.wemakeprice.escrow.common.dto.chatBot;

import com.wemakeprice.escrow.common.dto.BaseModel;
import com.wemakeprice.escrow.common.dto.prod.OptionSelValue;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper=false)
@Api(description = "챗봇-장바구니추가정보")
public class ChatBotCartOption extends BaseModel {

    @ApiModelProperty(notes = "옵션번호", required = true)
    private long optNo;
    @ApiModelProperty(notes = "상품텍스트옵션1타이틀", required = true)
    private String prodTopt1Title;
    @ApiModelProperty(notes = "상품텍스트옵션2타이틀", required = true)
    private String prodTopt2Title;
    @ApiModelProperty(notes = "텍스트옵션1타이틀", required = true)
    private String topt1Title;
    @ApiModelProperty(notes = "텍스트옵션2타이틀", required = true)
    private String topt2Title;
    @ApiModelProperty(notes = "텍스트옵션1값", required = true)
    private String topt1Val;
    @ApiModelProperty(notes = "텍스트옵션2값", required = true)
    private String topt2Val;
    @ApiModelProperty(notes = "수량", required = true)
    private int qty;
    @ApiModelProperty(notes = "선택옵션목록")
    private List<OptionSelValue> selectedOptions;
}
