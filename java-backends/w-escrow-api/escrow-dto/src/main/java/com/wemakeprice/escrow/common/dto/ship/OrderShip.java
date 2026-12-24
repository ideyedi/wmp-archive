package com.wemakeprice.escrow.common.dto.ship;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.joda.time.DateTime;

/**
 * Created by hoons on 2017. 4. 21..
 */
@Data
public class OrderShip {

    @ApiModelProperty(notes = "배송번호", required = true)
    long shipNo;

    @ApiModelProperty(notes = "주문 번호", required = true)
    long orderNo;

    @ApiModelProperty(notes = "묶음 번호", required = true)
    long bundleNo;

    @ApiModelProperty(notes = "배송 주소 번호", required = true)
    long shipAddrNo;

    @ApiModelProperty(notes = "송장 번호", required = true)
    long invoiceNo;

    @ApiModelProperty(notes = "택배 코드", required = true)
    String courierCd;

    @ApiModelProperty(notes = "배송 상태", required = true)
    String shipStatus;

    @ApiModelProperty(notes = "출고예정일자", required = true)
    DateTime releaseScheduleDate;

    @ApiModelProperty(notes = "출고완료일자", required = true)
    DateTime releaseCompletedDate;

    @ApiModelProperty(notes = "배송예정일자", required = true)
    DateTime shipScheduleDate;

    @ApiModelProperty(notes = "배송완료일자", required = true)
    DateTime shipCompletedDate;

    @ApiModelProperty(notes = "판매자확인일자", required = true)
    DateTime sellerConfirmDate;

    @ApiModelProperty(notes = "결제완료일자", required = true)
    DateTime paymentCompletedDate;

    @ApiModelProperty(notes = "지연보상금기준일자", required = true)
    DateTime delayRewardBasisDate;

    @ApiModelProperty(notes = "배송수단", required = true)
    String shipMethod;
}
