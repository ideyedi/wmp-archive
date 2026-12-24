package com.wemakeprice.escrow.common.dto.cart;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.escrow.common.dto.BaseModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Created by we on 2017- 2- 20.
 */
@Data
@EqualsAndHashCode(callSuper=false)
@ApiModel("장바구니옵션 - 저장")
public class CartOptionSave extends BaseModel {

    @ApiModelProperty(value = "세션아이디")
    private String sessionId;
    @ApiModelProperty(value = "회원일련번호")
    private long mid;
    @ApiModelProperty(notes = "cartSeq(내부생성용)", hidden = true)
    private long cartSeq;
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "옵션번호", required = true)
    private long optNo;
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "옵션 depth")
    private int depth;
    @ApiModelProperty(notes = "텍스트옵션1타이틀", required = true)
    private String topt1Title;
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "텍스트옵션2타이틀", required = true)
    private String topt2Title;
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "텍스트옵션1값", required = true)
    private String topt1Val;
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "텍스트옵션2값", required = true)
    private String topt2Val;

    public String getTopt1Title() {
        return topt1Title == null ? "" : topt1Title;
    }

    public String getTopt2Title() {
        return topt2Title == null ? "" : topt2Title;
    }

    public String getTopt1Val() {
        return topt1Val == null ? "" : topt1Val;
    }

    public String getTopt2Val() {
        return topt2Val == null ? "" : topt2Val;
    }
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "수량", required = true)
    private int qty;

    /** 옵션 상태 확인용 **/
    private String saleStatus;
    private String dispYn;
}
