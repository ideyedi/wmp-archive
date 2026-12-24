package com.wemakeprice.escrow.api.service.order.production;

import com.google.common.collect.Maps;
import com.wemakeprice.escrow.api.mapper.order.CartMapper;
import com.wemakeprice.escrow.api.mapper.order.OrderFailMapper;
import com.wemakeprice.escrow.api.mapper.order.OrderMapper;
import com.wemakeprice.escrow.api.mapper.order.PaymentSeedMapper;
import com.wemakeprice.escrow.api.mapper.order.StockMapper;
import com.wemakeprice.escrow.api.service.order.product.DataProcessService;
import com.wemakeprice.escrow.common.dto.cart.CartPathSeed;
import com.wemakeprice.escrow.common.dto.order.BusinessDay;
import com.wemakeprice.escrow.common.dto.order.OrderItem;
import com.wemakeprice.escrow.common.dto.order.production.*;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentSeed;
import com.wemakeprice.escrow.common.dto.prod.MartPromotion;
import com.wemakeprice.escrow.common.dto.stock.StockBuy;
import com.wemakeprice.escrow.common.dto.stock.StockSell;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by hoons on 2017. 7. 31..
 */
@Service
public class DataProcessServiceImpl implements DataProcessService {
    @Autowired
    @SuppressWarnings("all")
    private OrderMapper orderMapper;
    @Autowired
    @SuppressWarnings("all")
    private PaymentSeedMapper paymentSeedMapper;
    @Autowired
    @SuppressWarnings("all")
    private StockMapper stockMapper;
    @Autowired
    @SuppressWarnings("all")
    private CartMapper cartMapper;
    @Autowired
    @SuppressWarnings("all")
    private OrderFailMapper orderFailMapper;

    /**
     * Purchase 테이블 정보 생성
     */
    @Override
    public void createPurchase(Purchase purchase) {
        purchase.setRegDt(DateTimeUtils.getToday());
        purchase.setChgDt(DateTimeUtils.getToday());
        paymentSeedMapper.createPurchase(purchase);
    }

    @Override
    public void createPurchaseMart(PurchaseMart purchaseMart) {
        purchaseMart.setRegDt(DateTimeUtils.getToday());
        orderMapper.createPurchaseMart(purchaseMart);
    }

    @Override
    public void createPurchaseUserSnapshot(PurchaseUserSnapshot purchaseUserSnapshot) {
        purchaseUserSnapshot.setRegDt(DateTimeUtils.getToday());
        paymentSeedMapper.createPurchaseUserSnapshot(purchaseUserSnapshot);
    }

    @Override
    public void createBundle(Bundle bundle) {
        String now = DateTimeUtils.getToday();
        bundle.setRegDt(now);
        bundle.setChgDt(now);
        orderMapper.createBundle(bundle);
    }

    @Override
    public void createOrderProd(OrderProd orderProd) {
        orderProd.setChgDt(DateTimeUtils.getToday());
        orderProd.setRegDt(DateTimeUtils.getToday());
        orderMapper.createOrderProd(orderProd);
    }

    @Override
    public void createOrderProdExt(OrderProdExt orderProdExt) {
        orderMapper.createOrderProdExt(orderProdExt);
    }

    /**
     * payment_seed 테이블 정보 생성
     */
    @Override
    public void createPaymentSeed(PaymentSeed paymentSeed) {
        paymentSeed.setChgDt(DateTimeUtils.getToday());
        paymentSeed.setRegDt(DateTimeUtils.getToday());
        paymentSeedMapper.createPaymentSeed(paymentSeed);
    }

    /**
     * 주문 구매 수량 입력
     */
    @Override
    public void createStockBuy(StockBuy stockBuy) {
        stockMapper.createStockBuy(stockBuy);
    }

    /**
     * 주문 옵션 정보를 저장합니다.
     */
    @Override
    public void createOrderOpt(OrderOpt orderOpt) {
        orderOpt.setRegDt(DateTimeUtils.getToday());
        orderMapper.createOrderOpt(orderOpt);
    }

    @Override
    public long createOrderDiscount(OrderDiscount orderDiscount) {
        orderDiscount.setRegDt(DateTimeUtils.getToday());
        return orderMapper.createOrderDiscount(orderDiscount);
    }

    @Override
    public void createOrderDiscountCart(OrderDiscountCart orderDiscountCart) {
        orderMapper.createOrderDiscountCart(orderDiscountCart);
    }

    @Override
    public void createOrderItem(OrderItem orderItem) {
        orderMapper.createOrderItem(orderItem);
    }

    @Override
    public void createOrderPromotion(Map<String, List<MartPromotion>> promotions, long orderNo) {
        for (Map.Entry<String, List<MartPromotion>> entry : promotions.entrySet()) {
            for (MartPromotion martPromotion : entry.getValue()) {
                OrderPromotion orderPromotion = new OrderPromotion();
                orderPromotion.setOrderNo(orderNo);
                orderPromotion.setPromotionId(martPromotion.getPromotionId());
                orderPromotion.setPromotionType(entry.getKey());
                orderPromotion.setRegDt(DateTimeUtils.getToday());
                orderMapper.createOrderPromotion(orderPromotion);
            }
        }
    }


    /**
     * update
     */
    @Override
    public void updatePaymentSeed(PaymentSeed paymentSeed) {
        paymentSeed.setChgDt(DateTimeUtils.getToday());
        paymentSeedMapper.updatePaymentSeed(paymentSeed);
    }

    /**
     * 포인트 취소금액 Update
     */
    @Override
    public void updatePaymentSeedCancelPointAmt(PaymentSeed paymentSeed) {
        paymentSeed.setChgDt(DateTimeUtils.getToday());
        paymentSeedMapper.updatePaymentSeedCancelPointAmt(paymentSeed);
    }

    @Override
    public void updatePayment(Payment payment) {
        payment.setChgDt(DateTimeUtils.getToday());
        paymentSeedMapper.updatePayment(payment);
    }

    @Override
    public void updatePurchase(Purchase purchase) {
        purchase.setChgDt(DateTimeUtils.getToday());
        paymentSeedMapper.updatePurchase(purchase);
    }

    /**
     * 성공/실패 여부에 따라 mapper 분기
     */
    @Override
    public void updateStockBuy(long stockBuyNo, long stockSellNo, boolean result) {
        Map<String, Object> stockBuyUpdateParams = Maps.newHashMap();
        stockBuyUpdateParams.put("stockBuyNo", stockBuyNo);
        stockBuyUpdateParams.put("stockSellNo", stockSellNo);
        stockBuyUpdateParams.put("today", DateTimeUtils.getToday());

        if (result) {
            stockBuyUpdateParams.put("status", "S3");
            stockMapper.updateStockBuy(stockBuyUpdateParams);
            return;
        }

        stockBuyUpdateParams.put("status", "S9");
        orderFailMapper.updateStockBuy(stockBuyUpdateParams);
    }

    @Override
    public StockSell stockCheck(long prodNo, long optNo) {
        HashMap<String, Object> stockSellParams = Maps.newHashMap();
        stockSellParams.put("prodNo", prodNo);
        stockSellParams.put("optNo", optNo);

        return stockMapper.selectStockSell(stockSellParams);
    }

    @Override
    public int selectStockBuySumCount(long stockBuyNo) {
        return stockMapper.selectStockBuy(stockBuyNo);
    }

    @Override
    public String selectDelayShipDate(String today, int releaseDay, String holidayYn, String deliveryYn, String accountYn, String ignorePrevYn) {
        Map<String, Object> delayShipDateParams = Maps.newHashMap();
        delayShipDateParams.put("today", today);
        delayShipDateParams.put("releaseDay", releaseDay);
        delayShipDateParams.put("holidayYn", holidayYn);
        delayShipDateParams.put("deliveryYn", deliveryYn);
        delayShipDateParams.put("accountYn", accountYn);
        delayShipDateParams.put("ignorePrevYn", ignorePrevYn);

        return stockMapper.selectDeleyShipDate(delayShipDateParams);
    }

    @Override
    public List<BusinessDay> selectBusinessDayList(String today, int releaseDay) {
        return stockMapper.selectBusinessDayList(today, releaseDay);
    }

    @Override
    public Payment selectPayment(long paymentNo) {
        return orderMapper.selectPayment(paymentNo);
    }

    /**
     * delete
     */
    @Override
    public int deleteOrderCreateCartSeq(CartPathSeed cartPathSeed) {
        return cartMapper.deleteOrderCreateCartSeq(cartPathSeed);
    }

    @Override
    public void updatePaymentSeedFail(PaymentSeed paymentSeed) {
        paymentSeed.setChgDt(DateTimeUtils.getToday());
        paymentSeed.setCancelPointAmount(paymentSeed.getPointAmount());
        orderFailMapper.updatePaymentSeedFail(paymentSeed);

    }

    @Override
    public void updatePaymentFail(Payment payment) {
        payment.setChgDt(DateTimeUtils.getToday());
        orderFailMapper.updatePaymentFail(payment);
    }
}