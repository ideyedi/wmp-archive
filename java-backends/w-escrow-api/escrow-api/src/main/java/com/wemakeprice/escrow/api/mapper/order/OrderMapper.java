package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.common.dto.order.OrderItem;
import com.wemakeprice.escrow.common.dto.order.production.*;
import com.wemakeprice.escrow.common.dto.payment.MemberCashReceipt;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentSeed;
import com.wemakeprice.escrow.common.dto.payment.RecentlyMemberMethod;

import java.util.List;

/**
 * Created by escrow on 2017. 5. 15..
 */
@EscrowMasterConnection
public interface OrderMapper {

    // 테이블 저장
    int createBundle(Bundle bundle);
    int createOrderProd(OrderProd orderProd);
    int createOrderProdExt(OrderProdExt orderProdExt);
    void createOrderOpt(OrderOpt orderOpt);
    long createOrderDiscount(OrderDiscount orderDiscount);
    long createOrderDiscountCart(OrderDiscountCart orderDiscountCart);

    void createRecentlyMemberMethod(RecentlyMemberMethod recentlyMemberMethod);
    void createOrderItem(OrderItem orderItem);
    void createOrderPromotion(OrderPromotion orderPromotion);
    void createMemberCashReceipt(MemberCashReceipt memberCashReceipt);
    void createPurchaseMart(PurchaseMart purchaseMart);

    // 데이터 조회
    PaymentSeed selectPaymentSeed(long paymentNo);
    Payment selectPayment(long paymentNo);
    Payment selectPaymentByOid(String pgOid);
    Purchase selectPurchaseNo(long purchaseNo);
    List<OrderProd> selectOrderProd(long purchaseNo);
    List<OrderOpt> selectOrderOpt(long orderNo);
    List<Bundle> selectBundle(long purchase);

}