package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.order.production.PurchaseUserSnapshot;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentSeed;

/**
 * Created by hoons on 2017. 5. 15..
 */
@EscrowMasterConnection
public interface PaymentSeedMapper {

    int createPaymentSeed(PaymentSeed paymentSeed);
    void createPayment(Payment payment);
    int createPurchase(Purchase purchase);
    int createPurchaseUserSnapshot(PurchaseUserSnapshot purchaseUserSnapshot);
    void updatePaymentSeed(PaymentSeed paymentSeed);
    void updatePayment(Payment payment);
    void updatePaymentSeedCancelPointAmt(PaymentSeed paymentSeed);
    void updatePurchase(Purchase purchase);
}