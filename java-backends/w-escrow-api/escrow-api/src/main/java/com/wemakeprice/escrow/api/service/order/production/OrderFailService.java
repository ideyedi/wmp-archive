package com.wemakeprice.escrow.api.service.order.production;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.mapper.order.OrderFailMapper;
import com.wemakeprice.escrow.api.service.order.OrderStockService;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.api.service.stock.item.StockStatus;
import com.wemakeprice.escrow.common.dto.order.PurchaseProdType;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.PaymentSeed;
import com.wemakeprice.escrow.common.dto.payment.PaymentStatus;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.escrow.support.coupon.RemoteCouponBusinessException;
import com.wemakeprice.order.discount.coupon.CouponServiceAdaptor;
import com.wmp.point.dto.CancelPointDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderFailService {

    private final OrderStockService orderStockService;
    private final OrderFailMapper orderFailMapper;
    private final OrderPointLogic orderPointLogic;
    private final CouponServiceAdaptor couponServiceAdaptor;

    /**
     * 주문데이타 Validation 도중 오류 처리
     * 가차감 처리된 재고에 대해서 S0->S9로 변경 한다.
     * 주문생성 실패시 cart_path_seed에 실패사유를 저장한다.
     */
    public void validationFail(PaymentOrder paymentOrder, Exception e) {
        orderStockService.updateStockBuyStatus(paymentOrder.getBundleList(), StockStatus.FAIL_VALID.getCode());

        //실시간 재고체크시 파트너사에서 문제가 발생하면 cartPathSeed의 realTimeStock에 파트너사 아이디가 셋팅된다
        orderFailMapper.updateCartPathSeedFail(paymentOrder.getCartPathSeed().getCartPathNo(), paymentOrder.getCartPathSeed().getPartnerId(), extractComment(e));
    }

    private String extractComment(Exception e) {
        if (e instanceof InvalidRequestParameterException
                || e instanceof RemoteCouponBusinessException) {
            return e.getMessage();
        }
        return EscrowStringUtils.droppingMessage(ExceptionUtils.getFullStackTrace(e), 1900);
    }

    /**
     * 주문생성 데이타 생성 도중 정의안된 오류가 발생할 경우 주문 실패 처리
     */
    public void orderFail(OrderRequest request, Exception e) {
        PaymentOrder paymentOrder = request.getPaymentOrder();
        PurchaseProdType purchaseProdType = request.getPurchaseProdType();

        updatePaymentSeedFail(paymentOrder);
        updatePaymentFail(paymentOrder, extractComment(e));

        orderStockService.completeStockFail(paymentOrder, purchaseProdType);

        // PG 호출이 발생하지 않았을 경우 에러 발생 시 사용처리된 포인트 회수
        if (!request.isPgApproved()) {
            if (paymentOrder.getUseTransactionData() != null && paymentOrder.getCancelPointDTO() == null) {
                CancelPointDTO cancelPointDTO = orderPointLogic.userPointCancel(paymentOrder);
                paymentOrder.setCancelPointDTO(cancelPointDTO);
            }
        }

        // 사용처리된 쿠폰 미사용처리
        couponServiceAdaptor.cancel(request);
    }

    private void updatePaymentSeedFail(PaymentOrder paymentOrder) {
        PaymentSeed paymentSeed = paymentOrder.getPaymentSeed();
        paymentSeed.setPaymentStatus(PaymentStatus.F4);
        paymentSeed.setChgDt(DateTimeUtils.getToday());
        // 포인트 사용금액 존재시 유/무료 금액설정
        paymentSeed.setUsePoint(paymentOrder.getUsePointDTO());
        paymentSeed.setCancelPointAmount(paymentSeed.getPointAmount());
        orderFailMapper.updatePaymentSeedFail(paymentSeed);
    }

    public void updatePaymentFail(PaymentOrder paymentOrder, String errorMessage) {
        Payment payment = paymentOrder.getPayment();
        payment.setPaymentStatus(PaymentStatus.F4);
        payment.setComment(errorMessage);
        payment.setReceiveCd(EscrowStringUtils.NVL(paymentOrder.getPgReturn().getReceiveCd()));
        payment.setChgDt(DateTimeUtils.getToday());
        orderFailMapper.updatePaymentFail(payment);
    }
}
