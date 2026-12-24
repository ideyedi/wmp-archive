package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.common.dto.admin.PaymentMethod;
import com.wemakeprice.escrow.common.dto.order.complete.OrderCompletePaymentInfo;
import com.wemakeprice.escrow.common.dto.order.complete.OrderCompleteShipInfo;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentSeed;
import com.wemakeprice.escrow.common.dto.ship.Shipping;
import com.wemakeprice.escrow.common.dto.ship.ShippingAddress;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@EscrowMasterConnection
public interface MessageMailMapper {

    // 데이터 조회
    PaymentSeed selectPaymentSeed(long paymentNo);
    Payment selectPayment(long paymentNo);
    Purchase selectPurchase(long purchaseNo);
    List<Bundle> selectBundle(long purchase);
    Shipping selectShipping(long bundleNo);
    ShippingAddress selectShippingAddress(long shipAddrNo);


    List<OrderProd> selectOrderProd(long bundleNo);
    List<OrderOpt> selectOrderOpt(long orderNo);

    PaymentMethod selectPaymentMethod(@Param("parentMethodCd") String parentMethodCd, @Param("methodCd") String methodCd);

}
