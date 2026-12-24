package com.wemakeprice.escrow.domain.order.create;

import static com.wemakeprice.order.LogMarker.ORDER_CREATE_STEP;

import com.wemakeprice.escrow.api.service.mq.WmpMqService;
import com.wemakeprice.escrow.api.service.order.EscrowUtils;
import com.wemakeprice.escrow.api.service.order.product.DataProcessService;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.cart.CartPathSeed;
import com.wemakeprice.escrow.common.dto.order.mq.WmpMqDataInfo;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentStatus;
import com.wemakeprice.escrow.common.dto.pg.PgReturn;
import com.wemakeprice.escrow.common.model.ResultMessageType;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class OrderCreatePostProcessor {

    private final WmpMqService wmpMqService;
    private final EscrowUtils escrowUtils;
    private final OrderCreatePostProcessDelegator orderCreatePostProcessDelegator;
    private final DataProcessService dataProcessService;

    /**
     * 정상 주문에 대한 재고 상태 변경 / 상품 API 주문수량 전송
     * 1. MQ사용일경우는 MQ로 로직 수행 (비동기 방식)
     * 2. MQ미사용일경우는 Java Service로 로직 수행
     */
    public void process(OrderRequest request) throws UnsupportedEncodingException {

        PgReturn pgReturn = request.getPgReturn();
        Purchase purchase = request.getPurchase();
        boolean isApprovalResult = isPaymentSuccess(pgReturn, purchase);

        WmpMqDataInfo mqDataInfo = new WmpMqDataInfo();
        mqDataInfo.setApproval(isApprovalResult); // 정상 결제여부
        mqDataInfo.setPgReturn(pgReturn);
        mqDataInfo.setPurchase(purchase);
        mqDataInfo.setPayment(request.getPayment());
        mqDataInfo.setPaymentSeed(request.getPaymentSeed());
        mqDataInfo.setCartPathSeed(request.getCartPathSeed());
        mqDataInfo.setBundles(request.getBundleList());
        mqDataInfo.setShippingAddress(request.getShippingAddress());
        mqDataInfo.setDbMid(request.getMid());
        mqDataInfo.setEmail(URLEncoder.encode(request.getUser().getEmail(), "UTF-8"));
        mqDataInfo.setJoinNonuserParam(request.getJoinNonuserParam());
        mqDataInfo.setMemberCashReceipt(request.getMemberCashReceipt());
        mqDataInfo.setRecentlyMemberMethod(request.getRecentlyMemberMethod());
        mqDataInfo.setOrderDiscountCart(request.getOrderDiscountCart());
        mqDataInfo.setProdMap(request.getProdMapApi());
        mqDataInfo.setInnerGrade(request.getMembership().getInnerGrade().name());
        mqDataInfo.setAffiliateCd(request.getAffiliateCd());
        mqDataInfo.setAffiliateExtraInfo(request.getAffiliateExtraInfo());
        mqDataInfo.setGift(request.getPaymentOrder().getGift());
        log.info(ORDER_CREATE_STEP, "MQ_MqDataInfo - {}", mqDataInfo);

        process0(mqDataInfo);

        // PG결제 승인 실패의 경우 장바구니 삭제 X
        if (!isApprovalResult) {
            return;
        }

        //장바구니 삭제 (장바구니 제한상품 주문건은 장바구니 삭제 하지 않음)
        if(request.isCartLimit()){
            return;
        }

        // 장바구니 삭제
        this.deleteCart(request.getCartPathSeed(), request.getPayment());
    }

    /*
     * 정상결제 여부 (PG승인 성공 or 전액 포인트 결제)
     */
    private boolean isPaymentSuccess(PgReturn pgReturn, Purchase purchase) {
        return (pgReturn != null && ResultMessageType.SUCCESS.getCode().equals(pgReturn.getReceiveCd()))
            || (purchase.getTotPaymentPrice() == purchase.getPointPaymentPrice());
    }

    /**
     *  MQ 전송 여부에 따라 재고처리 & 주문후처리 진행
     */
    private void process0(WmpMqDataInfo mqDataInfo) throws UnsupportedEncodingException {
        if (escrowUtils.isMqUseYn()) {
            // MQ 사용일경우 Queue Send
            wmpMqService.sendMq(mqDataInfo);
            return;
        }

        log.info(ORDER_CREATE_STEP, "MQ Unused Mode - purchaseNo:{}", mqDataInfo.getPurchase().getPurchaseNo());
        orderCreatePostProcessDelegator.process(mqDataInfo);
    }

    /*
     * 장바구니 삭제
     */
    private void deleteCart(CartPathSeed cartPathSeed, Payment payment) {
        try {
            if (isPaymentComplete(payment)) {
                //주문완료후 장바구니 데이타 삭제 방식 변경
                //AS-IS : 건단위 삭제
                //TO-BE : CART_PATH 테이블과 JOIN하여 삭제 진행
                dataProcessService.deleteOrderCreateCartSeq(cartPathSeed);
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    private boolean isPaymentComplete(Payment payment) {
        return (ParentMethodCd.CARD.equals(payment.getParentMethodCd()) && PaymentStatus.F3.equals(payment.getPaymentStatus()))
            || ParentMethodCd.CARD != payment.getParentMethodCd();
    }
}
