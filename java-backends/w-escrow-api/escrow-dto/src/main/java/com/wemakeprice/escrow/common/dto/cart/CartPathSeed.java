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
@ApiModel("장바구니주문정보")
public class CartPathSeed extends BaseModel implements Serializable{

    @ApiModelProperty(value = "장바구니통로번호", required = true, position = 1)
    private long cartPathNo;
    @ApiModelProperty(value = "장바구니번호", required = true, position = 2)
    private long cartNo;
    @ApiModelProperty(value = "회원일련번호", required = true, position = 3)
    private long mid;
    @ApiModelProperty(notes = "세션아이디", required = true, position = 4)
    private String sessionId;
    @ApiModelProperty(value = "장바구니통로정보 생성일", position = 5)
    private Date createDt;
    @ApiModelProperty(value = "실시간 재고체크시 문제가 발생하는 파트너ID", position = 6)
    private String partnerId;
    @ApiModelProperty(value = "주문여부", position = 6)
    private String orderYn;
    @ApiModelProperty(value = "등록일자", position = 7)
    private Date regDt;
    @ApiModelProperty(value = "수정일자", position = 8)
    private Date chgDt;

}
