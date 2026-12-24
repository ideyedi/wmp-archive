package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.payment.Payment;

import java.util.List;

/**
 * 융합제공
 */
@EscrowMasterConnection
public interface HybridMapper {

    Payment selectHybridPayment(long paymentNo);
    Purchase selectHybridPurchaseNo(long purchaseNo);
    List<Bundle> selectHybridBundle(long purchase);
}