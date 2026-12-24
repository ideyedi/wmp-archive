package com.wemakeprice.escrow.api.service.order;

import static com.wemakeprice.order.LogMarker.V_BANK;

import com.wemakeprice.escrow.api.config.db.construct.TransactionManagerName;
import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.mapper.order.OrderVBankMapper;
import com.wemakeprice.escrow.api.service.friendrecommend.FriendRecommendService;
import com.wemakeprice.escrow.api.service.notification.MessageMailDto;
import com.wemakeprice.escrow.api.service.notification.MessageMailService;
import com.wemakeprice.escrow.api.service.order.production.OrderProductionLogic;
import com.wemakeprice.escrow.api.service.ticket.TicketServiceManager;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.notification.NotificationType;
import com.wemakeprice.escrow.common.dto.order.ApprovalCompletionData;
import com.wemakeprice.escrow.common.dto.order.ApprovalCompletionType;
import com.wemakeprice.escrow.common.dto.order.payment.PaymentVbankManage;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.order.production.OrderTicket;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.PaymentSeed;
import com.wemakeprice.escrow.common.dto.payment.PaymentStatus;
import com.wemakeprice.escrow.common.dto.prod.Basic;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.prod.Ticket;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.dto.ship.Shipping;
import com.wemakeprice.escrow.common.dto.ship.ShippingAddress;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import com.wemakeprice.escrow.support.coupon.CouponAdaptor;
import com.wemakeprice.order.product.creator.BasicCreator;
import com.wemakeprice.order.product.creator.ProdCreator;
import com.wemakeprice.order.product.creator.TicketCreator;
import com.wemakeprice.order.shipping.ShippingService;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

@Slf4j
@RequiredArgsConstructor
@Service
public class OrderVBankService {

    private final OrderVBankMapper orderVBankMapper;

    private final PaymentVbankManageService paymentVbankManageService;
    private final MessageMailService messageMailService;
    private final ShippingService shippingService;
    private final FriendRecommendService friendRecommendService;
    private final TicketServiceManager ticketServiceManager;

    private final OrderProductionLogic orderProductionLogic;
    private final CouponAdaptor couponAdaptor;


    /**
     * 가상계좌 주문 완료
     * PaymentVbankManage에 대기로 pg거래번호 등록
     */
    @Transactional(value = TransactionManagerName.ESCROW, isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public ApprovalCompletionData completeVBank(ApprovalCompletionData approvalCompletionData) {

        StringBuilder logInfo = new StringBuilder("\n completeVBank Start");
        try {
            logInfo.append("\n approvalCompletionData : ").append(approvalCompletionData.toString());

            // Validation, OrderPaymentProcess 처리
            this.setPaymentVBankManage(approvalCompletionData);
            logInfo.append("\n setOrderPaymentProcess  : ").append(approvalCompletionData.toString());

            // 성공처리..
            approvalCompletionData.setApprovalCompletionType(ApprovalCompletionType.SUCCESS);
            logInfo.append("\n setApprovalCompletionType ");
            logInfo.append("\n completeVBank end ");
            return approvalCompletionData;

        } catch (Exception e) {
            // 오류발생시 결과코드 fail로 리턴
            approvalCompletionData.setApprovalCompletionType(ApprovalCompletionType.FAIL);
            approvalCompletionData.setResultCode("fail");
            return approvalCompletionData;

        } finally {
            log.info(V_BANK, logInfo.toString());
        }
    }

    /**
     * 입금확인 배치에서 호출되는 서비스
     */
    public PaymentVbankManage updateStatusVBank(PaymentVbankManage paymentVbankManage) {
        boolean isSuccess = false;

        StringBuilder logInfo = new StringBuilder();
        logInfo.append("\n updateStatusVBank START");
        try {
            /* 가상계좌 정보 조회 */
            PaymentOrder paymentOrder = this.getVBankPaymentOrder(paymentVbankManage.getPurchaseNo());
            logInfo.append("\n getVBankData success ");

            /* 가상계좌 상태 변경 */
            this.proceedPaymentCompletion(paymentOrder);
            logInfo.append("\n resultProcess success ");

            isSuccess = true;

        } catch (Exception e) {
            log.warn(V_BANK, "update status vBank error!", e);

        } finally {
            logInfo.append("\n isSuccess : ").append(isSuccess);

            paymentVbankManage.setChgId(StringUtils.hasText(paymentVbankManage.getChgId()) ? paymentVbankManage.getChgId() : Constants.BATCH);
            paymentVbankManage.setResultMessage(isSuccess ? Constants.RESULT_MSG_SUCCESS : Constants.RESULT_MSG_FAIL);
            paymentVbankManage.setResultCd(isSuccess ? Constants.PAY_VBANK_PROCESS_STATUS_SUCESS : Constants.PAY_VBANK_PROCESS_STATUS_FAIL);
            paymentVbankManage.setProcessStatus(isSuccess ? Constants.PAY_VBANK_PROCESS_STATUS_SUCESS : Constants.PAY_VBANK_PROCESS_STATUS_FAIL);

            logInfo.append("\n paymentVBankManage : ").append(paymentVbankManage.toString());
            paymentVbankManageService.updatePaymentVbankManage(paymentVbankManage);
        }

        if (isSuccess) {
            try {
                /* 문자 & 메일 발송 */
                    messageMailService.sendMessageMail(MessageMailDto.builder()
                        .type(NotificationType.VBANK_COMPLETE)
                        .purchaseNo(paymentVbankManage.getPurchaseNo())
                        .build());
                    logInfo.append("\n isSendMessageMail is success");

            } catch (Exception e) {
                logInfo.append("@sendMessageMail error : ").append(ExceptionUtils.getStackTrace(e));
            }
        }
        logInfo.append("\n updateStatusVBank END");
        log.info(V_BANK, logInfo.toString());

        return paymentVbankManage;
    }

    private void setPaymentVBankManage(ApprovalCompletionData approvalCompletionData) {

        if (approvalCompletionData == null || !StringUtils.hasText(approvalCompletionData.getPgOid())) {
            log.warn(V_BANK, "무통장 입금시 PGOID가 존재하지 않습니다 - {}", approvalCompletionData);
            /* 실패 데이터 저장 */
            this.insertPaymentVBankPgLog(approvalCompletionData);
            throw new InvalidRequestParameterException(EscrowApiResult.VBANK_FAIL, "PGOID가 존재하지 않습니다");
        }

        if (StringUtils.isEmpty(approvalCompletionData.getReqType())) {
            log.error(V_BANK, "무통장 입금시 처리 타입정보가 존재하지 않습니다");
            throw new InvalidRequestParameterException(EscrowApiResult.VBANK_FAIL, "처리 타입정보가 존재하지 않습니다");
        }

        /* pgOid로 구매정보 조회 */
        Purchase purchase = orderVBankMapper.selectPurchaseByPgOid(approvalCompletionData.getPgOid());
        if (purchase == null) {
            log.error(V_BANK, "PG OID로 구매정보를 조회할수 없습니다. pgOid[{}]", approvalCompletionData.getPgOid());
            throw new InvalidRequestParameterException(EscrowApiResult.VBANK_FAIL, "setPaymentVBankManage 구매정보를 조회할수 없습니다.");
        }

        StringBuilder logInfo = new StringBuilder("\n setPaymentVBankManage log start");
        logInfo.append("\n purchase : ").append(purchase);

        PaymentVbankManage paymentVbankManage = new PaymentVbankManage();
        paymentVbankManage.setPurchaseNo(purchase.getPurchaseNo());
        paymentVbankManage.setProcessType(Constants.ORD_PAY_PROCESS_TYPE_VBANKCOMPLETE);

        /* Create or Update PaymentVBankManage */
        String resultCode;
        paymentVbankManage = paymentVbankManageService.selectPaymentVbankManage(paymentVbankManage);
        if (paymentVbankManage == null) {
            resultCode = this.createPaymentVBankManage(approvalCompletionData, purchase.getPurchaseNo(), logInfo);
        } else {
            resultCode = this.updatePaymentVBankManage(approvalCompletionData, paymentVbankManage, logInfo);
        }

        approvalCompletionData.setApprovalCompletionType(ApprovalCompletionType.SUCCESS);
        approvalCompletionData.setResultCode(resultCode);

        logInfo.append("\n setPaymentVBankManage log end");
        log.info(V_BANK, logInfo.toString());
    }

    private String createPaymentVBankManage(ApprovalCompletionData approvalCompletionData, long purchaseNo, StringBuilder logInfo) {
        // 최초 등록시.
        PaymentVbankManage paymentVbankManage = new PaymentVbankManage();
        paymentVbankManage.setPurchaseNo(purchaseNo);
        paymentVbankManage.setRegId("PG");
        paymentVbankManage.setRegDt(DateTimeUtils.getToday());
        paymentVbankManage.setProcessStatus(Constants.PAY_VBANK_PROCESS_STATUS_READY);
        paymentVbankManage.setPgOrgTid(StringUtils.hasText(approvalCompletionData.getPgOrgTid()) ? approvalCompletionData.getPgOrgTid() : "");

        // 입금확인인 경우
        if (Constants.PAYMENT_TYPE_COMPLETE.equals(approvalCompletionData.getReqType())) {
            logInfo.append("\n 입금확인요청 ");
            paymentVbankManage.setProcessType(Constants.ORD_PAY_PROCESS_TYPE_VBANKCOMPLETE);
        } else {
            log.error(V_BANK, "무통장입금 취소시 해당 PGOID로 입금확인 요청된 데이터가 존재하지 않습니다. pgOid[{}]", approvalCompletionData.getPgOid());
            // 취소인 경우
            throw new InvalidRequestParameterException(EscrowApiResult.VBANK_FAIL, "무통장입금 취소시 해당 PGOID로 입금확인 요청된 데이터가 존재하지 않습니다.");
        }

        // Create
        paymentVbankManageService.createPaymentVbankManage(paymentVbankManage);
        logInfo.append("\n 입금확인요청 완료 ");

        return "OK";
    }

    private String updatePaymentVBankManage(ApprovalCompletionData approvalCompletionData, PaymentVbankManage paymentVbankManage, StringBuilder logInfo) {
        logInfo.append("\n 기 등록된 데이터가 존재합니다. ");
        logInfo.append("\n paymentVBankManage :  ").append(paymentVbankManage.toString());

        switch (paymentVbankManage.getProcessStatus()) {
            // 상태가 대기인경우
            case Constants.PAY_VBANK_PROCESS_STATUS_READY:
                paymentVbankManage.setChgId("PG");
                paymentVbankManage.setChgDt(DateTimeUtils.getToday());

                if (Constants.PAYMENT_TYPE_COMPLETE.equals(approvalCompletionData.getReqType())) { // 입금확인인 경우
                    logInfo.append("\n 입금확인요청 ");
                    paymentVbankManage.setProcessStatus(Constants.PAY_VBANK_PROCESS_STATUS_READY);

                } else { // 취소인 경우
                    logInfo.append("\n 입금취소요청 ");
                    paymentVbankManage.setProcessStatus(Constants.PAY_VBANK_PROCESS_STATUS_CANCEL);
                }

                // Update..
                paymentVbankManageService.updatePaymentVbankManage(paymentVbankManage);
                logInfo.append("\n 수정완료 ");

                return "already process";

            // 기 취소처리나 실패된경우
            case Constants.PAY_VBANK_PROCESS_STATUS_CANCEL:
            case Constants.PAY_VBANK_PROCESS_STATUS_FAIL:
                if (Constants.PAYMENT_TYPE_COMPLETE.equals(approvalCompletionData.getReqType())) {
                    logInfo.append("\n 재입금처리 ");

                    paymentVbankManage.setChgId("PG");
                    paymentVbankManage.setChgDt(DateTimeUtils.getToday());
                    paymentVbankManage.setProcessStatus(Constants.PAY_VBANK_PROCESS_STATUS_READY);

                    // update
                    paymentVbankManageService.updatePaymentVbankManage(paymentVbankManage);

                } else {
                    log.error(V_BANK, "무통장 입금확인 이미 취소처리 되었습니다. pgOid[{}]", approvalCompletionData.getPgOid());
                    throw new InvalidRequestParameterException(EscrowApiResult.VBANK_FAIL, "이미 취소처리 되었습니다");
                }
                return "reprocess";

            default:
                log.info(V_BANK, "무통장 입금확인 이미 입금확인 처리되었습니다. pgOid[{}]", approvalCompletionData.getPgOid());
                return "already process";
        }
    }

    /**
     * pgOid 없어 입금확인/취소 실패시 해당 데이터 저장
     */
    private void insertPaymentVBankPgLog(ApprovalCompletionData approvalCompletionData) {
        try {
            if (approvalCompletionData == null || StringUtils.isEmpty(approvalCompletionData.getPgTid())) {
                return;
            }

            // 중복 insert를 막기위해 기존 값 select
            String rtnPgTid = orderVBankMapper.selectPaymentVbankPgLog(approvalCompletionData.getPgTid());
            if (StringUtils.isEmpty(rtnPgTid)) {
                orderVBankMapper.insertPaymentVbankPgLog(approvalCompletionData);
            }

        } catch (Exception e) {
            log.info(V_BANK, "fail insertPaymentVBankPgLog - {}", approvalCompletionData, e);
        }
    }

    private PaymentOrder getVBankPaymentOrder(long purchaseNo) {

        Purchase purchase = orderVBankMapper.selectPurchaseNo(purchaseNo);
        Payment payment = orderVBankMapper.selectPayment(purchase.getPaymentNo());

        if (payment.getParentMethodCd() != ParentMethodCd.VBANK) {
            throw new InvalidRequestParameterException(EscrowApiResult.VBANK_FAIL, "가상계좌 주문이 아닙니다.");
        }
        if (payment.getPaymentStatus() != PaymentStatus.F2) {
            throw new InvalidRequestParameterException(EscrowApiResult.WAIT_NOT_VBANK, "결제 대기 상태가 아닙니다.");
        }

        PaymentSeed paymentSeed = orderVBankMapper.selectPaymentSeed(purchase.getPaymentNo());
        List<Bundle> bundleList = orderVBankMapper.selectBundle(purchaseNo);

        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setPurchase(purchase);
        paymentOrder.setPayment(payment);
        paymentOrder.setPaymentSeed(paymentSeed);
        paymentOrder.setBundleList(bundleList);

        if (bundleList != null) {
            for (Bundle bundle : bundleList) {
                // Shipping 조회
                Shipping shipping = orderVBankMapper.selectShipping(bundle.getBundleNo());
                // ShippingAddress 조회
                ShippingAddress shippingAddress = orderVBankMapper.selectShippingAddress(shipping.getShipAddrNo());
                // 상폼정보 조회
                List<OrderProd> orderProdList = orderVBankMapper.selectOrderProd(bundle.getBundleNo());

                bundle.setShipping(shipping);
                bundle.setShippingAddress(shippingAddress);
                bundle.setOrderProdList(orderProdList);

                // 마지막에 들어간것 기준으로 처리
                paymentOrder.setShippingAddress(shippingAddress);
            }
        }

        return paymentOrder;
    }

    /**
     * 주문 완료 처리
     */
    private void proceedPaymentCompletion(PaymentOrder paymentOrder) {
        String today = DateTimeUtils.getToday();
        this.setPaymentStatusToComplete(paymentOrder, today);

        /* shipping 데이터 업데이트 */
        shippingService.complete(paymentOrder);

        /* 데이터 업데이트 처리 */
        orderVBankMapper.updatePaymentSeed(paymentOrder.getPaymentSeed());
        orderVBankMapper.updatePayment(paymentOrder.getPayment());

        /* 결제완료이고, 안심번호 사용할경우 안심번호 저장 */
        log.info(V_BANK, "안심번호 저장 : [paymentStatus={}, parentMethod={}]", paymentOrder.getPayment().getPaymentStatus(),  paymentOrder.getPayment().getParentMethodCd());
        if (PaymentStatus.F3.equals(paymentOrder.getPayment().getPaymentStatus())) {
            if (Constants.Y.equalsIgnoreCase(paymentOrder.getShippingAddress().getSafetyNoUseYn())) {
                /* 안심번호 설정 */
                orderProductionLogic.setSafetyIssue(paymentOrder.getPurchase().getPurchaseNo(), paymentOrder.getBundleList());
            }

            // 결제완료인 경우 호출
            try {
                /* 첫구매 쿠폰발급을 위한 구매일시 저장 */
                couponAdaptor.firstIssued(paymentOrder.getPurchase().getMid(), today); // 무통장 주문의 경우 입금확인일시로 처리
            } catch (Exception e) {
                log.error(V_BANK, "안심번호 발급 exception", e);
            }

            // 티켓 발급 API 연동
            try {
                this.vBankPaymentCompleteTicketIssue(paymentOrder);
            } catch (Exception e) {
                log.error(V_BANK, "무통장입금 결제 완료 후 티켓 발급 API 연동 실패 [paymentOrder={}, exception={}]", paymentOrder, e);
            }

            // 친구추천 구매내역 저장
            friendRecommendService.saveFriendRecommendOrder(paymentOrder);
        }
    }

    /**
     * payment data 생성
     */
    private void setPaymentStatusToComplete(PaymentOrder paymentOrder, String today) {

        // payment
        Payment payment = paymentOrder.getPayment();
        payment.setPaymentStatus(PaymentStatus.F3);
        payment.setCompletedDt(today);
        payment.setChgDt(today);
        payment.setChgId(payment.getPgKind().getPgName());

        // paymentSeed
        PaymentSeed paymentSeed = paymentOrder.getPaymentSeed();
        paymentSeed.setPaymentStatus(PaymentStatus.F3);
        paymentSeed.setChgDt(today);
        paymentSeed.setChgId(payment.getPgKind().getPgName());
    }

    /**
     * 무통장입금 결제 완료 후 티켓 발급 API 연동
     */
    private void vBankPaymentCompleteTicketIssue(PaymentOrder paymentOrder) {
        boolean isNotTicketProd = !paymentOrder.hasTicketOrLocalProduct();

        // 티켓 상품이 아닌경우
        if (isNotTicketProd) {
            return;
        }

        // 주문번호로 주문티켓 정보 조회
        List<Long> orderNos = paymentOrder.getBundleList().stream()
            .flatMap(bundle -> bundle.getOrderProdList().stream())
            .map(OrderProd::getOrderNo)
            .collect(Collectors.toList());
        List<OrderTicket> orderTickets = orderVBankMapper.selectOrderTicket(orderNos);

        if (CollectionUtils.isEmpty(orderTickets)) {
            return;
        }

        // prodMap 생성
        // 티켓 발급 API 연동에서 ticket.getLinkType() 만 사용하는 상태
        Map<Long, Prod> prodMap = paymentOrder.getBundleList().stream()
            .flatMap(bundle -> bundle.getOrderProdList().stream())
            .map(orderProd -> {
                Optional<OrderTicket> optOrderTicket = orderTickets.stream()
                    .filter(orderTicket -> orderTicket.getOrderNo() == orderProd.getOrderNo())
                    .findFirst();

                if (optOrderTicket.isPresent()) {
                    Basic basic = BasicCreator.from(orderProd.getProdNo());
                    Ticket ticket = TicketCreator.from(optOrderTicket.get().getLinkType());
                    return ProdCreator.of(basic, ticket);
                }

                return null;
            })
            .filter(Objects::nonNull)
            .collect(Collectors.toMap(Prod::getProductNo, Function.identity(), (e1, e2) -> e1));

        if (CollectionUtils.isEmpty(prodMap)) {
            return;
        }

        // 티켓 발급 API 연동
        ticketServiceManager.issue(paymentOrder, prodMap);
    }
}
