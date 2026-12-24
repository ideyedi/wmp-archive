package com.wemakeprice.escrow.common.dto.order.coupon;

import com.wemakeprice.escrow.common.dto.BaseModel;
import com.wemakeprice.order.user.UserClassifyType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;

/**
 * Created by we on 2017- 2- 14.
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Api(description = "주문서쿠폰결제정책정보")
public class OrderCouponPaymentPolicy extends BaseModel {

    @ApiModelProperty(notes = "결제수단코드", required = true, position = 2)
    private List<String> methodCd;

    private UserClassifyType userClassifyType; // 사용자 분류

    public OrderCouponPaymentPolicy() {
        this.methodCd = Collections.emptyList();
    }

    public OrderCouponPaymentPolicy(List<String> methodCd) {
        this.methodCd = methodCd;
    }

    public OrderCouponPaymentPolicy(List<String> methodCd, UserClassifyType userClassifyType) {
        this.methodCd = methodCd;
        this.userClassifyType = userClassifyType;
    }

    public List<String> getMethodCd() {
        if (CollectionUtils.isEmpty(methodCd)) {
            return Collections.emptyList();
        }
        return methodCd;
    }
}
