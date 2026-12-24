package com.wemakeprice.order.create.validator.cashReceipt;

import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import java.util.Collections;
import java.util.List;

import static com.wemakeprice.order.create.validator.cashReceipt.CashReceiptType.CashReceiptUsageType;

@Slf4j
@Setter(AccessLevel.PACKAGE)
public class CashReceiptValidationRequest {

    @Getter
    private Payment payment;
    @Getter
    private String cashReceiptNo;
    private String cashReceiptType;
    private String cashReceiptUsage;
    @Getter
    private List<Bundle> bundleList = Collections.emptyList();

    public static CashReceiptValidationRequest of(PaymentOrder paymentOrder) {
        Payment payment = paymentOrder.getPayment();

        CashReceiptValidationRequest request = new CashReceiptValidationRequest();
        request.setPayment(payment);
        request.setCashReceiptNo(payment.getCashReceiptNo());
        request.setCashReceiptType(payment.getCashReceiptType());
        request.setCashReceiptUsage(payment.getCashReceiptUsage());
        request.setBundleList(paymentOrder.getBundleList());

        return request;
    }

    public CashReceiptType getCashReceiptType() {
        if (CashReceiptUsageType.RN.equals(this.getCashReceiptUsageType())) {
            return null;
        }
        return CashReceiptType.find(this.cashReceiptType);
    }

    public CashReceiptUsageType getCashReceiptUsageType() {
        return CashReceiptUsageType.find(this.cashReceiptUsage);
    }
}
