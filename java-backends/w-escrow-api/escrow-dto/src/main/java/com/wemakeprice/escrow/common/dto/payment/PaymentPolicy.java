package com.wemakeprice.escrow.common.dto.payment;

import com.wemakeprice.escrow.common.dto.admin.MngPgDivision;
import com.wemakeprice.escrow.common.dto.admin.PaymentMethod;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@Api(description = "결제정책")
public class PaymentPolicy {

    @ApiModelProperty(notes = "포인트사용여부", required = true)
    private String isPoint;
    @ApiModelProperty(notes = "카드 할부 사용 여부", required = true)
    private String isInstallment;
    @ApiModelProperty(notes = "무이자 지원여부(1:지원,0:미지원)")
    private String isFreeInterest;
    @ApiModelProperty(notes = "결제수단", required = true)
    private List<PaymentMethod> paymentMethodList;
    @ApiModelProperty(notes = "결제정책의 PG 배분율")
    private MngPgDivision mngPgDivision;
    @ApiModelProperty(notes = "결제정책 구분")
    private String ppolicyType;

}
