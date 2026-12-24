package com.wemakeprice.escrow.common.dto.admin;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.escrow.common.dto.BaseModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * Created by we on 2017- 2- 14.
 */
@Data
@EqualsAndHashCode(callSuper=false)
@ApiModel("카드무이자정보")
public class CardFreeInterest extends BaseModel {

    @JsonProperty(required = true)
    @ApiModelProperty(value = "등록일자", required = true, position = 1)
    private String regDate;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "수단코드(카드사코드)", required = true, position = 2)
    private String methodCd;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "수단명(카드명)", required = true, position = 3)
    private String methodNm;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "결제금액", required = true, position = 3)
    private String amount;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "위메프무이자", required = true, position = 4)
    private String wmpInterset;
    @ApiModelProperty(value = "위메프무이자정보", required = true, position = 4)
    private String[] arrWmpInterset;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "LGU무이자", required = true, position = 6)
    private String lguInterset;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "이니시스무이자", required = true, position = 6)
    private String inicisInterset;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "KCP무이자", required = true, position = 7)
    private String kcpInterset;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "KICC무이자", required = true, position = 8)
    private String kiccInterset;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "이미지경로", required = true, position = 9)
    private String imgUrl;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "이미지넓이", required = true, position = 10)
    private String imgWidth;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "이미지높이", required = true, position = 11)
    private String imgHeight;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "위메프무이자텍스트정보", required = true, position = 4)
    private String wmpIntersetText;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "위메프무이자텍스트정보", required = true, position = 4)
    private List<String> wmpIntersetList;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "업데이트일시", required = true, position = 4)
    private String chgDt;

    //결제금액별 독립적인 정보를 가지기 위해 clone
    public Object clone() {
        try {
            CardFreeInterest cloneObj = (CardFreeInterest)super.clone();
            return cloneObj;
        } catch (CloneNotSupportedException e) {

        }
        return null;
    }
}
