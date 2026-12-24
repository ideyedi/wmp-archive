package com.wemakeprice.escrow.api.service.hybrid;

import com.wemakeprice.escrow.api.mapper.order.HybridMapper;
import com.wemakeprice.escrow.api.service.orderComplete.OrderCompleteProdFinder;
import com.wemakeprice.escrow.api.service.slave.cart.CartSlaveService;
import com.wemakeprice.escrow.common.dto.cart.CartSaveMerge;
import com.wemakeprice.escrow.common.dto.cart.CartSaveResponse;
import com.wemakeprice.escrow.common.dto.hybrid.HybridBundle;
import com.wemakeprice.escrow.common.dto.hybrid.HybridOrderOpt;
import com.wemakeprice.escrow.common.dto.hybrid.HybridOrderProd;
import com.wemakeprice.escrow.common.dto.hybrid.HybridPurchase;
import com.wemakeprice.escrow.common.dto.order.complete.OrderCompleteProd;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.green.web.client.header.CartHeader;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class HybridService {

    private final HybridMapper hybridMapper;
    private final CartSlaveService cartSlaveService;
    private final OrderCompleteProdFinder orderCompleteProdFinder;

    /**
     * 융합제공 구매정보
     */
    public HybridPurchase selectHybridOrderFinish(long purchaseNo) {

        HybridPurchase hybridPurchase = new HybridPurchase();

        if (purchaseNo > 0) {
            //구매정보 조회
            Purchase purchase = selectPurchaseNo(purchaseNo);
            //구매결제정보 변환 저장
            convertHybridPurchase(purchase, hybridPurchase);

            //번들리스트 조회
            List<Bundle> bundleList = selectBundle(purchaseNo);
            //번들정보 변환 저장
            hybridPurchase.setHybridBundleList(convertHybridBundleList(bundleList));

            //주문상품정보 조회
            List<OrderCompleteProd> orderProdList = selectOrderProd(purchaseNo);
            //주문상품정보 변환 저장
            hybridPurchase.setHybridOrderProdList(convertOrderProdList(orderProdList));
        }
        return hybridPurchase;
    }

    /**
     * cartHeader(Count) 정보만 필요
     * 실제 회원일 때만 호출 됨
     */
    public CartSaveResponse selectCartHeaderForHybrid(CartSaveMerge cartSaveMerge) {
        CartSaveResponse cartSaveResponse = new CartSaveResponse();
        cartSaveResponse.setCartHeader(new CartHeader());

        if (cartSaveMerge.getMid() > 0) {
            Long rtnCartNo = cartSlaveService.getCartNo(cartSaveMerge.getMid(), "");
            if (rtnCartNo == null || rtnCartNo <= 0) { // 장바구니가 없는 고객 - 0으로 리턴되면 됨
                log.info("장바구니 번호 없음! -  mid:{}", cartSaveMerge.getMid());
                return cartSaveResponse;
            }
            CartHeader cartHeader = cartSlaveService.getCartCookieInfo(rtnCartNo, cartSaveMerge.getMid(), cartSaveMerge.getSessionId());
            if (cartHeader != null) {
                cartSaveResponse.setCartHeader(cartHeader);
            }
        }
        return cartSaveResponse;
    }

    /**
     * APP내에서 딜/상품상세 상단에 보이는 장바구니 개수를 실시간으로 갱신하기 위해 장바구니 정보를 조회한다.
     */
    public CartHeader selectHybridCartCookieInfo(long mid, String sessionId) {
        Long rtnCartNo = cartSlaveService.getCartNo(mid,sessionId);
        if (rtnCartNo == null || rtnCartNo <= 0) {
            return new CartHeader();
        }
        return cartSlaveService.getCartCookieInfo(rtnCartNo, mid, sessionId);
    }

    /**
     * 구매정보 조회
     */
    private Purchase selectPurchaseNo(long purchaseNo) { return hybridMapper.selectHybridPurchaseNo(purchaseNo); }

    /**
     * 결제정보 조회
     */
    private Payment selectPayment(long paymentNo) {
        return hybridMapper.selectHybridPayment(paymentNo);
    }

    /**
     * 주문상품 정보 조회
     */
    private List<OrderCompleteProd> selectOrderProd(long purchaseNo) {
        return orderCompleteProdFinder.findOrderCompleteProd(purchaseNo);
    }

    /**
     * 번들 정보 조회
     */
    private List<Bundle> selectBundle(long purchaseNo){
        return hybridMapper.selectHybridBundle(purchaseNo);
    }

    /**
     * 구매 결제 정보 변환 저장
     */
    private void convertHybridPurchase(Purchase purchase, HybridPurchase hybridPurchase) {
        if (EscrowStringUtils.isNotEmpty(purchase)) {
            hybridPurchase.setPurchaseNo(String.valueOf(purchase.getPurchaseNo()));
            hybridPurchase.setMid(String.valueOf(purchase.getMid()));
            hybridPurchase.setOrderDt(purchase.getOrderDt());
            hybridPurchase.setTotProdPrice(String.valueOf(purchase.getTotProdPrice())); //String.format("%,8d%n", diffShipFee)
            hybridPurchase.setTotShipPrice(String.valueOf(purchase.getTotShipPrice()));
            hybridPurchase.setTotProdDiscount(String.valueOf(purchase.getTotProdDiscount()));
            hybridPurchase.setTotShipDiscount(String.valueOf(purchase.getTotShipDiscount()));
            hybridPurchase.setCartDiscountPrice(String.valueOf(purchase.getCartDiscountPrice()));
            hybridPurchase.setTotPaymentPrice(String.valueOf(purchase.getTotPaymentPrice()));
            hybridPurchase.setPgPaymentPrice(String.valueOf(purchase.getPgPaymentPrice()));
            hybridPurchase.setPointPaymentPrice(String.valueOf(purchase.getPointPaymentPrice()));

            //결제정보 조회
            Payment payment = selectPayment(purchase.getPaymentNo());

            if (EscrowStringUtils.isNotEmpty(payment)) {
                hybridPurchase.setParentMethodCd(payment.getParentMethodCd());
            }
        }
    }

    /**
     * 번들정보 변환 저장
     */
    private List<HybridBundle> convertHybridBundleList(List<Bundle> bundleList) {
        List<HybridBundle> hybridBundleList = new ArrayList<>();
        if (EscrowStringUtils.isNotEmpty(bundleList)) {
            for (Bundle bundle : bundleList) {
                HybridBundle hybridBundle = new HybridBundle();

                hybridBundle.setBundleNo(String.valueOf(bundle.getBundleNo()));
                hybridBundle.setDiscountPrice(String.valueOf(bundle.getDiscountPrice()));
                hybridBundle.setShipPrice(String.valueOf(bundle.getShipPrice()));

                hybridBundleList.add(hybridBundle);
            }
        }
        return hybridBundleList;
    }


    /**
     * 주문옵션정보 변환 저장
     */
    private List<HybridOrderOpt> convertOrderOptList(List<OrderOpt> orderOptList) {
        List<HybridOrderOpt> hybridOrderOptList = new ArrayList<>();
        if (EscrowStringUtils.isNotEmpty(orderOptList)) {
            for (OrderOpt orderOpt : orderOptList) {
                HybridOrderOpt hybridOrderOpt = new HybridOrderOpt();

                hybridOrderOpt.setOptNo(String.valueOf(orderOpt.getOptNo()));
                hybridOrderOpt.setQty(String.valueOf(orderOpt.getOptQty()));

                hybridOrderOptList.add(hybridOrderOpt);
            }
        }
        return hybridOrderOptList;
    }

    /**
     * 주문상품정보 변환 저장
     */
    private List<HybridOrderProd> convertOrderProdList(List<OrderCompleteProd> orderProdList) {
        List<HybridOrderProd> hybridOrderProdList = new ArrayList<>();

        if (EscrowStringUtils.isNotEmpty(orderProdList)) {
            for (OrderCompleteProd orderProd : orderProdList) {
                HybridOrderProd hybridOrderProd = new HybridOrderProd();

                hybridOrderProd.setOrderNo(String.valueOf(orderProd.getOrderNo()));
                hybridOrderProd.setProdNo(String.valueOf(orderProd.getProdNo()));
                hybridOrderProd.setProdNm(orderProd.getProdNm());
                hybridOrderProd.setSalePrice(String.valueOf(orderProd.getProdPrice()));
                hybridOrderProd.setProdQty(String.valueOf(orderProd.getProdQty()));
                hybridOrderProd.setProdDiscountPrice(String.valueOf(orderProd.getDiscountPrice()));
                hybridOrderProd.setPlatform(orderProd.getPlatform());
                hybridOrderProd.setAffiliateCd(orderProd.getAffiliateCd() != null ? orderProd.getAffiliateCd().toString() : "");
                hybridOrderProd.setDealNo(String.valueOf(orderProd.getDealNo()));
                hybridOrderProd.setCategoryName(orderProd.getCategoryName());
                hybridOrderProd.setBrandNo(orderProd.getBrandNo());

                //주문상품옵션정보 조회
                List<OrderOpt> orderOptList = orderProd.getOrderOpt();
                //주문옵션정보 저장
                hybridOrderProd.setHybridOrderOptList(convertOrderOptList(orderOptList));

                hybridOrderProdList.add(hybridOrderProd);
            }
        }
        return hybridOrderProdList;
    }
}
