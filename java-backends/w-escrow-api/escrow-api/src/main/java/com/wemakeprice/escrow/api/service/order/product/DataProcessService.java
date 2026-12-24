package com.wemakeprice.escrow.api.service.order.product;

import com.wemakeprice.escrow.common.dto.cart.CartPathSeed;
import com.wemakeprice.escrow.common.dto.order.BusinessDay;
import com.wemakeprice.escrow.common.dto.order.OrderItem;
import com.wemakeprice.escrow.common.dto.order.production.*;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentSeed;
import com.wemakeprice.escrow.common.dto.prod.MartPromotion;
import com.wemakeprice.escrow.common.dto.stock.StockBuy;
import com.wemakeprice.escrow.common.dto.stock.StockSell;

import java.util.List;
import java.util.Map;

/**
 * Created by hoons on 2017. 7. 31..
 */
public interface DataProcessService {

    /** 주문데이타 생성 */
    void createPurchase(Purchase purchase);
    void createPurchaseMart(PurchaseMart purchaseMart);
    void createPurchaseUserSnapshot(PurchaseUserSnapshot purchaseUserSnapshot);
    void createBundle(Bundle bundle);
    void createOrderProd(OrderProd orderProd);
    void createOrderProdExt(OrderProdExt orderProdExt);
    void createPaymentSeed(PaymentSeed paymentSeed);
    void createStockBuy(StockBuy stockBuy);
    void createOrderOpt(OrderOpt orderOpt);
    long createOrderDiscount(OrderDiscount orderDiscount);
    void createOrderDiscountCart(OrderDiscountCart orderDiscountCart);
    void createOrderItem(OrderItem orderItem);
    void createOrderPromotion(Map<String, List<MartPromotion>> promotions, long orderNo);

    /** 주문데이타 PG완료 이후 후처리 */
    void updatePaymentSeed(PaymentSeed paymentSeed);
    void updatePaymentSeedCancelPointAmt(PaymentSeed paymentSeed);
    void updatePayment(Payment payment);
    void updatePurchase(Purchase purchase);
    void updateStockBuy(long stockBuyNo, long stockSellNo, boolean result);

    /** 주문생성시 필요데이타 조회 */
    StockSell stockCheck(long prodNo, long optNo);
    int selectStockBuySumCount(long stockBuyNo);
    String selectDelayShipDate(String today, int releaseDay, String holidayYn, String deliveryYn, String accountYn, String ignorePrevYn);
    Payment selectPayment(long paymentNo);
    List<BusinessDay> selectBusinessDayList(String today, int releaseDay);

    /** delete */
    int deleteOrderCreateCartSeq(CartPathSeed cartPathSeed);

    /** 주문실패시 결제상태 변경 **/
    void updatePaymentSeedFail(PaymentSeed paymentSeed);
    void updatePaymentFail(Payment payment);
}

