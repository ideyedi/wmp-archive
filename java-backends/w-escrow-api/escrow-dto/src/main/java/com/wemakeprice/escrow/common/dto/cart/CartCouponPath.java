package com.wemakeprice.escrow.common.dto.cart;

import com.wemakeprice.escrow.common.dto.BaseModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * Created by we on 2017- 2- 14.
 */
@Data
@EqualsAndHashCode(callSuper=false)
@ApiModel("주문서쿠폰팝업정보")
public class CartCouponPath extends BaseModel implements Serializable{

    @ApiModelProperty(value = "장바구니쿠폰통로번호", required = true, position = 1)
    private long cartCouponpathNo;
    @ApiModelProperty(value = "장바구니통로번호", required = true, position = 2)
    private long cartPathNo;
    @ApiModelProperty(value = "생성일시", required = true, position = 3)
    private Date createDt;
    @ApiModelProperty(notes = "회원일련번호", required = true, position = 4)
    private long mid;
    @ApiModelProperty(notes = "장바구니UniqueKey 값", required = true, position = 4)
    private String sessionId;
    @ApiModelProperty(value = "상품번호", position = 5)
    private long prodNo;
    @ApiModelProperty(value = "상품명", position = 6)
    private String prodNm;
    @ApiModelProperty(value = "썸네일이미지(70x70)", position = 7)
    private String imgUrl;
    @ApiModelProperty(value = "대카테고리코드", position = 8)
    private int lcateCd;
    @ApiModelProperty(value = "중카테고리코드", position = 9)
    private int mcateCd;
    @ApiModelProperty(value = "소카테고리코드", position = 10)
    private int scateCd;
    @ApiModelProperty(value = "세카테고리코드", position = 11)
    private int dcateCd;
    @ApiModelProperty(value = "판매가격(상품가격)", position = 12)
    private long salePrice;
    @ApiModelProperty(value = "판매수량(SUM(옵션수량))", position = 13)
    private long salePriceQty;
    @ApiModelProperty(value = "배송정책번호", position = 14)
    private String shipPolicyNo;
    @ApiModelProperty(value = "배송비", position = 15)
    private long shipFee;
    @ApiModelProperty(value = "배송유형(COND:조건부,FIXED:유료,FREE:무료)", position = 16)
    private String shipType;
    @ApiModelProperty(value = "조건부배송비", position = 17)
    private long freeCondition;
    @ApiModelProperty(value = "묶음종류(PRD:상품,BND:묶음)", position = 6)
    private String bundleKind;
    @ApiModelProperty(value = "선결제여부(Y:선불,N:착불)", position = 6)
    private String prepaymentYn;
    @ApiModelProperty(value = "차등여부", position = 6)
    private String diffYn;
    @ApiModelProperty(value = "차등수량", position = 6)
    private int diffCount;
    @ApiModelProperty(value = "배송판매가격(묶음배송상품 총판매금액)", position = 6)
    private long shipSalePrice;
    @ApiModelProperty(value = "상품유형 (N:새상품, U:중고, R:리퍼, B:반품(리세일), O:주문제작, E:E티켓, L:지역상품)")
    private String prodType;
    @ApiModelProperty(value = "등록일자", position = 7)
    private Date regDt;
    @ApiModelProperty(value = "수정일자", position = 8)
    private Date chgDt;
    @ApiModelProperty(value = "상품가격(옵션가포함)", position = 12)
    private long totalAmount;
}
