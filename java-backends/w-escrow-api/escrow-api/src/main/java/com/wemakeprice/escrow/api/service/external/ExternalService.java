package com.wemakeprice.escrow.api.service.external;

import static com.wemakeprice.order.LogMarker.V_BANK;

import com.wemakeprice.escrow.api.config.db.construct.TransactionManagerName;
import com.wemakeprice.escrow.api.core.gateway.ResourceClientWrapper;
import com.wemakeprice.escrow.api.mapper.order.AdminMapper;
import com.wemakeprice.escrow.api.mapper.order.CashReceiptMapper;
import com.wemakeprice.escrow.api.mapper.order.ExternalOrderMapper;
import com.wemakeprice.escrow.api.mapper.order.PaymentAdvantageSlaveMapper;
import com.wemakeprice.escrow.api.service.cart.CartSaveService;
import com.wemakeprice.escrow.api.service.notification.MessageMailDto;
import com.wemakeprice.escrow.api.service.notification.MessageMailService;
import com.wemakeprice.escrow.api.service.order.OrderVBankService;
import com.wemakeprice.escrow.api.service.order.PaymentVbankManageService;
import com.wemakeprice.escrow.api.service.order.production.OrderDateProcess;
import com.wemakeprice.escrow.api.service.slave.cart.CartSlaveService;
import com.wemakeprice.escrow.api.service.stock.StockServiceManager;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.PgConstants;
import com.wemakeprice.escrow.common.dto.admin.CashReceiptGetDto;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.admin.PaymentMethod;
import com.wemakeprice.escrow.common.dto.admin.PgKind;
import com.wemakeprice.escrow.common.dto.cart.CartCount;
import com.wemakeprice.escrow.common.dto.cart.CartSaveResponse;
import com.wemakeprice.escrow.common.dto.category.GroupCategoryPcMainAllListCacheListDto;
import com.wemakeprice.escrow.common.dto.external.AppExamination;
import com.wemakeprice.escrow.common.dto.external.BusinessDayParam;
import com.wemakeprice.escrow.common.dto.external.ProdQuestionOrderInfo;
import com.wemakeprice.escrow.common.dto.external.UserTotalSummaryInfoDto;
import com.wemakeprice.escrow.common.dto.notification.NotificationType;
import com.wemakeprice.escrow.common.dto.order.ConfirmingDeposit;
import com.wemakeprice.escrow.common.dto.order.payment.PaymentVbankManage;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentSeed;
import com.wemakeprice.escrow.common.dto.payment.PaymentStatus;
import com.wemakeprice.escrow.common.dto.payment.Platform;
import com.wemakeprice.escrow.common.dto.pg.PgSetWithdraw;
import com.wemakeprice.escrow.common.dto.pg.PgWithdrawReturn;
import com.wemakeprice.escrow.common.dto.response.ApiName;
import com.wemakeprice.escrow.common.dto.response.ApiType;
import com.wemakeprice.escrow.common.dto.response.Parameter;
import com.wemakeprice.escrow.common.dto.stock.StockCancelRequest;
import com.wemakeprice.escrow.common.dto.user.MyPageInformation;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.green.util.WmpMaskingUtils;
import com.wemakeprice.green.web.client.header.CartHeader;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import com.wemakeprice.green.web.client.model.ResponseObject;
import com.wemakeprice.order.vbank.cancel.VBankCouponCancel;
import com.wmp.point.adapter.CancelTransactionData;
import com.wmp.point.adapter.support.WdsPointAdapter;
import com.wmp.point.adapter.support.WdsPointAdapterImpl;
import com.wmp.point.dto.CancelPointDTO;
import com.wmp.point.dto.request.CancelPointOptions;
import com.wmp.point.dto.request.CancelPointParams;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
@Service
public class ExternalService {

    private final AdminMapper adminMapper;
    private final ExternalOrderMapper externalOrderMapper;
    private final PaymentAdvantageSlaveMapper paymentAdvantageSlaveMapper;
    private final StockServiceManager stockServiceManager;
    private final CashReceiptMapper cashReceiptMapper;

    private final CartSaveService cartSaveService;
    private final CartSlaveService cartSlaveService;
    private final OrderVBankService orderVBankService;
    private final PaymentVbankManageService paymentVbankManageService;
    private final MessageMailService messageMailService;

    private final ResourceClientWrapper resourceClientWrapper;
    private final OrderDateProcess orderDateProcess;
    private final VBankCouponCancel vBankCouponCancel;


    /**
     * 상품상세 Q&A에서 주문정보 조회
     */
    public List<ProdQuestionOrderInfo> selectProdQuestionOrderInfo(long mid, long prodNo) {
        return externalOrderMapper.selectProdQuestionOrderInfo(mid, prodNo);
    }

    /**
     * 회원로그인시 / 비회원에 대한 장바구니번호,sessionId,장바구니 수량을 조회한다.
     * 2018-03-15 : 장바구니정보 조회 후 장바구니 정보가 없을경우 장바구니를 생성하여 리턴하는 기능 추가
     * 2018-10-29 Slave 조회후 오류발생시 Master 조회로 처리
     */
    public CartSaveResponse selectCartCookieInfo(long mid, String sessionId) {
        CartHeader cartHeader;

        Long rtnCartNo = cartSlaveService.getCartNo(mid, sessionId);
        if (rtnCartNo == null || rtnCartNo <= 0) {
            cartHeader = cartSaveService.createCartSeed(mid, false);
        } else {
            cartHeader = cartSlaveService.getCartCookieInfo(rtnCartNo, mid, sessionId);
        }

        CartSaveResponse cartSaveResponse = new CartSaveResponse();
        cartSaveResponse.setCartHeader(cartHeader);
        cartSaveResponse.setCartSaveCount(0);
        return cartSaveResponse;
    }

    /**
     * 회원, 비회원에 대한 장바구니번호, 장바구니 수량을 조회한다.
     * 장바구니정보 조회 후 장바구니 정보가 없을경우 장바구니를 생성하여 리턴
     * Slave 조회후 오류발생시 Master 조회
     */
    public CartCount getCartCount(long mid, String sessionId) {
        CartCount cartCount = new CartCount();
        try {
            Long rtnCartNo = cartSlaveService.getCartNo(mid, sessionId);
            if (rtnCartNo == null || rtnCartNo <= 0) {
                cartCount = cartSaveService.getCartCountWithCreateCartSeed(mid);
            } else {
                cartCount = cartSlaveService.getCartCount(mid, sessionId);
            }
        } catch (Exception e) {
            log.error("장바구니 수량, cartNo 등 생성 및 조회 실패 ___ error : {}", e.getMessage());
        }

        return cartCount;
    }

    /**
     * 입금확인중인 주문목록을 가져온다.
     */
    public List<ConfirmingDeposit> getConfirmingDeposit(String partnerId) {
        List<ConfirmingDeposit> confirmingDeposit = externalOrderMapper.getConfirmingDeposit(partnerId);
        if (confirmingDeposit != null) {
            for (ConfirmingDeposit order : confirmingDeposit) {
                order.setBuyerNm(WmpMaskingUtils.maskingUserName(order.getBuyerNm()));
            }
        }
        return confirmingDeposit;
    }

    /**
     * myPage 에서 추가 데이터 요청 전체 카운트
     */
    public MyPageInformation getInformationTotal(long mid) {
        UserTotalSummaryInfoDto userTotalSummaryInfo = this.getUserTotalSummaryInfo(mid);

        MyPageInformation myPageInformation = new MyPageInformation();
        myPageInformation.setMyCouponCount(userTotalSummaryInfo.getMyCouponCount());
        myPageInformation.setMyPoint(userTotalSummaryInfo.getMyPoint());
        myPageInformation.setShippingCount(userTotalSummaryInfo.getShippingCount());
        myPageInformation.setTicketCount(userTotalSummaryInfo.getTicketCount());

        return myPageInformation;
    }

    public List<GroupCategoryPcMainAllListCacheListDto> getCategory() {
        ResponseObject<List<GroupCategoryPcMainAllListCacheListDto>> allCategory = resourceClientWrapper.getForResponseObject(
            ApiType.FRONT.getId(), ApiName.ALL_CATEGORY.getPath()
            , new ParameterizedTypeReference<ResponseObject<List<GroupCategoryPcMainAllListCacheListDto>>>() {}
        );
        return allCategory.getData();
    }

    /**
     * 무통장입금 주문 취소처리 외부API 개발
     * - 마이페이지 입금취소, 입금만료 배치
     * chgId : mypage(마이페이지), batch(입금만료 배치)
     */
    @Transactional(value = TransactionManagerName.ESCROW, isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public String cancelVBank(long purchaseNo, String chgId) throws Exception {

        StringBuilder logInfo = new StringBuilder();
        String retCode = "";

        logInfo.append("\n cancelVBank START");
        logInfo.append("\n purchaseNo : ").append(purchaseNo);
        logInfo.append("\n chgId : ").append(chgId);

        /** 입금확인 대기가 존재할경우 무통자 주문취소 제한처리 */
        PaymentVbankManage paymentVbankManage = paymentVbankManageService.selectVbankCompleteReady(purchaseNo);
        if (paymentVbankManage != null) {
            logInfo.append("\n isVBankCompleteReady is true");

            // 클레임배치 일경우 입금확인처리
            if (Constants.CLAIM_BATCH.equalsIgnoreCase(chgId)) {
                paymentVbankManage.setChgId(chgId);
                paymentVbankManage = orderVBankService.updateStatusVBank(paymentVbankManage);

                // 정상 입금확인 처리된경우
                if (Constants.PAY_VBANK_PROCESS_STATUS_SUCESS.equals(paymentVbankManage.getResultCd())) {
                    retCode = Constants.RESULT_MSG_VBANK_COMPLETE_SUCCESS;
                } else {
                    logInfo.append("\n updateStatusVBank fail..");
                    // 그외 실패처리
                    retCode = Constants.RESULT_MSG_FAIL;
                }
            } else {
                retCode = Constants.RESULT_MSG_VBANK_COMPLETE_READY;
            }
        } else {
            Payment payment = externalOrderMapper.selectPayment(purchaseNo);
            // payment 데이터 체크
            if (payment != null) {
                /** 무통장 주문이면서 결제상태가 요청(F2) 상태인경우 */
                if (ParentMethodCd.VBANK.equals(payment.getParentMethodCd()) && PaymentStatus.F2.equals(payment.getPaymentStatus())) {
                    // 주문에 사용된 포인트 조회
                    PaymentSeed paymentSeedInfo = externalOrderMapper.selectPaymentSeed(payment.getPaymentNo());
                    // 포인트 사용금액이 있는경우 MID를 가져오기위해 구매정보 테이블 조회
                    Purchase purchase = externalOrderMapper.selectPurchase(purchaseNo);

                    /** PG사 취소처리 */
                    PgWithdrawReturn resultPgWithdrawReturn = new PgWithdrawReturn();
                    String resultMessage = "";
                    String pgSuccessResultCode = "";
                    boolean isPGSetWithdraw = false;
                    try {

                        PgSetWithdraw pgSetWithdraw = new PgSetWithdraw();
                        pgSetWithdraw.setPgKind(payment.getPgKind());
                        pgSetWithdraw.setParentMethodCd(payment.getParentMethodCd().getName());

                        logInfo.append("\n pg kind : ").append(payment.getPgKind());
                        // LGU일경우 반환타입을 BEFORE으로 그외 ALL
                        if (PgKind.LGU.equals(payment.getPgKind())) {
                            pgSetWithdraw.setWithdrawType(PgConstants.BEFORE);
                            pgSuccessResultCode = Constants.PG_RESULT_CODE_SUCCESS;
                        } else if (PgKind.KCP.equals(payment.getPgKind()) || PgKind.KICC.equals(payment.getPgKind())) {
                            pgSetWithdraw.setWithdrawType(PgConstants.ALL);
                            pgSuccessResultCode = Constants.PG_RESULT_CODE_SUCCESS;
                        } else if (PgKind.INICIS.equals(payment.getPgKind())) {
                            pgSetWithdraw.setWithdrawType(PgConstants.ALL);
                            pgSuccessResultCode = "00";
                        } else {
                            logInfo.append("\n Undefined PGKind.. ").append(payment.getPgKind());
                            pgSetWithdraw.setWithdrawType(PgConstants.ALL);
                            pgSuccessResultCode = Constants.PG_RESULT_CODE_SUCCESS;
                        }

                        pgSetWithdraw.setPgMid(payment.getPgMid());
                        pgSetWithdraw.setPgTid(payment.getPgTid());
                        pgSetWithdraw.setMid(purchase.getMid());
                        pgSetWithdraw.setPgOid(payment.getPgOid());

                        logInfo.append("\n pgSetWithdraw : ").append(pgSetWithdraw);
                        ResponseObject<PgWithdrawReturn> responseObject = resourceClientWrapper.postForResponseObject(
                            ApiType.PAYMENT.getId(), pgSetWithdraw, ApiName.PG_PAYMENT_WITHDRAW.getPath()
                            , new ParameterizedTypeReference<ResponseObject<PgWithdrawReturn>>() {}
                        );

                        resultPgWithdrawReturn = responseObject.getData();
                        resultMessage = resultPgWithdrawReturn.getReceiveMessage();

                        logInfo.append("\n resultPgWithdrawReturn code : ").append(resultPgWithdrawReturn.getReceiveCd());
                        logInfo.append("\n resultPgWithdrawReturn msg : ").append(resultMessage);

                        /** PG사별 정상 응답 코드인경우 성공 */
                        if (pgSuccessResultCode.equals(resultPgWithdrawReturn.getReceiveCd())) {
                            isPGSetWithdraw = true;
                        }

                    } catch (Exception e) {
                        resultMessage = ExceptionUtils.getMessage(e);
                        logInfo.append("\n Payment Service Error : ").append(ExceptionUtils.getStackTrace(e));
                    }

                    logInfo.append("\n isPGSetWithdraw : ").append(isPGSetWithdraw);
                    /** PG반환 성공하거나 만료배치인경우 */
                    if (isPGSetWithdraw || Constants.BATCH.equalsIgnoreCase(chgId)) {

                        /** 주문취소 상태변경 처리 */
                        cancelVBankProcess(purchaseNo, purchase, payment, paymentSeedInfo, chgId);

                        /** 주문결제프로세스(Order_Payment_Process) 결과 추가 */
                        paymentVbankManage = new PaymentVbankManage();
                        paymentVbankManage.setPurchaseNo(purchaseNo);
                        paymentVbankManage.setRegId(payment.getPgKind().getPgName());
                        paymentVbankManage.setProcessType(Constants.ORD_PAY_PROCESS_TYPE_VBANKCANCEL);
                        paymentVbankManage.setRegId(chgId);                     // 수정자 추가
                        paymentVbankManage.setResultMessage(resultMessage);     // 결과메시지

                        if (resultPgWithdrawReturn != null) {
                            // 응답코드
                            paymentVbankManage.setResultCd(resultPgWithdrawReturn.getReceiveCd());

                            /** 0000코드인경우 성공 */
                            if (pgSuccessResultCode.equals(resultPgWithdrawReturn.getReceiveCd())) {
                                // PG환원 처리 성공
                                paymentVbankManage.setProcessStatus(Constants.PAY_VBANK_PROCESS_STATUS_SUCESS);
                            } else {
                                // PG환원 처리 실패
                                paymentVbankManage.setProcessStatus(Constants.PAY_VBANK_PROCESS_STATUS_FAIL);
                            }

                            // PG반환 결과코드로.
                            paymentVbankManage.setResultCd(resultPgWithdrawReturn.getReceiveCd());
                        } else {
                            paymentVbankManage.setProcessStatus(Constants.PAY_VBANK_PROCESS_STATUS_FAIL);
                            paymentVbankManage.setResultMessage("PG환원 실패"); // 결과메시지
                        }

                        paymentVbankManageService.createPaymentVbankManage(paymentVbankManage);
                        logInfo.append("\n createPaymentVbankManage : ").append(paymentVbankManage.getProcessStatus());

                        retCode = Constants.RESULT_MSG_SUCCESS;
                    } else {
                        // 마이페이지 취소시 PG취소 정상처리 되지 않는경우 실패,
                        logInfo.append("\n isPGSetWithdraw : ").append(isPGSetWithdraw);
                        logInfo.append("\n chgId : ").append(chgId);
                        retCode = Constants.RESULT_MSG_FAIL;
                    }
                } else {
                    logInfo.append("\n payment.getParentMethodCd() : ").append(payment.getParentMethodCd());
                    logInfo.append("\n payment.getPaymentStatus() : ").append(payment.getPaymentStatus());
                    logInfo.append("\n payment status check..");
                    if (ParentMethodCd.VBANK.equals(payment.getParentMethodCd()) && PaymentStatus.F8.equals(payment.getPaymentStatus())) {
                        // 이미 결제취소된경우
                        retCode = Constants.RESULT_MSG_VBANK_STATUS_CANCEL;
                    } else if (ParentMethodCd.VBANK.equals(payment.getParentMethodCd()) && PaymentStatus.F9.equals(payment.getPaymentStatus())) {
                        // 이미 입금만료가 된경우
                        retCode = Constants.RESULT_MSG_VBANK_STATUS_EXPIRED;
                    } else {
                        // 무통장이고 입금대기 상태가 아닌경우 실패,
                        retCode = Constants.RESULT_MSG_FAIL;
                    }
                }
            } else {
                // 결제정보 조회되지 않는경우 실패,
                logInfo.append("\n selectPayment Data is null");
                retCode = Constants.RESULT_MSG_FAIL;
            }
        }

        logInfo.append("\n rtnCode : ").append(retCode);
        logInfo.append("\n cancelVBank END");
        log.info(V_BANK, logInfo.toString());

        return retCode;
    }

    /**
     * 영업일계산
     */
    public BusinessDayParam selectDelayShipDate(BusinessDayParam businessDayParam) {

        String businessDay = orderDateProcess.getOrderShipDate(businessDayParam.getFewDay(), businessDayParam.getAddDay(), businessDayParam.getHolidayYn()
            , businessDayParam.getNonDeliveryYn(), businessDayParam.getNonSettleYn(), businessDayParam.getIgnorePrevDay());

        businessDayParam.setBusinessDay(businessDay);
        return businessDayParam;
    }

    /**
     * 마이페이지 사용자 전체 카운트 정보 (할인쿠폰, 포인트, 배송중, 사용가능 지역티켓)
     */
    private UserTotalSummaryInfoDto getUserTotalSummaryInfo(long mid) {
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.set(WmpHeaderKey.MID, String.valueOf(mid));

        ResponseObject<UserTotalSummaryInfoDto> responseObject = resourceClientWrapper.postForResponseObject(
            ApiType.SHIPPING.getId(), "", ApiName.USER_TOTAL_SUMMARY_INFO.getPath(), httpHeaders
            , new ParameterizedTypeReference<ResponseObject<UserTotalSummaryInfoDto>>() {}
        );

        return responseObject.getData();
    }

    public List<CashReceiptGetDto> getCashReceiptInfo(long paymentNo) {

        List<CashReceiptGetDto> cashReceiptLgU = cashReceiptMapper.selectCashReceiptInfo(paymentNo).stream()
            .filter(c -> Constants.ISSUE_TYPE_LGU.equals(c.getCashReceiptIssueType()))
            .collect(Collectors.toList());

        List<CashReceiptGetDto> cashReceiptSettleBank = cashReceiptMapper.selectCashReceiptInfoBySettleBank(paymentNo).stream()
            .filter(c -> Constants.ISSUE_TYPE_SETTLEBANK.equals(c.getCashReceiptIssueType()))
            .collect(Collectors.toList());

        List<CashReceiptGetDto> cashReceiptInfo = new ArrayList<>();
        cashReceiptInfo.addAll(cashReceiptLgU);
        cashReceiptInfo.addAll(cashReceiptSettleBank);

        return cashReceiptInfo;
    }

    /**
     * IOS 심사관리 API
     * appType - 1: 위메프앱 심사버전 조회, 2: 히든프라이스앱 심사버전 조회
     */
    public AppExamination getAppExamination(int appType) {
        try {
            List<Parameter> param = new ArrayList<>();
            param.add(Parameter.create("appType", appType));

            String getAppExaminationUrl = ApiName.APP_EXAMINATION.getPath() + EscrowStringUtils.makeQueryString(param);
            ResponseObject<AppExamination> appExamination = resourceClientWrapper.getForResponseObject(
                ApiType.ASSIST.getId(), getAppExaminationUrl, new ParameterizedTypeReference<ResponseObject<AppExamination>>() {}
            );

            return appExamination != null ? appExamination.getData() : null;

        } catch (Exception e) {
            log.error("IOS 심사관리 조회 오류 발생 - ", e);
        }

        return null;
    }

    /**
     * 주문취소 상태변경 처리
     */
    private void cancelVBankProcess(long purchaseNo, Purchase purchase, Payment payment, PaymentSeed paymentSeedInfo, String chgId) throws Exception {

        boolean isSendMessageMail = false;
        String chgDt = DateTimeUtils.getToday(); // 수정일
        PaymentStatus paymentStatus; // 결제상태
        String buyStatus = ""; // 구매상태 (S0:가차감, S3:구매완료,  S7:무통장입금취소(고객,어드민), S8: 구매실패(무통장입금만료), S9:구매실패(PG/정합성등))

        // 만료배치로 처리될경우 만료상태로 변경
        if (Constants.BATCH.equalsIgnoreCase(chgId)) {
            paymentStatus = PaymentStatus.F9;
            buyStatus = Constants.STOCK_STATUS_S8;
            isSendMessageMail = true;   // 만료배치 자동취소시에만 문자/메일 발송
        } else {
            paymentStatus = PaymentStatus.F8;
            buyStatus = Constants.STOCK_STATUS_S7;
        }

        StringBuilder logInfo = new StringBuilder();
        logInfo.append("\n cancelVBankProcess START");
        logInfo.append("\n purchaseNo : ").append(purchaseNo);
        logInfo.append("\n paymentStatus : ").append(paymentStatus.getCodeName());
        logInfo.append("\n buyStatus : ").append(buyStatus);

        /** 1. 사용된 포인트가 존재하면 취소처리 */
        long cancelPointAmount = 0;
        if (paymentSeedInfo != null && paymentSeedInfo.getPointAmount() > 0) {

            logInfo.append("\n PointAmount : ").append(paymentSeedInfo.getPointAmount());
            WdsPointAdapter pointAdapter = new WdsPointAdapterImpl(Constants.WDS);

            CancelPointParams cancelPointParams = new CancelPointParams();
            cancelPointParams.setUserId(String.valueOf(purchase.getMid())); // mid
            cancelPointParams.setServiceTrxId(Constants.WDS + Constants.UNDERLINE + purchaseNo); // 구매번호
            cancelPointParams.setPointValue(String.valueOf(paymentSeedInfo.getPointAmount()));

            CancelPointOptions cancelPointOptions = new CancelPointOptions();
            // 포인트 취소 호출
            CancelTransactionData transactionData = pointAdapter.cancelPoint(cancelPointParams, cancelPointOptions);
            CancelPointDTO cancelPointDTO = pointAdapter.commitCancelPoint(transactionData);

            if (cancelPointDTO != null && StringUtils.isNotEmpty(cancelPointDTO.getCancelPrice())) {
                cancelPointAmount = Long.parseLong(cancelPointDTO.getCancelPrice());
            }
        }

        /** 2. 사용된 쿠폰이 존재하는지 체크 */
        vBankCouponCancel.cancel(purchase.getMid(), purchaseNo);

        /** 3 Remain Qty Update & 상품 판매수량 Api 호출 */
        boolean isUpdate = stockServiceManager.restore(StockCancelRequest.create(purchaseNo, buyStatus, chgDt));
        logInfo.append("\n stockUpdateProcess : ").append(isUpdate);

        /** 4. Payment Update */
        payment.setPaymentStatus(paymentStatus);
        payment.setChgId(chgId);
        payment.setChgDt(chgDt);
        externalOrderMapper.updatePaymentVBankCancel(payment);
        logInfo.append("\n PAYMENT update success");

        /** 5. PaymentSeed Update */
        PaymentSeed paymentSeed = new PaymentSeed();
        paymentSeed.setPaymentNo(payment.getPaymentNo());
        paymentSeed.setPaymentStatus(paymentStatus);
        paymentSeed.setChgDt(chgDt);
        paymentSeed.setChgId(chgId);

        // 포인트 취소금액이 있을경우 cancelPointAmount 취소금액 업데이트 추가.
        if (cancelPointAmount > 0) {
            paymentSeed.setCancelPointAmount(cancelPointAmount);
        }

        externalOrderMapper.updatePaymentSeedVBankCancel(paymentSeed);
        logInfo.append("\n PAYMENT_SEED update success");

        /** 6. 문자 & 메일 발송 */
        logInfo.append("\n isSendMessageMail : ").append(isSendMessageMail);
        if (isSendMessageMail) {
            try {
                messageMailService.sendMessageMail(MessageMailDto.builder()
                    .type(NotificationType.VBANK_EXPIRED)
                    .purchaseNo(purchaseNo)
                    .build());
                logInfo.append("\n isSendMessageMail is success");

            } catch (Exception e) {
                log.error("@sendMessageMail error:", e);
            }
        }

        logInfo.append("\n cancelVBankProcess END");
        log.info(V_BANK, logInfo.toString());
    }

    /**
     * 상품별 배송일자 조회
     */
    public String selectOriginShipDt(int releaseDay, int releaseTime, String holidayExceptionYn) {

        String originShipDt = orderDateProcess.selectOriginShipDt(releaseDay, releaseTime, holidayExceptionYn, DateTimeUtils.getToday());
        if (StringUtils.isNotEmpty(originShipDt)) {
            originShipDt = DateTimeUtils.parseDateStrToDateStr(originShipDt, "yyyy-MM-dd HH:mm:ss.S", DateTimeUtils.LONG_DATE_TIME);
        }

        return originShipDt;
    }

    /**
     * 결제수단 상세 혜택문구 조회.
     */
    public List<String> getPaymentAdvantageDetailInfo(String platform) {
        return paymentAdvantageSlaveMapper.selectSlavePaymentAdvantageDetailInfo(Platform.findByUserAgentType(platform));
    }

    public List<PaymentMethod> getPaymentMethodInfo() {
        List<PaymentMethod> paymentMethods = adminMapper.selectAllPaymentMethod();
        return paymentMethods != null ? paymentMethods : Collections.emptyList();
    }
}
