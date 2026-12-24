package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.common.dto.external.ProdQuestionOrderInfo;
import com.wemakeprice.escrow.common.dto.order.ConfirmingDeposit;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscount;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentSeed;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Created by we on 2017- 2- 14.
 */
@EscrowMasterConnection
public interface ExternalOrderMapper {


    List<ProdQuestionOrderInfo> selectProdQuestionOrderInfo(@Param("mid") long mid, @Param("prodNo") long prodNo);

    List<ConfirmingDeposit> getConfirmingDeposit(@Param("partnerId") String partnerId);

    Purchase selectPurchase(long purchaseNo);

    Payment selectPayment(long purchaseNo);

    PaymentSeed selectPaymentSeed(long paymentNo);

    void updatePaymentSeedVBankCancel(PaymentSeed paymentSeed);

    void updatePaymentVBankCancel(Payment payment);



    List<OrderDiscount> selectOrderDiscount(long purchaseNo);
}