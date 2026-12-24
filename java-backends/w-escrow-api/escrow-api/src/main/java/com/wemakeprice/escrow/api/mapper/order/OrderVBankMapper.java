package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.common.dto.order.ApprovalCompletionData;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.order.production.OrderTicket;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentSeed;
import com.wemakeprice.escrow.common.dto.ship.Shipping;
import com.wemakeprice.escrow.common.dto.ship.ShippingAddress;

import java.util.List;
import org.apache.ibatis.annotations.Param;

@EscrowMasterConnection
public interface OrderVBankMapper {
    /** 데이터 조회 */
    PaymentSeed selectPaymentSeed(long paymentNo);
    Payment selectPayment(long paymentNo);
    Purchase selectPurchaseNo(long purchaseNo);
    List<Bundle> selectBundle(long purchase);
    Shipping selectShipping(long bundleNo);
    ShippingAddress selectShippingAddress(long shipAddrNo);
    Purchase selectPurchaseByPgOid(String pgOid);
    List<OrderProd> selectOrderProd(long bundleNo);
    List<OrderTicket> selectOrderTicket(@Param("orderNos") List<Long> orderNos);

    /** 데이터 수정 */
    void updatePaymentSeed(PaymentSeed paymentSeed);
    void updatePayment(Payment payment);

    /** 로그용 데이터 저장 */
    String selectPaymentVbankPgLog(String pgTid);
    int insertPaymentVbankPgLog(ApprovalCompletionData approvalCompletionData);
}
