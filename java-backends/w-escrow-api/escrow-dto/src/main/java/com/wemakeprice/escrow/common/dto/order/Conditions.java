package com.wemakeprice.escrow.common.dto.order;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import static com.wemakeprice.escrow.common.Constants.CONDITION_TYPE_A;
import static com.wemakeprice.escrow.common.Constants.CONDITION_TYPE_B;
import static com.wemakeprice.escrow.common.Constants.CONDITION_TYPE_C;
import static com.wemakeprice.escrow.common.Constants.CONDITION_TYPE_D;
import static com.wemakeprice.escrow.common.Constants.PROD_SHIP_METHOD_OD;
import static com.wemakeprice.escrow.common.Constants.PROD_SHIP_METHOD_OP;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_TRANS_TYPE_C;

/**
 * Created by dhyoo on 2018. 02. 28..
 */
@Data
@Api(description = "개인정보 3자 제공을 위한 메소드")
public class Conditions {

    @ApiModelProperty(value = "거래유형 (C:위탁, D:직매입)", required = true, position = 4)
    private String transType;
    @ApiModelProperty(value = "파트너ID", required = true, position = 7)
    private String partnerId;
    @ApiModelProperty(value = "파트너이름", required = true, position = 7)
    private String partnerNm;
    //OP : 배송방법(해외구매대행-택배배송)
    //OD : 배송방법(해외구매대행-직접배송)
    //KP : 배송방법(택배배송)
    //KD : 배송방법(직접배송)
    @ApiModelProperty(value = "배송방법 (...)", required = true, position = 7)
    private String shipMethod;

    @ApiModelProperty(value = "개인정보 UI 타입 A: 위탁 : 배송방법 일반 , B: 위탁 : 배송방법 해외 , C 직매입", required = true, position = 7)
    public String getShowType() {
        if (getTransType().equals(ORDER_PROD_TRANS_TYPE_C) && !(getShipMethod().equals(PROD_SHIP_METHOD_OD) || getShipMethod().equals(PROD_SHIP_METHOD_OP))) {//위탁이고 일반일 경우엔 타입 A
            return CONDITION_TYPE_A;
        } else if (getTransType().equals(ORDER_PROD_TRANS_TYPE_C) && (getShipMethod().equals(PROD_SHIP_METHOD_OD) || getShipMethod().equals(PROD_SHIP_METHOD_OP))) {//위탁이고 해외배송일 경우엔 타입 B
            return CONDITION_TYPE_B;
        }

        if (getTransType().equals(CONDITION_TYPE_D)) {
            return CONDITION_TYPE_C;
        }
        return null;
    }

}

