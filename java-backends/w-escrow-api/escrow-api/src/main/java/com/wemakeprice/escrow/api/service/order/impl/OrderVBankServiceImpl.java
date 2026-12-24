//package com.wemakeprice.escrow.api.service.order.impl;
//
//import com.wemakeprice.escrow.api.config.db.construct.TransactionManagerName;
//import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
//import com.wemakeprice.escrow.api.mapper.order.OrderVBankMapper;
//import com.wemakeprice.escrow.api.service.notification.MessageMailDto;
//import com.wemakeprice.escrow.api.service.notification.MessageMailService;
//import com.wemakeprice.escrow.api.service.order.OrderVBankService;
//import com.wemakeprice.escrow.api.service.order.PaymentVbankManageService;
//import com.wemakeprice.escrow.api.service.order.production.OrderProductionLogic;
//import com.wemakeprice.escrow.common.Constants;
//import com.wemakeprice.escrow.common.dto.notification.NotificationType;
//import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
//import com.wemakeprice.escrow.common.dto.order.ApprovalCompletionData;
//import com.wemakeprice.escrow.common.dto.order.ApprovalCompletionType;
//import com.wemakeprice.escrow.common.dto.order.payment.PaymentVbankManage;
//import com.wemakeprice.escrow.common.dto.order.production.Bundle;
//import com.wemakeprice.escrow.common.dto.order.production.Purchase;
//import com.wemakeprice.escrow.common.dto.payment.Payment;
//import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
//import com.wemakeprice.escrow.common.dto.payment.PaymentSeed;
//import com.wemakeprice.escrow.common.dto.payment.PaymentStatus;
//import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
//import com.wemakeprice.escrow.common.util.DateTimeUtils;
//import com.wemakeprice.escrow.common.util.EscrowStringUtils;
//import com.wemakeprice.escrow.support.coupon.CouponAdaptor;
//import com.wemakeprice.order.shipping.ShippingService;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.lang.exception.ExceptionUtils;
//import org.apache.commons.lang3.StringUtils;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Isolation;
//import org.springframework.transaction.annotation.Propagation;
//import org.springframework.transaction.annotation.Transactional;
//
//import static com.wemakeprice.order.LogMarker.V_BANK;
//
//@Slf4j
//@Service("OrderVBankService")
//@RequiredArgsConstructor
//public class OrderVBankServiceImpl implements OrderVBankService {
//
//    private final OrderVBankMapper orderVBankMapper;
//    private final CouponAdaptor couponAdaptor;
//    private final PaymentVbankManageService paymentVbankManageService;
//    private final OrderProductionLogic orderProductionLogic;
//    private final MessageMailService messageMailService;
//    private final ShippingService shippingService;
//
//    /**
//     * PaymentVbankManage에 대기로 pg거래번호 등록
//     *
//     * @param approvalCompletionData
//     * @return
//     */
//    @Override
//    @Transactional(value = TransactionManagerName.ESCROW, isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
//    public ApprovalCompletionData completeVbank(ApprovalCompletionData approvalCompletionData) {
//
//        StringBuffer logInfo = new StringBuffer("\n completeVbank Start");
//
//        try {
//            logInfo.append("\n approvalCompletionData : " + approvalCompletionData.toString());
//
//            // Validation, OrderPaymentProcess 처리
//            approvalCompletionData = setPaymentVbankManage(approvalCompletionData);
//            logInfo.append("\n setOrderPaymentProcess  : " + approvalCompletionData.toString());
//
//            // 성공처리..
//            approvalCompletionData.setApprovalCompletionType(ApprovalCompletionType.SUCCESS);
//            logInfo.append("\n setApprovalCompletionType ");
//            logInfo.append("\n completeVbank end ");
//            return approvalCompletionData;
//        } catch (Exception e) {
//            // 오류발생시 결과코드 fail로 리턴
//            approvalCompletionData.setApprovalCompletionType(ApprovalCompletionType.FAIL);
//            approvalCompletionData.setResultCode("fail");
//
//            return approvalCompletionData;
//        } finally {
//            log.info(V_BANK, logInfo.toString());
//        }
//    }
//
//    /**
//     * 입금확인 배치에서 호출되는 서비스
//     *
//     * @param paymentVbankManage
//     * @return
//     * @throws Exception
//     */
//    public PaymentVbankManage updateStatusVBank(PaymentVbankManage paymentVbankManage) {
//        StringBuilder logInfo = new StringBuilder();
//        boolean isSuccess = false;
//
//        logInfo.append("\n updateStatusVBank START");
//        try {
//            /** 가상계좌 정보 조회 */
//            PaymentOrder paymentOrder = getVBankData(paymentVbankManage.getPurchaseNo());
//            logInfo.append("\n getVBankData success ");
//
//            /** 가상계좌 상태 변경 */
//            resultProcess(paymentOrder);
//            logInfo.append("\n resultProcess success ");
//
//            isSuccess = true;
//
//        } catch (Exception e) {
//            log.warn(V_BANK, "update status vbank error!", e);
//        } finally {
//            logInfo.append("\n isSuccess : " + isSuccess);
//
//            paymentVbankManage.setChgId(EscrowStringUtils.isNotEmpty(paymentVbankManage.getChgId()) ? paymentVbankManage.getChgId() : Constants.BATCH);
//            paymentVbankManage.setResultMessage(isSuccess ? Constants.RESULT_MSG_SUCCESS : Constants.RESULT_MSG_FAIL);
//            paymentVbankManage.setResultCd(isSuccess ? Constants.PAY_VBANK_PROCESS_STATUS_SUCESS : Constants.PAY_VBANK_PROCESS_STATUS_FAIL);
//            paymentVbankManage.setProcessStatus(isSuccess ? Constants.PAY_VBANK_PROCESS_STATUS_SUCESS : Constants.PAY_VBANK_PROCESS_STATUS_FAIL);
//
//            logInfo.append("\n paymentVbankManage : " + paymentVbankManage.toString());
//            paymentVbankManageService.updatePaymentVbankManage(paymentVbankManage);
//        }
//
//        if (isSuccess) {
//            try {
//                /** 문자 & 메일 발송 */
//                if (EscrowStringUtils.isNotEmpty(paymentVbankManage)) {
//                    messageMailService.sendMessageMail(MessageMailDto.builder()
//                        .type(NotificationType.VBANK_COMPLETE)
//                        .purchaseNo(paymentVbankManage.getPurchaseNo())
//                        .build());
//                    logInfo.append("\n isSendMessageMail is success");
//                }
//            } catch (Exception e) {
//                logInfo.append("@sendMessageMail error : " + ExceptionUtils.getStackTrace(e));
//            }
//        }
//        logInfo.append("\n updateStatusVBank END");
//        log.info(V_BANK, logInfo.toString());
//
//        return paymentVbankManage;
//    }
//
//    /**
//     * @param approvalCompletionData
//     * @return
//     */
//    private ApprovalCompletionData setPaymentVbankManage(ApprovalCompletionData approvalCompletionData) {
//        String resultCode = "";
//
//        StringBuffer logInfo = new StringBuffer("\n setPaymentVbankManage log start");
//
//        if (EscrowStringUtils.isEmpty(approvalCompletionData) || StringUtils.isBlank(approvalCompletionData.getPgOid())) {
//            log.warn(V_BANK, "무통장 입금시 PGOID가 존재하지 않습니다 - {}");
//            /** 실패 데이터 저장 */
//            this.insertPaymentVbankPgLog(approvalCompletionData);
//            throw new InvalidRequestParameterException(EscrowApiResult.VBANK_FAIL, "PGOID가 존재하지 않습니다");
//        }
//
//        if (EscrowStringUtils.isEmpty(approvalCompletionData.getReqType())) {
//            log.error(V_BANK, "무통장 입금시 처리 타입정보가 존재하지 않습니다");
//            throw new InvalidRequestParameterException(EscrowApiResult.VBANK_FAIL, "처리 타입정보가 존재하지 않습니다");
//        }
//
//        /** pgOid로 구매정보 조회 */
//        Purchase purchase = orderVBankMapper.selectPurchaseByPgOid(approvalCompletionData.getPgOid());
//        if (EscrowStringUtils.isEmpty(purchase)) {
//            log.error(V_BANK, "PG OID로 구매정보를 조회할수 없습니다. pgOid[{}]", approvalCompletionData.getPgOid());
//            throw new InvalidRequestParameterException(EscrowApiResult.VBANK_FAIL, "setPaymentVbankManage 구매정보를 조회할수 없습니다.");
//        }
//
//        logInfo.append("\n purchase : " + purchase.toString());
//        long purchaseNo = purchase.getPurchaseNo();
//
//        PaymentVbankManage paymentVbankManage = new PaymentVbankManage();
//        paymentVbankManage.setPurchaseNo(purchaseNo);
//        paymentVbankManage.setProcessType(Constants.ORD_PAY_PROCESS_TYPE_VBANKCOMPLETE);
//
//        // selectPaymentVbankManage
//        paymentVbankManage = paymentVbankManageService.selectPaymentVbankManage(paymentVbankManage);
//
//        // 데이터가 존재할경우
//        if (EscrowStringUtils.isNotEmpty(paymentVbankManage)) {
//
//            logInfo.append("\n 기 등록된 데이터가 존재합니다. ");
//            logInfo.append("\n paymentVbankManage :  " + paymentVbankManage.toString());
//
//            // 상태가 대기인경우
//            if (Constants.PAY_VBANK_PROCESS_STATUS_READY.equals(paymentVbankManage.getProcessStatus())) {
//
//                paymentVbankManage.setChgId("PG");
//                paymentVbankManage.setChgDt(DateTimeUtils.getToday());
//
//                // 입금확인경우
//                if (Constants.PAYMENT_TYPE_COMPLETE.equals(approvalCompletionData.getReqType())) {
//                    logInfo.append("\n 입금확인요청 ");
//                    paymentVbankManage.setProcessStatus(Constants.PAY_VBANK_PROCESS_STATUS_READY);
//                } else {
//                    logInfo.append("\n 입금취소요청 ");
//                    //취소인경우
//                    paymentVbankManage.setProcessStatus(Constants.PAY_VBANK_PROCESS_STATUS_CANCEL);
//                }
//
//                // Update..
//                paymentVbankManageService.updatePaymentVbankManage(paymentVbankManage);
//                logInfo.append("\n 수정완료 ");
//
//                resultCode = "already process";
//
//            } else if (Constants.PAY_VBANK_PROCESS_STATUS_CANCEL.equals(paymentVbankManage.getProcessStatus()) || Constants.PAY_VBANK_PROCESS_STATUS_FAIL.equals(paymentVbankManage.getProcessStatus())) {
//                // 기 취소처리나 실패된경우
//
//                if (Constants.PAYMENT_TYPE_COMPLETE.equals(approvalCompletionData.getReqType())) {
//
//                    logInfo.append("\n 재입금처리 ");
//
//                    paymentVbankManage.setChgId("PG");
//                    paymentVbankManage.setChgDt(DateTimeUtils.getToday());
//                    paymentVbankManage.setProcessStatus(Constants.PAY_VBANK_PROCESS_STATUS_READY);
//                    // update
//                    paymentVbankManageService.updatePaymentVbankManage(paymentVbankManage);
//                    resultCode = "reprocess";
//
//                } else {
//                    log.error(V_BANK, "무통장 입금확인 이미 취소처리 되었습니다. pgOid[{}]", approvalCompletionData.getPgOid());
//                    throw new InvalidRequestParameterException(EscrowApiResult.VBANK_FAIL, "이미 취소처리 되었습니다");
//                }
//            } else {
//                log.info(V_BANK, "무통장 입금확인 이미 입금확인 처리되었습니다. pgOid[{}]", approvalCompletionData.getPgOid());
//                resultCode = "already process";
//            }
//        } else {
//            // 최초 등록시.
//            paymentVbankManage = new PaymentVbankManage();
//            paymentVbankManage.setPurchaseNo(purchaseNo);
//            paymentVbankManage.setRegId("PG");
//            paymentVbankManage.setRegDt(DateTimeUtils.getToday());
//            paymentVbankManage.setProcessStatus(Constants.PAY_VBANK_PROCESS_STATUS_READY);
//            paymentVbankManage.setPgOrgTid(!StringUtils.isEmpty(approvalCompletionData.getPgOrgTid()) ? approvalCompletionData.getPgOrgTid() : "");
//
//            // 입금확인경우
//            if (Constants.PAYMENT_TYPE_COMPLETE.equals(approvalCompletionData.getReqType())) {
//                logInfo.append("\n 입금확인요청 ");
//                paymentVbankManage.setProcessType(Constants.ORD_PAY_PROCESS_TYPE_VBANKCOMPLETE);
//            } else {
//                log.error(V_BANK, "무통장입금 취소시 해당 PGOID로 입금확인 요청된 데이터가 존재하지 않습니다. pgOid[{}]", approvalCompletionData.getPgOid());
//                //취소인경우
//                throw new InvalidRequestParameterException(EscrowApiResult.VBANK_FAIL, "무통장입금 취소시 해당 PGOID로 입금확인 요청된 데이터가 존재하지 않습니다.");
//            }
//
//            // Create
//            paymentVbankManageService.createPaymentVbankManage(paymentVbankManage);
//            logInfo.append("\n 입금확인요청 완료 ");
//            resultCode = "OK";
//        }
//
//        approvalCompletionData.setApprovalCompletionType(ApprovalCompletionType.SUCCESS);
//        approvalCompletionData.setResultCode(resultCode);
//        logInfo.append("\n setPaymentVbankManage log end ");
//        log.info(V_BANK, logInfo.toString());
//
//        return approvalCompletionData;
//    }
//
//    /**
//     * pgOid 없어 입금확인/취소 실패시 해당 데이터 저장
//     *
//     * @param approvalCompletionData
//     */
//    private void insertPaymentVbankPgLog(ApprovalCompletionData approvalCompletionData) {
//        try {
//            if (EscrowStringUtils.isNotEmpty(approvalCompletionData) && EscrowStringUtils.isNotEmpty(approvalCompletionData.getPgTid())) {
//                // 중복 insert를 막기위해 기존 값 select
//                String rtnPgTid = orderVBankMapper.selectPaymentVbankPgLog(approvalCompletionData.getPgTid());
//                if (EscrowStringUtils.isEmpty(rtnPgTid)) {
//                    orderVBankMapper.insertPaymentVbankPgLog(approvalCompletionData);
//                }
//            }
//        } catch (Exception e) {
//            log.info(V_BANK, "fail insertPaymentVbankPgLog - {}", approvalCompletionData, e);
//        }
//    }
//
//    /**
//     * @param purchaseNo
//     * @return
//     */
//    private PaymentOrder getVBankData(long purchaseNo) {
//
//        Purchase purchase = orderVBankMapper.selectPurchaseNo(purchaseNo);
//        PaymentOrder paymentOrder = new PaymentOrder();
//        paymentOrder.setPurchase(purchase);
//
//        long paymentNo = paymentOrder.getPurchase().getPaymentNo();
//        paymentOrder.setPaymentSeed(orderVBankMapper.selectPaymentSeed(paymentNo));
//        paymentOrder.setPayment(orderVBankMapper.selectPayment(paymentNo));
//
//        if (paymentOrder.getPayment().getParentMethodCd() != ParentMethodCd.VBANK) {
//            throw new InvalidRequestParameterException(EscrowApiResult.VBANK_FAIL, "가상계좌 주문이 아닙니다.");
//        }
//
//        if (paymentOrder.getPayment().getPaymentStatus() != PaymentStatus.F2) {
//            throw new InvalidRequestParameterException(EscrowApiResult.WAIT_NOT_VBANK, "결제 대기 상태가 아닙니다.");
//        }
//
//        paymentOrder.setBundleList(orderVBankMapper.selectBundle(paymentOrder.getPurchase().getPurchaseNo()));
//        if (EscrowStringUtils.isNotEmpty(paymentOrder.getBundleList())) {
//            for (Bundle bundle : paymentOrder.getBundleList()) {
//                // Shipping 조회
//                bundle.setShipping(orderVBankMapper.selectShipping(bundle.getBundleNo()));
//                // ShippingAddress 조회
//                bundle.setShippingAddress(orderVBankMapper.selectShippingAddress(bundle.getShipping().getShipAddrNo()));
//
//                // 상폼정보 조회
//                bundle.setOrderProdList(orderVBankMapper.selectOrderProd(bundle.getBundleNo()));
//
//                // 마지막에 들어간것 기준으로 처리
//                paymentOrder.setShippingAddress(bundle.getShippingAddress());
//            }
//        }
//        return paymentOrder;
//    }
//
//    /**
//     * payment data 생성
//     */
//    private void createPaymentData(PaymentOrder paymentOrder, String today) {
//        Payment payment = paymentOrder.getPayment();
//        PaymentSeed paymentSeed = paymentOrder.getPaymentSeed();
//
//        // payment
//        payment.setPaymentStatus(PaymentStatus.F3);
//        payment.setCompletedDt(today);
//        payment.setChgDt(today);
//        payment.setChgId(payment.getPgKind().getPgName());
//
//        // paymentSeed
//        paymentSeed.setPaymentStatus(PaymentStatus.F3);
//        paymentSeed.setChgId(payment.getPgKind().getPgName());
//        paymentSeed.setChgDt(today);
//    }
//
//    /**
//     * 주문 완료 처리
//     *
//     * @param paymentOrder
//     * @return
//     */
//    private PaymentOrder resultProcess(PaymentOrder paymentOrder) {
//        String today = DateTimeUtils.getToday();
//        createPaymentData(paymentOrder, today);
//
//        /** shipping 데이터 업데이트 */
//        shippingService.complete(paymentOrder);
//
//        /** 데이터 업데이트 처리 */
//        orderVBankMapper.updatePaymentSeed(paymentOrder.getPaymentSeed());
//        orderVBankMapper.updatePayment(paymentOrder.getPayment());
//
//        /** 결제완료이고, 안심번호 사용할경우 안심번호 저장 */
//        log.info(V_BANK, "안심번호 저장 : [paymentStatus={}, parentMethod={}]", paymentOrder.getPayment().getPaymentStatus(),  paymentOrder.getPayment().getParentMethodCd());
//        if (paymentOrder.getPayment().getPaymentStatus().equals(PaymentStatus.F3)) {
//            if (Constants.Y.equalsIgnoreCase(paymentOrder.getShippingAddress().getSafetyNoUseYn())) {
//                /** 안심번호 설정 */
//                orderProductionLogic.setSafetyIssue(paymentOrder.getPurchase().getPurchaseNo(), paymentOrder.getBundleList());
//            }
//
//            try {
//                // 결제완료인 경우 호출
//                /** 첫구매 쿠폰발급을 위한 구매일시 저장 */
//                couponAdaptor.firstIssued(paymentOrder.getPurchase().getMid(), today); // 무통장 주문의 경우 입금확인일시로 처리
//            } catch (Exception e) {
//                log.error(V_BANK, "안심번호 발급 exception", e);
//            }
//        }
//        return paymentOrder;
//    }
//}
