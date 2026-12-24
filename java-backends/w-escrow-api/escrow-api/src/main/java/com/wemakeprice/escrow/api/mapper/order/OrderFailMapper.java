package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterSubConnection;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentSeed;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

@EscrowMasterSubConnection
public interface OrderFailMapper {
    void updateStockBuyStatus(Map<String, Object> objMap);
    void updatePaymentSeedFail(PaymentSeed paymentSeed);
    void updatePaymentFail(Payment payment);
    void updateStockBuy(Map<String, Object> objectMap);
    int updateCartPathSeedFail(@Param("cartPathNo") long cartPathNo, @Param("partnerId") String partnerId, @Param("comment") String comment);
}
