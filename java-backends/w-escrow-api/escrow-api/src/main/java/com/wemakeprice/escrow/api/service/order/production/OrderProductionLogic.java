package com.wemakeprice.escrow.api.service.order.production;

import static com.wemakeprice.escrow.common.Constants.PG_RESULT_CODE_SUCCESS;
import static com.wemakeprice.order.LogMarker.ORDER_CREATE_STEP;

import com.wemakeprice.escrow.api.config.db.construct.TransactionManagerName;
import com.wemakeprice.escrow.api.service.order.OrderStockService;
import com.wemakeprice.escrow.api.service.order.SafetyIssueService;
import com.wemakeprice.escrow.api.service.order.product.DataProcessService;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.admin.PgKind;
import com.wemakeprice.escrow.common.dto.order.PurchaseProdType;
import com.wemakeprice.escrow.common.dto.order.SafetyIssue;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.PaymentSeed;
import com.wemakeprice.escrow.common.dto.payment.PaymentStatus;
import com.wemakeprice.escrow.common.dto.pg.PgReturn;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.green.crypto.CryptoService;
import com.wemakeprice.order.discount.coupon.CouponServiceAdaptor;
import com.wemakeprice.order.shipping.ShippingService;
import com.wmp.point.dto.CancelPointDTO;
import com.wmp.point.dto.UsePointDTO;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
@Service
public class OrderProductionLogic {

    private final OrderPointLogic orderPointLogic;
    private final CouponServiceAdaptor couponServiceAdaptor;
    private final DataProcessService dataProcessService;
    private final OrderStockService orderStockService;
    private final ShippingService shippingService;
    private final SafetyIssueService safetyIssueService;
    private final CryptoService cryptoService;

    /**
     * 주문 완료 - payment data 생성
     */
    public void createPaymentData(OrderRequest request, UsePointDTO usePointDTO) throws Exception {
        PaymentOrder paymentOrder = request.getPaymentOrder();
        PurchaseProdType purchaseProdType = request.getPurchaseProdType();

        PaymentSeed paymentSeed = paymentOrder.getPaymentSeed();
        Payment payment = paymentOrder.getPayment();
        PgReturn pgReturn = paymentOrder.getPgReturn();

        //포인트 존재시 포인트정보 Update
        if (!EscrowStringUtils.isEmpty(usePointDTO)) {
            payment.setPointHistoryNo(usePointDTO.getSeq());
            paymentSeed.setPaidPointAmount(Long.parseLong(usePointDTO.getCashUsedPrice()));
            paymentSeed.setFreePointAmount(Long.parseLong(usePointDTO.getFreeUsedPrice()));
        }

        if (pgReturn.getReceiveCd().equals(PG_RESULT_CODE_SUCCESS)) {
            pgSuccessCreateData(paymentOrder);
        } else {
            CancelPointDTO cancelPointDTO = orderPointLogic.userPointCancel(paymentOrder);
            paymentOrder.setCancelPointDTO(cancelPointDTO);
            this.pgFailOrder(paymentOrder, purchaseProdType);
            // 사용처리된 쿠폰 미사용처리
            couponServiceAdaptor.cancel(request);
            return;
        }

        payment.setComment(pgReturn.getReceiveMessage());
    }

    private void pgSuccessCreateData(PaymentOrder paymentOrder) {
        PaymentSeed paymentSeed = paymentOrder.getPaymentSeed();
        Payment payment = paymentOrder.getPayment();
        PgReturn pgReturn = paymentOrder.getPgReturn();

        if (paymentOrder.getPayment().getParentMethodCd().equals(ParentMethodCd.VBANK)) {
            //가상계좌정상처리시 PaymentStatus F1 -> F2로 변경
            paymentSeed.setPaymentStatus(PaymentStatus.F2);

            payment.setPaymentStatus(PaymentStatus.F2);
            payment.setPgKind(pgReturn.getPgKind());
            payment.setPgOid(pgReturn.getPgOid());
            payment.setPgMid(pgReturn.getPgMid());
            payment.setPgTid(pgReturn.getPgTid());
            payment.setReceiveCd(EscrowStringUtils.NVL(pgReturn.getReceiveCd()));
            payment.setApprovalNo(EscrowStringUtils.NVL(pgReturn.getCardApprovalNo()));

            /**무통장 Update 항목 */
            payment.setVbankNo(pgReturn.getVbankReceivedNo());
            payment.setVbankDepositorNm(pgReturn.getVbankDepositorNm());
            payment.setVbankRemitterNm(pgReturn.getVbankRemitterNm());
        } else {
            paymentSeed.setPaymentStatus(PaymentStatus.F3);

            payment.setPaymentStatus(PaymentStatus.F3);
            payment.setCompletedDt(DateTimeUtils.getToday());
            payment.setChgDt(DateTimeUtils.getToday());
            payment.setPgMid(pgReturn.getPgMid());
            payment.setPgTid(pgReturn.getPgTid());
            payment.setPgBizNo(EscrowStringUtils.NVL(pgReturn.getBizMallNo()));
            payment.setReceiveCd(EscrowStringUtils.NVL(pgReturn.getReceiveCd()));
            payment.setApprovalNo(EscrowStringUtils.NVL(pgReturn.getCardApprovalNo()));
            payment.setPgKind((!paymentOrder.getPayment().getParentMethodCd().equals(ParentMethodCd.NONE)) ? pgReturn.getPgKind() : PgKind.NONE);

            /**신용카드 승인정보 Update 항목 **/
            if (paymentOrder.getPayment().getParentMethodCd().equals(ParentMethodCd.CARD)) {
                payment.setCardNo(pgReturn.getCardNo());
                payment.setCardInterestYn(pgReturn.getCardInterestYn());
                try {
                    // PG승인 받은 값으로 할부개월수 세팅
                    payment.setCardQuota(Integer.parseInt(pgReturn.getCardQuota()));
                } catch (Exception e) {
                    // 오류나면 로그 찍기 (화면 할부개월수로 진행)
                    log.info(ORDER_CREATE_STEP, "[AFTER_PG_APPROVAL] 할부개월수 세팅오류 - {} ", pgReturn);
                }
                /**간편결제 승인정보 Update 항목 **/
            } else if (paymentOrder.getPayment().getParentMethodCd().equals(ParentMethodCd.EASY)) {
                payment.setEasyMethodCd(EscrowStringUtils.NVL(paymentOrder.getPgReturn().getEasyMethodCd()));
                payment.setEasyMethodDetailCd(EscrowStringUtils.NVL(paymentOrder.getPgReturn().getEasyMethodDetailCd()));
                payment.setEasyMethodPgCd(EscrowStringUtils.NVL(paymentOrder.getPgReturn().getPgCode()));
                /**실시간계좌이체 승인정보 Update 항목 **/
            } else if (paymentOrder.getPayment().getParentMethodCd().equals(ParentMethodCd.RBANK)) {

                /**휴대폰결제 승인정보 Update 항목 **/
            } else if (paymentOrder.getPayment().getParentMethodCd().equals(ParentMethodCd.PHONE)) {
                payment.setMobileCorp(pgReturn.getMobilePayTelecom());
                payment.setMobileNo(cryptoService.encryptMobile(pgReturn.getMobilePayCellphoneNo()));
                payment.setMobileVanCd(pgReturn.getMobileVanCd());

                /**0원결제 Update 항목 **/
            } else if (paymentOrder.getPayment().getParentMethodCd().equals(ParentMethodCd.FREE)) {
                payment.setPgTid("");
                payment.setPgOid("");
                payment.setPgKind(PgKind.NONE);
                pgReturn.setReceiveMessage("0원결제");
            }
        }
    }

    /**
     * 13. 주문 완료 처리
     */
    public void dataUpdate(PaymentSeed paymentSeed, Payment payment) {
        dataProcessService.updatePaymentSeed(paymentSeed);
        dataProcessService.updatePayment(payment);
    }

    /**
     * 주문실패시
     *
     * @param paymentOrder
     * @throws Exception
     */
    @Transactional(value = TransactionManagerName.ESCROW_SUB, isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public void pgFailOrder(PaymentOrder paymentOrder, PurchaseProdType purchaseProdType) throws Exception {
        paymentOrder.getPaymentSeed().setPaymentStatus(PaymentStatus.F4);
        dataProcessService.updatePaymentSeedFail(paymentOrder.getPaymentSeed());

        paymentOrder.getPayment().setPaymentStatus(PaymentStatus.F4);
        paymentOrder.getPayment().setComment(paymentOrder.getPgReturn().getReceiveMessage());
        paymentOrder.getPayment().setReceiveCd(EscrowStringUtils.NVL(paymentOrder.getPgReturn().getReceiveCd()));
        dataProcessService.updatePaymentFail(paymentOrder.getPayment());

        orderStockService.completeStockFail(paymentOrder, purchaseProdType);
    }

    /**
     * 안심번호 설정
     *
     * @param purchaseNo
     * @param bundleList
     */
    public void setSafetyIssue(long purchaseNo, List<Bundle> bundleList) {
        if (bundleList.isEmpty()) {
            return;
        }
        log.info("[SET_SAFETY_ISSUE] setSafetyIssue : @purchaseNo : {}", purchaseNo);
        SafetyIssue safetyIssue = new SafetyIssue();
        safetyIssue.setPurchaseNo(purchaseNo);      // 구매번호
        // 묶음단위로 Insert
        for (Bundle bundle : bundleList) {
            safetyIssue.setShipAddrNo(bundle.getShipping().getShipAddrNo());    // 배송주소번호
            safetyIssue.setBundleNo(bundle.getBundleNo());  // 묶음번호
            safetyIssue.setRequestPhone(bundle.getShippingAddress().getPhone());    // 안심번호 착신번호
            safetyIssueService.createSafetyIssue(safetyIssue);
        }
    }

    /**
     * PG승인전에 최종으로 재고수량 체크
     *
     * @param bundleList
     * @throws Exception
     */
    public void stockManager(List<Bundle> bundleList) throws Exception {
        for (Bundle bundleEach : bundleList) {
            for (OrderProd orderProd : bundleEach.getOrderProdList()) {
                for (OrderOpt orderOpt : orderProd.getOrderOpt()) {
                    orderStockService.stockManager(orderOpt);
                }
            }
        }
    }

    /**
     * PG승인 완료후 주문 후처리 진행
     * 1. 배송상태 변경(NN->D1) 무통장은 제외
     * 2. 결제상태 Update처리 (F1 -> F2 or F1 -> F3)
     *
     * @param paymentOrder
     */
    public void orderResultProcess(PaymentOrder paymentOrder) {
        try {
            if (ParentMethodCd.VBANK != paymentOrder.getPayment().getParentMethodCd()) {
                /** shipping 데이터 업데이트 */
                shippingService.complete(paymentOrder);
            }

            /** 데이터 업데이트 처리 */
            this.dataUpdate(paymentOrder.getPaymentSeed(), paymentOrder.getPayment());
        } catch (Exception e) {
            log.error("STEP-23000 orderResultProcess error", e);
            /** 업데이트 실패 처리 */
            paymentOrder.getPayment().setPaymentStatus(PaymentStatus.F4);
            paymentOrder.getPaymentSeed().setPaymentStatus(PaymentStatus.F4);

            this.dataUpdate(paymentOrder.getPaymentSeed(), paymentOrder.getPayment());
        }
    }
}
