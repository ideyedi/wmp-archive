package com.wemakeprice.escrow.common.dto.ship;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by hoons on 2017. 5. 31..
 */
@Data
public class Shipping {
    @ApiModelProperty(notes = "배송번호", required = true)
    private long shipNo;
    @ApiModelProperty(notes = "번들번호", required = true)
    private long bundleNo;
    @ApiModelProperty(notes = "회원일련번호", required = true)
    private long mid;
    @ApiModelProperty(notes = "파트너ID", required = true)
    private String partnerId;

    @ApiModelProperty(notes = "물류센터코드 OR 사외창고코드")
    private String warehouse;

    @ApiModelProperty(notes = "배송주체(S:파트너,W:물류센터,O:사외창고)", required = true)
    private String shipMng;
    @ApiModelProperty(notes = "배송방법(KP:택배배송,KD:직접배송,OP:해외구매대행-택배배송,OD:해외구매대행-직접배송,ET:기타배송)", required = true)
    private String shipMethod;
    @ApiModelProperty(notes = "배송주소번", required = true)
    private long shipAddrNo;
    @ApiModelProperty(notes = "배송상태(NN:대기,D1:주문확인전,D2:주문확인,D3:배송중,D4:배송완료)", required = true)
    private String shipStatus;
    @ApiModelProperty(notes = "택배코드", required = true)
    private String companyCd;
    @ApiModelProperty(notes = "송장번", required = true)
    private String invoiceNo;
    @ApiModelProperty(notes = "판매자확인일자(D1->D2)", required = true)
    private String confirmDt;
    @ApiModelProperty(notes = "배송시작일(D2->D3)", required = true)
    private String shippingDt;
    @ApiModelProperty(notes = "배송완료일(D3->D4)", required = true)
    private String completeDt;
    @ApiModelProperty(notes = "발송기한(주문일 + 상품출고기한)", required = true)
    private String originShipDt;
    @ApiModelProperty(notes = "배송예정일(직접등록시 입력받은 배송일)", required = true)
    private String scheduleShipDt;
    @ApiModelProperty(notes = "개인통관고유번호 수집동의여부", required = true)
    private String confirmOverseaYn;
    @ApiModelProperty(notes = "개인통관고유부호", required = true)
    private String personalOverseaNo;
    @ApiModelProperty(notes = "등록일시", required = true)
    private String regDt;
    @ApiModelProperty(notes = "수정자ID", required = true)
    private String chgId;
    @ApiModelProperty(notes = "수정일시", required = true)
    private String chgDt;

    @ApiModelProperty(notes = "결제완료일시")
    private String paymentCompletedDt;


}
