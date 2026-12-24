package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.common.dto.order.complete.OrderCompletePaymentInfo;
import com.wemakeprice.escrow.common.dto.order.complete.OrderCompleteShipInfo;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.order.production.PurchaseMart;
import com.wemakeprice.escrow.common.dto.prod.Gift;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Created by we on 2017- 2- 14.
 */
@EscrowMasterConnection
public interface OrderCompleteMapper {


    /**
     * 주문완료 배송정보 조회
     * @param shipAddrNo
     * @return
     */
    OrderCompleteShipInfo selectOrderCompleteShipInfo(@Param("shipAddrNo") long shipAddrNo, @Param("mid") Long mid);

    /**
     * 주문완료 결제정보 조회
     *
     * @param purchaseNo
     * @return the cart
     */
    OrderCompletePaymentInfo selectOrderCompletePaymentInfo(@Param("purchaseNo") long purchaseNo, @Param("mid") Long mid);

    /**
     * 주문완료 구매정보 조회
     * @param purchaseNo
     * @return
     */
    Purchase selectOrderCompletePurchaseInfo(@Param("purchaseNo") long purchaseNo);

    /**
     * 주문완료 구매정보 조회
     * @param purchaseNo
     * @return
     */
    PurchaseMart selectOrderCompletePurchaseMartInfo(@Param("purchaseNo") long purchaseNo);

    /**
     * 주문완료 주문상품정보 조회
     * @param purchaseNo
     * @return
     */
    List<OrderProd> selectOrderCompleteProdInfo(@Param("purchaseNo") long purchaseNo);

    /**
     * 주문완료 주문상품옵션정보 조회
     * @param orderNo
     * @return
     */
    List<OrderOpt> selectOrderCompleteOrderOpt(long orderNo);

    /**
     * 주문완료 번들정보 조회
     * @param purchase
     * @return
     */
    List<Bundle> selectOrderCompleteBundle(long purchase);

    /**
     * 제휴마케팅 연동정보 업데이트
     * @param orderNoList
     * @return
     */
    void updateOrderProdExtLink(@Param("orderNoList") List<Long> orderNoList);

    Gift selectOrderCompleteGiftInfo(@Param("purchaseNo") long purchaseNo);
}
