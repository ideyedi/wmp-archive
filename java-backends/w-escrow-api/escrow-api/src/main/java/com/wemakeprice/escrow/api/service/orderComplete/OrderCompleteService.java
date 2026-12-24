package com.wemakeprice.escrow.api.service.orderComplete;

import com.wemakeprice.escrow.api.mapper.order.OrderCompleteMapper;
import com.wemakeprice.escrow.api.service.order.OrderBannerManageService;
import com.wemakeprice.escrow.common.dto.order.OrderBannerManage;
import com.wemakeprice.escrow.common.dto.order.complete.OrderCompleteGiftInfo;
import com.wemakeprice.escrow.common.dto.order.complete.OrderCompletePaymentInfo;
import com.wemakeprice.escrow.common.dto.order.complete.OrderCompleteProd;
import com.wemakeprice.escrow.common.dto.order.complete.OrderCompleteResponse;
import com.wemakeprice.escrow.common.dto.order.complete.OrderCompleteShipInfo;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.order.production.PurchaseMart;
import com.wemakeprice.escrow.common.dto.prod.Gift;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.green.crypto.CryptoService;
import com.wemakeprice.order.LogMarker;
import com.wemakeprice.order.product.ProductType;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Created by we on 2017- 2- 14.
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class OrderCompleteService {

    private final OrderCompleteMapper orderCompleteMapper;
    private final CryptoService cryptoService;
    private final OrderCompleteProdFinder orderCompleteProdFinder;
    private final OrderBannerManageService orderBannerManageService;

    public OrderCompleteResponse selectOrderComplete(long shipAddrNo, long purchaseNo, Long mid, String userAgentStr, String userDeviceOsStr) {

        List<OrderCompleteProd> orderCompleteProdList = orderCompleteProdFinder.findOrderCompleteProd(purchaseNo);

        // E티켓/지역상품 포함된 경우 배송정보 미노출
        boolean isContainTicket = orderCompleteProdList.stream()
            .anyMatch(prod -> ProductType.isNoneDeliveryProd(prod.getProdType())); // E티켓/지역 상품 포함여부

        OrderBannerManage orderBannerManage = this.getOrderBannerManage(userAgentStr, orderCompleteProdList);
        Purchase purchase = orderCompleteMapper.selectOrderCompletePurchaseInfo(purchaseNo); // 주문완료 구매정보 조회
        PurchaseMart purchaseMart = orderCompleteMapper.selectOrderCompletePurchaseMartInfo(purchaseNo); // 주문완료 마트정보 조회
        OrderCompletePaymentInfo orderCompletePaymentInfo = orderCompleteMapper.selectOrderCompletePaymentInfo(purchaseNo, mid); // 주문완료 결제정보 조회
        OrderCompleteShipInfo orderCompleteShipInfo = orderCompleteMapper.selectOrderCompleteShipInfo(shipAddrNo, mid); // 주문완료 배송정보 조회

        OrderCompleteResponse orderCompleteResponse = new OrderCompleteResponse();
        orderCompleteResponse.setPurchaseNo(purchaseNo);
        orderCompleteResponse.setPlatForm(userAgentStr);
        orderCompleteResponse.setOsType(userDeviceOsStr);
        orderCompleteResponse.setOrderBannerManage(orderBannerManage);
        orderCompleteResponse.setPurchaseMart(purchaseMart);
        orderCompleteResponse.setDisplayShipAddr(!isContainTicket);

        if (EscrowStringUtils.isNotEmpty(orderCompletePaymentInfo) && EscrowStringUtils.isNotEmpty(orderCompleteShipInfo)
                && EscrowStringUtils.isNotEmpty(purchase) && EscrowStringUtils.isNotEmpty(orderCompleteProdList)) {

            List<Bundle> orderBundleList = orderCompleteMapper.selectOrderCompleteBundle(purchaseNo); // 주문완료 번들정보 조회

            //암호화 대상 컬럼 복호화
            String mobileNumber = cryptoService.decryptMobile(orderCompleteShipInfo.getPhone());
            String receiverNm = cryptoService.decryptName(orderCompleteShipInfo.getReceiverNm());

            orderCompleteShipInfo.setPhone(EscrowStringUtils.phoneNumberHyphenAdd(mobileNumber, "N"));
            orderCompleteShipInfo.setReceiverNm(receiverNm);

            orderCompleteResponse.setOrderCompletePaymentInfo(orderCompletePaymentInfo);
            orderCompleteResponse.setOrderCompleteShipInfo(orderCompleteShipInfo);
            orderCompleteResponse.setPurchase(purchase);
            orderCompleteResponse.setOrderProdList(orderCompleteProdList);
            orderCompleteResponse.setBundleList(orderBundleList);

            // 선물하기 정보 입력
            Gift gift = orderCompleteMapper.selectOrderCompleteGiftInfo(purchaseNo); // 선물하기 정보 조회
            if (gift != null) {

                OrderCompleteGiftInfo giftInfo = new OrderCompleteGiftInfo();
                giftInfo.setGiftExpireDate(gift.getReceiveLimitDtAsLocalDate());
                giftInfo.setGiftChannelType(gift.getGiftChannelType());
                giftInfo.setGiftNo(String.valueOf(gift.getGiftNo()));
                giftInfo.setShareKey(gift.getShareKey());
                giftInfo.setReceiverNm(receiverNm);

                orderCompleteResponse.setOrderCompleteGiftInfo(giftInfo);
            }
        }

        log.info(LogMarker.ORDER_CREATE_STEP, " >>> 주문완료 END - purchaseNo={}", purchaseNo);
        return orderCompleteResponse;
    }

    /*
     * 배너 정보 전달 - (오류가 나거나 호출이 안돼도 그냥 패스한다.)
     */
    private OrderBannerManage getOrderBannerManage(String userAgentStr, List<OrderCompleteProd> orderCompleteProdList) {

        OrderBannerManage orderBannerManage = null;
        try {
            List<OrderProd> orderProds = orderCompleteProdList.stream()
                .map(OrderCompleteProd::getOrderProd)
                .collect(Collectors.toList());

            orderBannerManage = orderBannerManageService.getOrderBannerInfo(userAgentStr, orderProds);

        } catch (Exception e) {
            log.info("getOrderBannerInfo exception", e);
        }
        return orderBannerManage;
    }
}
