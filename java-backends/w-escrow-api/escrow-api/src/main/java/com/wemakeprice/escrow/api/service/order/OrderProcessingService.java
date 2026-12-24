package com.wemakeprice.escrow.api.service.order;

import static com.wemakeprice.order.LogMarker.ORDER_CREATE_STEP;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.core.exception.RealTimeStockPriceException;
import com.wemakeprice.escrow.api.service.order.production.OrderFailService;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequestAggregator;
import com.wemakeprice.escrow.api.service.user.UserInfoService;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrderReturn;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.dto.user.BlackUserInfo;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.escrow.domain.order.create.OrderCreatePostProcessor;
import com.wemakeprice.escrow.domain.order.create.OrderCreator;
import com.wemakeprice.escrow.domain.order.create.VBankDivisionPolicyService;
import com.wemakeprice.escrow.domain.order.create.validator.OrderCreateValidator;
import com.wemakeprice.escrow.support.coupon.RemoteCouponBusinessException;
import com.wemakeprice.order.user.BlackUserFilter;
import javax.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

/**
 * Created by hoons on 2017. 5. 11..
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class OrderProcessingService {

    private final OrderRequestAggregator orderRequestAggregator;
    private final OrderCreator orderCreator;
    private final OrderCreateValidator orderCreateValidator;
    private final OrderCreatePostProcessor orderCreatePostProcessor;
    private final VBankDivisionPolicyService vBankDivisionPolicyService;
    private final OrderFailService orderFailService;
    private final UserInfoService userInfoService;
    private final BlackUserFilter blackUserFilter;

    /**
     * 주문 생성 시작
     */
    public PaymentOrderReturn create(@NotNull PaymentOrder paymentOrder, long mid) throws Exception {

        /* 로그 데이터 세팅 */
        log.info(ORDER_CREATE_STEP, ">>> 주문생성 START - STEP-1000_validatePaymentOrder");

        if (paymentOrder.getCartPathSeed() == null) {
            log.info(ORDER_CREATE_STEP, "cartPathSeed is null");
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5030, EscrowApiResult.ORDER_CREATE_ERROR_5030.getMessage());
        }

        OrderRequest request = orderRequestAggregator.createForOrder(mid, paymentOrder);
        validateOrderCreate(request, paymentOrder);
        persistOrderCreate(request);
        postProcessOrderCreate(request);

        /* 주문완료에 필요한 값 세팅 */
        PaymentOrderReturn paymentOrderReturn = PaymentOrderReturn.create(paymentOrder);
        log.info(ORDER_CREATE_STEP, ">>> 주문생성 END 주문완료 전달값 : {}", paymentOrderReturn);

        return paymentOrderReturn;
    }

    /*
     * 블랙컨슈머 상태 확인
     */
    public BlackUserInfo getBlackUserInfo(long mid) {

        BlackUserInfo blackUserInfo = null;
        try {
            // 블랙컨슈머 상태 확인
            User user = userInfoService.userInfo(mid);
            if (user.getMid() > 0 && !CollectionUtils.isEmpty(user.getBlackUserInfo())) {
                log.info(">>> 블랙컨슈머 체크 - blackUserInfo=[{}]", user.getBlackUserInfo());

                // 블랙컨슈머 리스트가 있을 경우 구매제한 상태 인지 확인.
                blackUserInfo = blackUserFilter.filterPurchaseRestrict(user.getBlackUserInfo());
            }

        } catch (Exception e) {
            /* Ignored exception */
        }
        return blackUserInfo != null ? blackUserInfo : new BlackUserInfo();
    }

    private void validateOrderCreate(OrderRequest request, PaymentOrder paymentOrder) {

        try {
            orderCreateValidator.validate(request);

        } catch (InvalidRequestParameterException e) {
            // todo - 현금영수증 요청번호 누락 수정 이후 제거
            log.info("Fail validate order processing :: {}", paymentOrder, e);
            log.info(e.getMessage(), e);
            orderFailService.validationFail(paymentOrder, e);
            throw e;

        } catch (RealTimeStockPriceException e) {
            orderFailService.validationFail(paymentOrder, e);
            throw e;

        } catch (Exception e) {
            // todo - 현금영수증 요청번호 누락 수정 이후 제거
            log.info("Fail validate order processing :: {}", paymentOrder, e);
            log.error(ORDER_CREATE_STEP, "create validation fail ... ", e);
            orderFailService.validationFail(paymentOrder, e);
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5030);
        }
    }

    private void persistOrderCreate(OrderRequest request) {

        try {
            /* 무통장일경우 PG배분로직 수행 */
            vBankDivisionPolicyService.setVBankPgDivisionPolicy(request);
            orderCreator.persist(request);

        } catch (InvalidRequestParameterException | RemoteCouponBusinessException e) {
            /* 주문 실패 */
            log.info(ORDER_CREATE_STEP, "[InvalidRequestParameterException | RemoteCouponBusinessException] order create error ... ", e);
            orderFailService.orderFail(request, e);
            throw e;

        } catch (Exception e) {
            log.error(ORDER_CREATE_STEP, "Unexpected order create error ... ", e);
            orderFailService.orderFail(request, e);
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5101);
        }
    }

    private void postProcessOrderCreate(OrderRequest request) {
        try {
            orderCreatePostProcessor.process(request);
        } catch (Exception e) {
            log.error(ORDER_CREATE_STEP, ">>> fail orderCreatePostProcessor ...", e);
        }
    }
}
