package com.wemakeprice.escrow.common.dto.payment;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "주문생성완료정보")
public class PaymentOrderReturn {

    @ApiModelProperty(notes = "회원일련번호", required = true, position = 1)
    private long mid;
    @ApiModelProperty(notes = "배송주소번호", required = true, position = 2)
    private long paymentNo;
    @ApiModelProperty(notes = "구매번호", required = true, position = 3)
    private long purchaseNo;
    @ApiModelProperty(notes = "배송주소번호", required = true, position = 4)
    private long shipAddrNo;
    @ApiModelProperty(notes = "PG리턴 코드", required = true, position = 5)
    private String receiveCd;
    @ApiModelProperty(notes = "PG리턴 메세지", required = true, position = 5)
    private String receiveMessage;
    @ApiModelProperty(notes = "결제상태코드(F1:비정상주문, F2:무통장입금대기, F3:결제완료 ... )", required = true, position = 6)
    private PaymentStatus paymentStatus;
    @ApiModelProperty(notes = "받는사람 성명", required = true, position = 7)
    private String BuyerNm;
    @ApiModelProperty(notes = "회원상태", required = true, position = 8)
    private String userStatus;
    @ApiModelProperty(notes = "장바구니SessionId(장바구니고유Key값)", required = true, position = 9)
    private String sessionId;

    /**
     * 주문완료에 필요한 Param Setting
     * 주문완료시 배송지주소(shipAddrNo),결제번호(paymentNo), 구매번호(purchaseNo), PG상태코드(receiveCd), 상태코드(paymentStatus)가 필요함
     */
    public static PaymentOrderReturn create(PaymentOrder paymentOrder) {
        PaymentOrderReturn paymentOrderReturn = new PaymentOrderReturn();
        paymentOrderReturn.setMid(paymentOrder.getPurchase().getMid());
        paymentOrderReturn.setShipAddrNo(paymentOrder.getBundleList().get(0).getShippingAddress().getShipAddrNo());
        paymentOrderReturn.setPurchaseNo(paymentOrder.getPurchase().getPurchaseNo());
        paymentOrderReturn.setPaymentNo(paymentOrder.getPaymentSeed().getPaymentNo());
        paymentOrderReturn.setPaymentStatus(paymentOrder.getPaymentSeed().getPaymentStatus());
        paymentOrderReturn.setReceiveCd(paymentOrder.getPgReturn().getReceiveCd());
        paymentOrderReturn.setReceiveMessage(paymentOrder.getPgReturn().getReceiveMessage());
        paymentOrderReturn.setBuyerNm(paymentOrder.getPurchase().getBuyerNm());
        paymentOrderReturn.setSessionId(paymentOrder.getCartHeader().getSessionId());
        paymentOrderReturn.setUserStatus(paymentOrder.getJoinNonuserParam().getUserStatus());
        return paymentOrderReturn;
    }
}
