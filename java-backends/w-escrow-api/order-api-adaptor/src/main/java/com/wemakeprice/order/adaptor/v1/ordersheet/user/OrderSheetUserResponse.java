package com.wemakeprice.order.adaptor.v1.ordersheet.user;

import com.wemakeprice.order.adaptor.v1.ordersheet.purchase.Refund;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class OrderSheetUserResponse {
    @Schema(title = "기본 배송지 전화번호1")
    public String baseMobile1;
    @Schema(title = "기본 배송지 전화번호2")
    public String baseMobile2;
    @Schema(title = "기본 배송지 전화번호3")
    public String baseMobile3;
    /************** User Start **************/

    @Schema(title = "유저아이디")
    private long mid;
    @Schema(title = "기본 배송지 수취인")
    private String receiverName;
    @Schema(title = "기본 배송지 전화번호")
    private String shipMobileNo;
    @Schema(title = "기본 배송지 Seq")
    private Integer mshipAddrSeq;
    @Schema(title = "기본 배송지 우편번호")
    private String baseShipZipcode;
    @Schema(title = "기본 배송지 지번주소")
    private String baseShipAddr1;
    @Schema(title = "기본 배송지 지번주소 상세")
    private String baseShipAddr2;
    @Schema(title = "기본 배송지 도로명주소")
    private String baseShipRoadNmAddr1;
    @Schema(title = "기본 배송지 도로명주소 상세")
    private String baseShipRoadNmAddr2;
    @Schema(title = "사업자회원여부")
    private boolean businessMember;
    @Schema(title = "비회원여부")
    private boolean member;
    @Schema(title = "환불 방법-계좌 입금만 설정")
    private boolean refundAccountBankOnly;
    @Schema(title = "기등록한 환불정보")
    private Refund refund;
    @Schema(title = "개인통관고유부호")
    private String personalOverseaNo;
    @Schema(title = "핸드폰")
    private String mobile;
    @Schema(title = "핸드폰 첫번째자리")
    private String mobile1;
    @Schema(title = "핸드폰 두번째 자리")
    private String mobile2;
    @Schema(title = "핸드폰 세번째 자리")
    private String mobile3;
    @Schema(title = "이름")
    private String userName;
    @Schema(title = "이메일")
    private String email;
    @Schema(title = "지번주소")
    private String addr1;
    @Schema(title = "지번주소 상세")
    private String addr2;
    @Schema(title = "도로명주소")
    private String roadNmAddr1;
    @Schema(title = "도로명주소 상세")
    private String roadNmAddr2;
    @Schema(title = "우편번호")
    private String zipCode;
    @Schema(title = "인증여부")
    private boolean certicated;
    @Schema(title = "고객 구분")
    private UserClassifyType userClassifyType;
    @Schema(title = "성인여부")
    private boolean adult;
    @Schema(title = "첫구매 SMS인증여부")
    private boolean smsCert;
    /************** User End **************/

    @Schema(title = "보유 포인트")
    private String point;

    // 이전 주문(저장) 했던 주문 정보
    @Schema(title = "최근 현금영수증 요청용도")
    private CashReceiptUsage recentlyCashReceiptUsage;
    @Schema(title = "최근 현금영수증 요청타입")
    private CashReceiptType recentlyCashReceiptType;
    @Schema(title = "최근 현금영수증 요청번호")
    private String recentlyCashReceiptNo;
    @Schema(title = "최근 주문 결제수단")
    private ParentMethodCd recentlyParentMethodCd;
    @Schema(title = "최근 주문 결제수단상세코드")
    private String recentlyMethodCd;
    @Schema(title = "최근 배송 메세지 코드")
    private String recentlyShippingMsgCd;
    @Schema(title = "최근 배송 메세지")
    private String recentlyShippingMsg;
    @Schema(title = "최근 출입방법코드(새벽배송)")
    private String recentlyShippingDoorAccess;
    private Integer userType;

    @ApiModelProperty(notes = "최근 출입방법코드", required = true)
    private List<ShipDoorAccessDto> shippingDoorAccessList;

}