package com.wemakeprice.escrow.domain.order.create;

import static com.wemakeprice.order.LogMarker.ORDER_CREATE_STEP;

import com.wemakeprice.escrow.api.mapper.order.MqMapper;
import com.wemakeprice.escrow.api.service.analytics.AnalyticsMktService;
import com.wemakeprice.escrow.api.service.friendrecommend.FriendRecommendService;
import com.wemakeprice.escrow.api.service.notification.MessageMailDto;
import com.wemakeprice.escrow.api.service.notification.MessageMailService;
import com.wemakeprice.escrow.api.service.order.production.OrderMembershipLogic;
import com.wemakeprice.escrow.api.service.stock.StockServiceManager;
import com.wemakeprice.escrow.api.service.ticket.TicketServiceManager;
import com.wemakeprice.escrow.api.service.user.UserInfoService;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.notification.NotificationType;
import com.wemakeprice.escrow.common.dto.order.OrderMemberExtInfo;
import com.wemakeprice.escrow.common.dto.order.mq.WmpMqDataInfo;
import com.wemakeprice.escrow.common.dto.payment.MemberCashReceipt;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.PaymentStatus;
import com.wemakeprice.escrow.common.dto.payment.RecentlyMemberMethod;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.ship.ShippingAddress;
import com.wemakeprice.escrow.common.dto.user.UserAddressUpdateParam;
import com.wemakeprice.escrow.common.dto.user.UserStatus;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.escrow.support.coupon.CouponAdaptor;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.CashReceiptUsage;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Slf4j
@RequiredArgsConstructor
@Component
public class OrderCreatePostProcessDelegator {

    private final MqMapper mqMapper;
    private final CouponAdaptor couponAdaptor;
    private final OrderMembershipLogic orderMembershipLogic;
    private final StockServiceManager stockServiceManager;
    private final TicketServiceManager ticketServiceManager;
    private final MessageMailService messageMailService;
    private final UserInfoService userInfoService;
    private final AnalyticsMktService analyticsMktService;
    private final FriendRecommendService friendRecommendService;

    /**
     * 주문생성 완료 후처리 진행
     * 1. 재고 사용 처리
     * 2. VIP 실시간 승급
     * 3. 최근 결제수단 저장
     * 4. 기본배송지 등록
     * 5. 장바구니 중간 테이블 Update
     * 6. 첫 구매 쿠폰 발급을 위한 구매 일시 저장
     * 7. 문자/메일 발송
     * 8. 쿠키오븐 적립
     * 9. 티켓 발급 정보 전송
     * 10. 친구추천 구매 내역 저장
     */
    public void process(WmpMqDataInfo mqDataInfo) throws UnsupportedEncodingException {
        // MQ 데이터가 없거나 정상 결제(F2, F3)가 아닌 경우
        if (mqDataInfo == null || !mqDataInfo.isApproval()) {
            return;
        }
        log.info(ORDER_CREATE_STEP, "mqDataInfo - {}", mqDataInfo);
        log.info(ORDER_CREATE_STEP, "[ORDER_CREATE] orderCompleteAfterProcess");

        long startTime = System.nanoTime();

        long mid = mqDataInfo.getDbMid();
        PaymentOrder paymentOrder = getPaymentOrder(mqDataInfo);

        // 재고 사용 처리
        stockServiceManager.use(paymentOrder);

        // VIP 실시간 승급
        orderMembershipLogic.promoteToVipIfAchievement(paymentOrder, mqDataInfo.getInnerGrade(), mid);

        /* 회원 주문 후 처리(기본배송지 등록, 최근결제수단 저장, 현금영수증 저장) */
        this.memberAfterProcess(paymentOrder, mid);

        // 장바구니 중간 테이블 Update(주문완료)
        this.updateCartPathSeed(paymentOrder.getCartPathSeed().getCartPathNo(), paymentOrder.getPayment().getComment());

        // 첫 구매 쿠폰 발급을 위한 구매 일시 저장
        this.saveCouponFirstIssued(paymentOrder, mid);

        // 문자 & 메일 발송
        this.sendMessageMail(paymentOrder, URLDecoder.decode(mqDataInfo.getEmail(), "UTF-8"));

        // 쿠키오븐 적립
        analyticsMktService.cookieOven(paymentOrder);

        // 티켓 발급 API 연동
        this.orderCreateTicketIssue(paymentOrder, mqDataInfo.getProdMap());

        // 친구추천 구매내역 저장 (전액 포인트 결제 제외)
        friendRecommendService.saveFriendRecommendOrder(paymentOrder);

        long elapsedTime = System.nanoTime() - startTime;
        try {
            log.info(ORDER_CREATE_STEP, "[ORDER_CREATE] orderCompleteAfterProcess complete. purchaseNo:{}, Elapsed time:{}ms",
                    mqDataInfo.getPurchase().getPurchaseNo(), (elapsedTime / 1000000));
        } catch (Exception e) {
            /* ignore */
        }
    }

    /*
     * paymentOrder 객체 반환
     */
    private PaymentOrder getPaymentOrder(WmpMqDataInfo mqDataInfo) {

        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setPgReturn(mqDataInfo.getPgReturn());
        paymentOrder.setPurchase(mqDataInfo.getPurchase());
        paymentOrder.setJoinNonuserParam(mqDataInfo.getJoinNonuserParam());
        paymentOrder.setShippingAddress(mqDataInfo.getShippingAddress());
        paymentOrder.setPayment(mqDataInfo.getPayment());
        paymentOrder.setCartPathSeed(mqDataInfo.getCartPathSeed());
        paymentOrder.setBundleList(mqDataInfo.getBundles());
        paymentOrder.setRecentlyMemberMethod(mqDataInfo.getRecentlyMemberMethod());
        paymentOrder.setPaymentSeed(mqDataInfo.getPaymentSeed());
        paymentOrder.setMemberCashReceipt(mqDataInfo.getMemberCashReceipt());
        paymentOrder.setOrderDiscountCart(mqDataInfo.getOrderDiscountCart());
        paymentOrder.setAffiliateCd(mqDataInfo.getAffiliateCd());
        paymentOrder.setAffiliateExtraInfo(mqDataInfo.getAffiliateExtraInfo());
        paymentOrder.setGift(mqDataInfo.getGift());

        return paymentOrder;
    }

    /*
     * 회원 주문 완료 후 프로세스
     */
    private void memberAfterProcess(PaymentOrder paymentOrder, long mid) {

        // 회원일 경우에만 해당 로직 수행
        if (!UserStatus.USER.getCode().equals(paymentOrder.getJoinNonuserParam().getUserStatus())) {
            return;
        }

        // 1.최근 결제수단 저장
        this.recentlyMethod(paymentOrder.getRecentlyMemberMethod(), mid);

        // 2.기본 배송지 등록
        this.commonUserAddress(paymentOrder.getShippingAddress(), mid);

        // 3.현금영수증 정보 저장
        this.createMemberCashReceipt(paymentOrder.getMemberCashReceipt(), paymentOrder.getPayment(), mid);

        // 4. 최근 배송요청사항 저장
        this.createRecentShipInfo(paymentOrder.getShippingAddress(), mid);
    }

    /*
     * 주문대상 테이블에 주문 정상여부 및 완료 정보 Update
     */
    private void updateCartPathSeed(long cartPathNo, String comment) {
        try {
            mqMapper.updateCartPathSeedOrderYn(cartPathNo, comment);
        } catch (Exception e) {
            log.warn("fail updateCartPathSeed ... ", e);
        }
    }

    /*
     * 결제 완료인 경우 첫 구매 쿠폰 발급을 위한 구매 일시 저장
     */
    private void saveCouponFirstIssued(PaymentOrder paymentOrder, long mid) {
        try {
            if (PaymentStatus.F3 == paymentOrder.getPaymentStatus()) {
                log.info(ORDER_CREATE_STEP, "첫 구매 쿠폰 발급을 위한 구매 일시 저장 - mid: {}, OrderDt: {}", mid, paymentOrder.getPurchase().getOrderDt());
                couponAdaptor.firstIssued(mid, paymentOrder.getPurchase().getOrderDt());
            }
        } catch (Exception e) {
            log.info(e.getMessage(), e);
        }
    }

    /*
     * 문자 & 메일 발송
     */
    private void sendMessageMail(PaymentOrder paymentOrder, String email) {
        try {
            messageMailService.sendMessageMail(MessageMailDto.builder()
                .type(NotificationType.ORDER)
                .purchaseNo(paymentOrder.getPurchase().getPurchaseNo())
                .paymentOrder(paymentOrder)
                .mailTo(email)
                .build());

        } catch (Exception e) {
            log.warn("sendMessageMail error ... ", e);
        }
    }

    /*
     * 최근 결제수단 저장
     */
    private void recentlyMethod(RecentlyMemberMethod recentlyMemberMethod, long mid) {
        try {
            if ("Y".equals(recentlyMemberMethod.getRecentlyStatus())) {
                recentlyMemberMethod.setMid(mid);
                recentlyMemberMethod.setRegDt(DateTimeUtils.getToday());
                recentlyMemberMethod.setChgDt(DateTimeUtils.getToday());
                mqMapper.createRecentlyMemberMethod(recentlyMemberMethod);
            }

        } catch (Exception e) {
            log.warn("[memberAfterProcess] fail save recentlyMethod ...", e);
        }
    }

    /*
     * 기본 배송지 등록 요청
     */
    private void commonUserAddress(ShippingAddress shippingAddress, long mid) {
        try {
            if ("Y".equals(shippingAddress.getBaseAddrRegYn())) {
                UserAddressUpdateParam userAddressUpdateParam = convertUserAddressUpdateParam(shippingAddress);
                userInfoService.commonUserAddress(userAddressUpdateParam, mid);
            }

        } catch (Exception e) {
            log.warn("[memberAfterProcess] fail save commonUserAddress ...", e);
        }
    }

    /*
     * 기본배송지 등록 param Setting
     */
    UserAddressUpdateParam convertUserAddressUpdateParam(ShippingAddress shippingAddress) {
        UserAddressUpdateParam userAddressUpdateParam = new UserAddressUpdateParam();

        userAddressUpdateParam.setAddr1(shippingAddress.getAddr1());
        userAddressUpdateParam.setAddr2(shippingAddress.getAddr2());
        userAddressUpdateParam.setRoadNmAddr1(shippingAddress.getRoadAddr1());
        userAddressUpdateParam.setRoadNmAddr2(shippingAddress.getRoadAddr2());
        userAddressUpdateParam.setZipcode(shippingAddress.getZipcode());
        userAddressUpdateParam.setReceiverName(shippingAddress.getReceiverName());
        userAddressUpdateParam.setAlias(shippingAddress.getAlias());
        userAddressUpdateParam.setShipMobileNo(EscrowStringUtils.phoneNumberHyphenAdd(shippingAddress.getPhone(), "N"));

        return userAddressUpdateParam;
    }

    /*
     * 현금영수증 정보 저장.
     */
    private void createMemberCashReceipt(MemberCashReceipt memberCashReceipt, Payment payment, long mid) {
        try {
            // 현금영수증 정보 저장여부 체크 된 경우 payment 에 있는 정보를 현금영수증 정보에 저장한다.
            CashReceiptUsage cashReceiptUsage = CashReceiptUsage.from(payment.getCashReceiptUsage());
            if (CashReceiptUsage.NO.equals(cashReceiptUsage) || !"Y".equals(memberCashReceipt.getCashReceiptStatus())) {
                return;
            }

            memberCashReceipt.setMid(mid);
            memberCashReceipt.setCashReceiptUsage(payment.getCashReceiptUsage());
            memberCashReceipt.setCashReceiptType(payment.getCashReceiptType());
            memberCashReceipt.setCashReceiptNo(payment.getCashReceiptNo());
            mqMapper.createMemberCashReceipt(memberCashReceipt);

        } catch (Exception e) {
            log.warn("[memberAfterProcess] fail save memberCashReceipt ... ", e);
        }
    }

    /*
     * 최근 배송요청사항 저장
     */
    private void createRecentShipInfo(ShippingAddress shippingAddress, long mid) {
        try {
            String messageCd = shippingAddress.getMessageCd();
            String doorAccess = shippingAddress.getDoorAccess();

            // 기본 배송코드인 none(api에서 "" 으로 수신)을 제외한 코드 값 저장 | 새벽 배송인 경우 코드 저장(아닌 경우 null)
            if (StringUtils.isEmpty(messageCd) && StringUtils.isEmpty(doorAccess)) {
                return;
            }

            // 배송메세지를 직접 입력한 경우에만 메세지 저장
            String metaField2 = Constants.DIRECT_SHIP_MESSAGE_CD.equals(messageCd) ? shippingAddress.getMessage() : "";

            OrderMemberExtInfo orderMemberExtInfo = new OrderMemberExtInfo();
            orderMemberExtInfo.setMid(mid);
            orderMemberExtInfo.setMetaField1(messageCd);
            orderMemberExtInfo.setMetaField2(metaField2);
            orderMemberExtInfo.setMetaField3(doorAccess); // 새벽배송 출입방법코드 저장
            mqMapper.createOrderMemberExtInfo(orderMemberExtInfo);

        } catch (Exception e) {
            log.error("[memberAfterProcess] recentShipMessage ... ", e);
        }
    }

    /**
     * 주문생성 완료 후 티켓 발급 API 연동
     */
    private void orderCreateTicketIssue(PaymentOrder paymentOrder, Map<Long, Prod> prodMap) {
        boolean isNotTicketProd = !paymentOrder.hasTicketOrLocalProduct();
        boolean isVBank = paymentOrder.getPayment().getParentMethodCd() == ParentMethodCd.VBANK;

        // 티켓 상품이 아닌경우 || 무통장입금인 경우
        if (isNotTicketProd || isVBank) {
            return;
        }

        // 티켓 발급 API 연동
        ticketServiceManager.issue(paymentOrder, prodMap);
    }
}
