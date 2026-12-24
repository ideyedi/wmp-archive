package com.wemakeprice.escrow.common.dto.order.complete;

import com.wemakeprice.escrow.common.dto.BaseModel;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * Created by we on 2017- 2- 14.
 */
@Data
@EqualsAndHashCode(callSuper = false)
@ApiModel("주문완료-결제정보")
public class OrderCompletePaymentInfo extends BaseModel implements Serializable {

    @ApiModelProperty(value = "결제수단(CARD,VBANK,PHONE,RBANK,EASY)", required = true, position = 1)
    private String parentMethodCd;
    @ApiModelProperty(value = "상세결제수단코드", required = true, position = 2)
    private String methodCd;
    @ApiModelProperty(value = "상세결제수단명", required = true, position = 3)
    private String methodNm;
    @ApiModelProperty(value = "신용카드할부개월(0:일시불,1:1개월....)", required = true, position = 3)
    private long cardQuota;
    @ApiModelProperty(value = "무이자여부(Y:유이자,N무이자)", required = true, position = 4)
    private String cardInterestYn;
    @ApiModelProperty(value = "가상계좌발급번호", required = true, position = 5)
    private String vbankNo;
    @ApiModelProperty(value = "무통장입금기한", required = true, position = 6)
    private String vbankExpireDt;
    @ApiModelProperty(value = "결제금액", position = 7)
    private long pgAmount;
    @ApiModelProperty(value = "포인트사용금액", position = 8)
    private long pointAmount;
    @ApiModelProperty(value = "비회원주문여부", position = 9)
    private String nonmemberOrderYn;

    @ApiModelProperty(notes = "위메프페이 결제수단")
    private String easyMethodCd;
    @ApiModelProperty(notes = "위메프페이 상세 결제수단")
    private String easyMethodDetailCd;
    @ApiModelProperty(notes = "위메프페이 PG 구분코드")
    private String easyMethodPgCd;
    // Log API(OrderHistory)를 위해 필요
    @ApiModelProperty(value = "주문대상상품Key", position = 10)
    private long cartPathNo;

    /**
     * FRONT 화면에서 사용
     **/
    //무통장여부
    public boolean getParentMethodCheck() {
        return this.parentMethodCd.equals(ParentMethodCd.VBANK.getName());
    }

    //카드 할부개월 및 유이자/무이자 노출
    public String getCardQuotaDisplay() {
        String rtnStr = "일시불";
        if (cardQuota == 1) {
            return rtnStr;
        }
        if ("N".equals(cardInterestYn)) {
            rtnStr = cardQuota + "개월(무이자)";
        } else {
            rtnStr = cardQuota + "개월";
        }
        return rtnStr;
    }
    /** //FRONT 화면에서 사용 **/
}
