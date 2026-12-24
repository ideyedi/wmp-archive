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
@EqualsAndHashCode(callSuper = false)
@ApiModel("장바구니주문추가정보")
public class CartPath extends BaseModel implements Serializable {

    @ApiModelProperty(value = "장바구니통로순번", required = true, position = 1)
    private long cartPathSeq;
    @ApiModelProperty(value = "장바구니순번", required = true, position = 2)
    private long cartSeq;
    @ApiModelProperty(value = "장바구니통로번호(암호화해서 전송)", required = true, position = 3)
    private long cartPathNo;
    @ApiModelProperty(value = "장바구니번호", required = true, position = 4)
    private long cartNo;
    @ApiModelProperty(value = "딜번호", required = true, position = 5)
    private long dealNo;
    @ApiModelProperty(value = "상품번호", required = true, position = 6)
    private long prodNo;
    @ApiModelProperty(value = "옵션번호", position = 7)
    private long optNo;
    @ApiModelProperty(value = "텍스트옵션1타이틀", position = 8)
    private String topt1Title;
    @ApiModelProperty(value = "텍스트옵션1값", position = 9)
    private String topt1Val;
    @ApiModelProperty(value = "텍스트옵션2타이틀", position = 10)
    private String topt2Title;
    @ApiModelProperty(value = "텍스트옵션2값", position = 11)
    private String topt2Val;
    @ApiModelProperty(value = "수량", position = 12)
    private int qty;
    @ApiModelProperty(value = "상품가격", position = 13)
    private long salePrice;
    @ApiModelProperty(value = "등록일자", position = 15)
    private Date regDt;
    @ApiModelProperty(value = "수정일자", position = 16)
    private Date chgDt;
    // 옵션 추가가격
    private long optPrice;

    public static CartPath createWithOptPrice(long prodNo, long optNo, long optPrice){
        CartPath cartPath = new CartPath();
        cartPath.setProdNo(prodNo);
        cartPath.setOptNo(optNo);
        cartPath.setOptPrice(optPrice);
        return cartPath;
    }
}
