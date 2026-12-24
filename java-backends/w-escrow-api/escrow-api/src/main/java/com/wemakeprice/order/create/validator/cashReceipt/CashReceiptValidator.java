package com.wemakeprice.order.create.validator.cashReceipt;

import com.wemakeprice.escrow.api.service.cashReceipt.CashReceiptService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.wemakeprice.order.create.validator.cashReceipt.CashReceiptType.CashReceiptUsageType;

/**
 * http://internal.example.com/browse/ESCROW-1457
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class CashReceiptValidator {

    private final CashReceiptService cashReceiptService;

    public void validate(CashReceiptValidationRequest request) {
        if (cashReceiptService.isSkipCashReceiptValidationForOrder(request.getPayment(), request.getBundleList())) {
            return;
        }

        CashReceiptUsageType cashReceiptUsageType = request.getCashReceiptUsageType();
        cashReceiptUsageType.validate(request.getCashReceiptType(), request.getCashReceiptNo());
    }
}
