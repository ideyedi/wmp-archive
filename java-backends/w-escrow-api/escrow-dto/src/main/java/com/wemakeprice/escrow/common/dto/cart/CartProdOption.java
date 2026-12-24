package com.wemakeprice.escrow.common.dto.cart;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.escrow.common.dto.BaseModel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * Created by we on 2017- 2- 14.
 */
@Data
@EqualsAndHashCode(callSuper=false)
@Api(description = "장바구니")
public class CartProdOption extends BaseModel {

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "장바구니번호", required = true)
    private long cartNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "회원일련번호", required = true)
    private long mid;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "세션아이디", required = true)
    private String sessionId;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "장바구니순번", required = true)
    private String cartSeq;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품번호", required = true)
    private long prodNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "옵션번호", required = true)
    private long optNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "옵션1타이틀", required = true)
    private String topt1Title;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "옵션2타이틀", required = true)
    private String topt2Title;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "옵션1텍스트", required = true)
    private String topt1Val;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "옵션2텍스트", required = true)
    private String topt2Val;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "수량", required = true)
    private int qty;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품가격", required = true)
    private long salePrice;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "선택여부(Y/N)", required = true)
    private String selectionYn;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "배송정책번호", required = true)
    private int shipPolicyNo;

    @JsonProperty(required = true,  access = JsonProperty.Access.WRITE_ONLY)
    @ApiModelProperty(notes = "등록일", required = true)
    private Date regDt;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "변경일", required = true)
    private Date chgDt;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "회원여부", required = true)
    private String memberYn;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "옵션여부(Y/N)", required = true)
    private String optYn;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "텍스트형옵션여부(Y/N)", required = true)
    private String txtOptYn;

}
