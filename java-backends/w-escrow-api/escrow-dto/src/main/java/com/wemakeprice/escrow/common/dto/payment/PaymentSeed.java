package com.wemakeprice.escrow.common.dto.payment;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.wmp.point.dto.UsePointDTO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

/**
 * Created by hoons on 2017. 4. 20..
 */
@Slf4j
@Data
@Api(description = "결제 정보")
public class PaymentSeed {

    @JsonIgnore
    @ApiModelProperty(notes = "결제 번호", required = true)
    private long paymentNo;
    @JsonIgnore
    @ApiModelProperty(notes = "결제 상태", required = true)
    private PaymentStatus paymentStatus;
    @ApiModelProperty(notes = "총 결제 금액", required = true, position = 1)
    private long totAmount;
    @ApiModelProperty(notes = "PG 결제 금액", required = true, position = 2)
    private long pgAmount;
    @ApiModelProperty(notes = "포인트 결제 금액", required = true, position = 3)
    private long pointAmount;
    @JsonIgnore
    @ApiModelProperty(notes = "유료포인트 결제 금액", required = true)
    private long paidPointAmount;
    @JsonIgnore
    @ApiModelProperty(notes = "무료포인트 결제 금액", required = true)
    private long freePointAmount;
    @JsonIgnore
    @ApiModelProperty(notes = "포인트 취소 금액", required = true)
    private long cancelPointAmount;
    @JsonIgnore
    @ApiModelProperty(notes = "등록일시", required = true)
    private String regDt;
    @JsonIgnore
    @ApiModelProperty(notes = "변경일시", required = true)
    private String chgDt;
    @JsonIgnore
    @ApiModelProperty(notes = "등록아이디", required = true)
    private String regId;
    @JsonIgnore
    @ApiModelProperty(notes = "변경아이디", required = true)
    private String chgId;


    public void setUsePoint(UsePointDTO usePoint) {
        if (usePoint == null) {
            return;
        }
        try {
            paidPointAmount = Long.parseLong(usePoint.getCashUsedPrice());
            freePointAmount = Long.parseLong(usePoint.getFreeUsedPrice());
        } catch (Exception e) {
            log.error("usePoint={}", usePoint);
        }
    }
}