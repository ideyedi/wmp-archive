package com.wemakeprice.escrow.common.dto.order.production;

import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.green.web.client.header.UserDeviceOsType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by hoons on 2017. 4. 21..
 */
@Data
public class Purchase {

    @ApiModelProperty(notes = "구매번호", required= true)
    private long purchaseNo;
    @ApiModelProperty(notes = "결제번호", required= true)
    private long paymentNo;
    @ApiModelProperty(notes = "장바구니통로번호", required= true)
    private long cartPathNo;
    @ApiModelProperty(notes = "주문일시")
    private String orderDt;
    @ApiModelProperty(notes = "주문 유형")
    private String orderType;
    @ApiModelProperty(notes = "총상품가격", required= true)
    private long totProdPrice;
    @ApiModelProperty(notes = "총배송가격", required= true)
    private long totShipPrice;
    @ApiModelProperty(notes = "총상품할인", required= true)
    private long totProdDiscount;
    @ApiModelProperty(notes = "총배송할인", required= true)
    private long totShipDiscount;
    @ApiModelProperty(notes = "장바구니 할인가격", required= true)
    private long cartDiscountPrice;
    @ApiModelProperty(notes = "총결제금액SUM(PG결제금액 + 포인트결제금액)", required= true)
    private long totPaymentPrice;
    @ApiModelProperty(notes = "PG결제금액", required= true)
    private long pgPaymentPrice;
    @ApiModelProperty(notes = "포인트결제금액", required= true)
    private long pointPaymentPrice;
    @ApiModelProperty(notes = "회원일련번호", required= true)
    private long mid;
    @ApiModelProperty(notes = "주문자성명", required= true)
    private String buyerNm;
    @ApiModelProperty(notes = "주문자이메일", required= true)
    private String buyerEmail;
    @ApiModelProperty(notes = "보내는사람 성명", required= true)
    private String senderNm;
    @ApiModelProperty(notes = "주문자전화번호(암호화)", required= true)
    private String buyerPhone;
    @ApiModelProperty(notes = "비회원여부", required= true)
    private String nonmemberOrderYn;
    @ApiModelProperty(value = "사용자 분류 - 10 : 개인회원, 15 : 사업자구매회원, 20 : md, 30 : 판매자, 40 : CS", example = "10 : 개인회원, 15 : 사업자구매회원, 20 : md, 30 : 판매자, 40 : CS")
    private int userClassify; // 사용자 분류
    @ApiModelProperty(notes = "플랫폼", required = true)
    private UserAgentType platform;
    @ApiModelProperty(notes = "모바일기기OS (ANDROID, IOS,WINDOWS,MAC_OS,MAX_OS_X,UNKNOWN)", required = true)
    private UserDeviceOsType osType;
    @ApiModelProperty(notes = "앱 명칭")
    private String appNm;
    @ApiModelProperty(notes = "제휴코드", required = true)
    private Long affiliateCd;
    @ApiModelProperty(notes = "제휴매출코드", required = true)
    private String affiliateExtraNo;
    @ApiModelProperty(notes = "사용자ip", required = false)
    private String requestIp;
    @ApiModelProperty(notes = "히든프라이스 주문처리 일자")
    private String cobuyConfirmDt;
    @ApiModelProperty(notes = "목록노출여부")
    private String listDispYn;
    @ApiModelProperty(notes = "등록일자")
    private String regDt;
    @ApiModelProperty(notes = "수정일자")
    private String chgDt;
    @ApiModelProperty(notes = "키워드")
    private String keyword;

    public enum OrderType {
        NORMAL,
        MART,
        WST,
        WFS,
        WHS
    }

}
