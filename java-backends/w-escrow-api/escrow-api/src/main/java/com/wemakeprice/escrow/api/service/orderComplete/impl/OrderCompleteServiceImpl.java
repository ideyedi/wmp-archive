//package com.wemakeprice.escrow.api.service.orderComplete.impl;
//
//import com.wemakeprice.escrow.api.mapper.order.OrderCompleteMapper;
//import com.wemakeprice.escrow.api.service.order.OrderBannerManageService;
//import com.wemakeprice.escrow.api.service.orderComplete.OrderCompleteProdFinder;
//import com.wemakeprice.escrow.api.service.orderComplete.OrderCompleteService;
//import com.wemakeprice.escrow.common.dto.order.complete.OrderCompletePaymentInfo;
//import com.wemakeprice.escrow.common.dto.order.complete.OrderCompleteProd;
//import com.wemakeprice.escrow.common.dto.order.complete.OrderCompleteResponse;
//import com.wemakeprice.escrow.common.dto.order.complete.OrderCompleteShipInfo;
//import com.wemakeprice.escrow.common.dto.order.production.Bundle;
//import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
//import com.wemakeprice.escrow.common.dto.order.production.Purchase;
//import com.wemakeprice.escrow.common.dto.order.production.PurchaseMart;
//import com.wemakeprice.escrow.common.util.EscrowStringUtils;
//import com.wemakeprice.green.crypto.CryptoService;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//import java.util.stream.Collectors;
//
//import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_PROD_TYPE_E;
//import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_PROD_TYPE_L;
//import static com.wemakeprice.order.LogMarker.ORDER_CREATE_STEP;
//
///**
// * Created by we on 2017- 2- 14.
// */
//@Slf4j
//@Service("OrderCompleteService")
//public class OrderCompleteServiceImpl implements OrderCompleteService {
//
//    @Autowired
//    @SuppressWarnings("all")
//    private OrderCompleteMapper orderCompleteMapper;
//    @Autowired
//    private CryptoService cryptoService;
//    @Autowired
//    @SuppressWarnings("all")
//    private OrderBannerManageService orderBannerManageService;
//    @Autowired
//    private OrderCompleteProdFinder orderCompleteProdFinder;
//
//    @Override
//    public OrderCompleteResponse selectOrderComplete(long shipAddrNo, long purchaseNo, Long mid, String userAgentTypeStr, String userDeviceOsTypeStr) throws Exception {
//        OrderCompleteResponse orderCompleteResponse = new OrderCompleteResponse();
//
//
//        OrderCompletePaymentInfo orderCompletePaymentInfo = selectOrderCompletePaymentInfo(purchaseNo, mid);
//        OrderCompleteShipInfo orderCompleteShipInfo = selectOrderCompleteShipInfo(shipAddrNo, mid);
//        Purchase purchase = selectOrderCompletePurchaseInfo(purchaseNo);
//        List<OrderCompleteProd> orderCompleteProdList = orderCompleteProdFinder.findOrderCompleteProd(purchaseNo);
//        List<Bundle> orderBundleList = selectOrderCompleteBundleInfo(purchaseNo);   //bundleList 추가. ESCROW-332
//
//        orderCompleteResponse.setPurchaseMart(selectOrderCompletePurchaseMartInfo(purchaseNo));
//
//        // 티켓/지역상품 포함된경우 배송정보 미노출
//        boolean isContainTicket = orderCompleteProdList.stream().anyMatch(p -> ORDER_PROD_PROD_TYPE_E.equals(p.getProdType()) || ORDER_PROD_PROD_TYPE_L.equals(p.getProdType()));    // 티켓상품 포함여부
//        if (isContainTicket) {
//            orderCompleteResponse.setDisplayShipAddr(false); // 배송정보 미노출
//        } else {
//            orderCompleteResponse.setDisplayShipAddr(true); // 배송정보 노출
//        }
//
//        // 배너 정보 전달 - (오류가 나거나 호출이 안돼도 그냥 패스한다.)
//        try {
//            List<OrderProd> orderProds = orderCompleteProdList.stream()
//                    .map(orderCompleteProd -> orderCompleteProd.getOrderProd())
//                    .collect(Collectors.toList());
//            orderCompleteResponse.setOrderBannerManage(orderBannerManageService.getOrderBannerInfo(userAgentTypeStr, orderProds));
//        } catch (Exception e) {
//            log.info("getOrderBannerInfo exception", e);
//        }
//
//        if (EscrowStringUtils.isNotEmpty(orderCompletePaymentInfo)
//                && EscrowStringUtils.isNotEmpty(orderCompleteShipInfo)
//                && EscrowStringUtils.isNotEmpty(purchase)
//                && EscrowStringUtils.isNotEmpty(orderCompleteProdList)) {
//
//            //암호화 대상 컬럼 복호화
//            orderCompleteShipInfo.setPhone(EscrowStringUtils.phoneNumberHyphenAdd(cryptoService.decryptMobile(orderCompleteShipInfo.getPhone()), "N"));
//            orderCompleteShipInfo.setReceiverNm(cryptoService.decryptName(orderCompleteShipInfo.getReceiverNm()));
//
//            orderCompleteResponse.setOrderCompletePaymentInfo(orderCompletePaymentInfo);
//            orderCompleteResponse.setOrderCompleteShipInfo(orderCompleteShipInfo);
//            orderCompleteResponse.setPurchase(purchase);
//            orderCompleteResponse.setOrderProdList(orderCompleteProdList);
//            orderCompleteResponse.setBundleList(orderBundleList);
//        }
//
//        //플랫폼, osType 세팅
//        orderCompleteResponse.setPlatForm(userAgentTypeStr);
//        orderCompleteResponse.setOsType(userDeviceOsTypeStr);
//
//        log.info(ORDER_CREATE_STEP, " >>> 주문완료 END - purchaseNo={}", orderCompleteResponse.getPurchaseNo());
//        return orderCompleteResponse;
//    }
//
//    /**
//     * 주문완료 배송정보 조회
//     *
//     * @param shipAddrNo
//     * @return
//     */
//    @Override
//    public OrderCompleteShipInfo selectOrderCompleteShipInfo(long shipAddrNo, Long mid) {
//        return orderCompleteMapper.selectOrderCompleteShipInfo(shipAddrNo, mid);
//    }
//
//    /**
//     * 주문완료 결제정보 조회
//     *
//     * @param purchaseNo
//     * @return
//     */
//    @Override
//    public OrderCompletePaymentInfo selectOrderCompletePaymentInfo(long purchaseNo, Long mid) {
//        return orderCompleteMapper.selectOrderCompletePaymentInfo(purchaseNo, mid);
//    }
//
//    /**
//     * 주문완료 구매정보 조회
//     *
//     * @param purchaseNo
//     * @return
//     */
//    @Override
//    public Purchase selectOrderCompletePurchaseInfo(long purchaseNo) {
//        return orderCompleteMapper.selectOrderCompletePurchaseInfo(purchaseNo);
//    }
//
//    /**
//     * 주문완료 마트정보 조회
//     *
//     * @param purchaseNo
//     * @return
//     * @throws Exception
//     */
//    @Override
//    public PurchaseMart selectOrderCompletePurchaseMartInfo(long purchaseNo) {
//        return orderCompleteMapper.selectOrderCompletePurchaseMartInfo(purchaseNo);
//    }
//
//
//    /**
//     * 주문완료 번들정보 조회
//     *
//     * @param purchaseNo
//     * @return
//     */
//    @Override
//    public List<Bundle> selectOrderCompleteBundleInfo(long purchaseNo) {
//        return orderCompleteMapper.selectOrderCompleteBundle(purchaseNo);
//    }
//}
