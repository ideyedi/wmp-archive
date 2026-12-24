package com.wemakeprice.order.adaptor.v1.ordersheet.discount;

import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.order.adaptor.v1.ordersheet.PurchaseType;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;
import java.util.List;

@Getter
@Setter
public class DiscountRequest {
    private long mid;

    private Long affiliateCd;

    private UserAgentType userAgentType;

    @NotNull
    private PurchaseType purchaseType;

    @NotNull
    private long cartPathNo;

    private List<String> cardPaymentMethodList;         // List<PaymentMethod> paymentMethod => PaymentPolicyApplyMethod.getCardPaymentMethodList

    @NotNull
    private List<DiscountParam> discountParams;         // from List<CartShipPolicyNo> cartShipPolicyNoList

    private boolean autoDiscountApply = false;

    private List<String> couponFilterList;

    private String directChannelId;

    private String userClassifyType;
}
