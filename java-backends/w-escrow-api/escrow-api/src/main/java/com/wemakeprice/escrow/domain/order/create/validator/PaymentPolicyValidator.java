package com.wemakeprice.escrow.domain.order.create.validator;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.OrderPolicyService;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.api.service.slave.order.OrderPolicySlaveService;
import com.wemakeprice.escrow.common.dto.admin.*;
import com.wemakeprice.escrow.common.dto.common.AffiliateId;
import com.wemakeprice.escrow.common.dto.common.PaymentAttr;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.payment.GlobalCard;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.PaymentPolicy;
import com.wemakeprice.escrow.common.dto.payment.PaymentPolicyType;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.green.web.client.header.UserAgentType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static com.wemakeprice.escrow.common.Constants.N;
import static com.wemakeprice.escrow.common.Constants.PAYMENT_POLICY_PLATFORM_MOBILE;
import static com.wemakeprice.escrow.common.Constants.PAYMENT_POLICY_PLATFORM_PC;
import static com.wemakeprice.escrow.common.Constants.PROFILES_PROD;
import static com.wemakeprice.escrow.common.Constants.Y;

@Component
@Slf4j
public class PaymentPolicyValidator {
    @Value("${spring.profiles.active}")
    private String activeProfile; // PG정보 변조 구별하기 위해 필요

    @Autowired
    private OrderPolicyService orderPolicyService;

    @Autowired
    private OrderPolicySlaveService orderPolicySlaveService;


    /**
     * 결제정책에 맞는 결제수단이 사용되는지 검증
     */
    public void validate(OrderRequest orderRequest) throws Exception {
        PaymentPolicy paymentPolicy = this.orderPaymentSetting(orderRequest);
        Payment payment = orderRequest.getPayment();

        //해외카드의 경우 pg사 이니시스만 가능 하기 때문에 검증을 하지 않는다. 결제수단 해외카드 추가시 GlobalCard 클래스에 상세결제수단 코드 추가 필요.
        boolean isGlobalCard = GlobalCard.findByCode(payment.getMethodCd());
        if (!isGlobalCard) {
            // 운영일경우에 PG배분율 검증
            if (PROFILES_PROD.equals(activeProfile)) {
                this.validatePossiblePg(orderRequest.getPaymentOrder(), paymentPolicy);
            }
        }

        //결제정책에서 포인트 사용금지
        if (paymentPolicy.getIsPoint().equals("0")) {
            if (orderRequest.getPaymentSeed().getPointAmount() > 0) {
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5098, EscrowApiResult.ORDER_CREATE_ERROR_5098.getMessage());
            }
        }

        //할부개월수 제한 (카드일경우만 할부개월수 체크)
        if (payment.getParentMethodCd().equals(ParentMethodCd.CARD)) {
            if (paymentPolicy.getIsInstallment().equals("0")) {
                if (orderRequest.getPayment().getCardQuota() > 1) {
                    throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5099, EscrowApiResult.ORDER_CREATE_ERROR_5099.getMessage());
                }
            }
        }

        //무이자지원여부 체크 (결제수단 카드 && 무이자지원여부 0 && 결제정보 무이자)
        if (payment.getParentMethodCd().equals(ParentMethodCd.CARD)) {
            if (paymentPolicy.getIsFreeInterest().equals("0")) {
                if (payment.getCardInterestYn().equals(N)) {
                    throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5120, EscrowApiResult.ORDER_CREATE_ERROR_5120.getMessage());
                }
            }
        }
        //상세결제수단코드 확인
        List<PaymentMethod> paymentMethodList = paymentPolicy.getPaymentMethodList();
        boolean paymentPolicyFlag = true;

        for (PaymentMethod each : paymentMethodList) {
            if (!paymentPolicyFlag) {
                break;
            }
            if (payment.getParentMethodCd().equals(ParentMethodCd.FREE)) {
                paymentPolicyFlag = false;
                break;
            }

            switch (each.getParentMethodCd()) {
                case "CARD":
                case "VBANK":
                case "PHONE":
                case "EASY":
                    if (each.getMethodCd().equals(payment.getMethodCd())) {
                        paymentPolicyFlag = false;
                    }
                    break;
                case "RBANK":
                    if (each.getParentMethodCd().equals(payment.getParentMethodCd().getName())) {
                        paymentPolicyFlag = false;
                    }
                    break;
            }
        }

        //결제정책이 없을경우 Exception발생
        if (paymentPolicyFlag) {
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5100, EscrowApiResult.ORDER_CREATE_ERROR_5100.getMessage());
        }

        // 결제정책 구분에 따른 주문정보 확인 - (비배송상품 + 결제정책 구분이 상품권)
        if (PaymentPolicyType.GIFT_CARD.getCode().equals(paymentPolicy.getPpolicyType())
            && (orderRequest.getPurchaseProdType().isContainTicket() || orderRequest.getPurchaseProdType().isContainLocalProd())) {
            checkShippingAddress(orderRequest.getPaymentOrder());
        }

        // PG사 검증
        this.checkPgKind(payment);
    }

    public void checkPgKind(Payment payment) {
        // 위메프페이 PG사(WONDER) 검증
        if(EasyMethodCd.위메프페이.getViewName().equals(payment.getMethodCd()) && !PgKind.WONDER.equals(payment.getPgKind())) {
            log.warn("[ORDER_CREATE_ERROR_5216] - 위메프페이 PG사 에러  pgKind:{}", payment.getPgKind());
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5216, EscrowApiResult.ORDER_CREATE_ERROR_5216.getMessage());
        }
    }

    /**
     * 배송지 정보와 주문자 정보 일치 여부 확인
     */
    public void checkShippingAddress(PaymentOrder paymentOrder) {
        if (!Objects.equals(paymentOrder.getShippingAddress().getPhone(), paymentOrder.getUser().getMobile().replaceAll("-", ""))
            || !Objects.equals(paymentOrder.getShippingAddress().getReceiverName(), paymentOrder.getUser().getUserName())) {
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5130, EscrowApiResult.ORDER_CREATE_ERROR_5130.getMessage());
        }
    }

    /**
     * 주문서 결제정책 정보 조회
     */
    private PaymentPolicy orderPaymentSetting(OrderRequest orderRequest) throws Exception {

        PaymentPolicyMethodResponse paymentPolicyMethodResponse;
        PaymentPolicy paymentPolicy = new PaymentPolicy();
        //장바구니에서 넘어온 상품 , 카테고리를 담는다
        paymentPolicyMethodResponse = setPaymentPolicy(orderRequest);
        paymentPolicyMethodResponse.setChannelId(orderRequest.getAffiliateCd());

        // NPU/RPU 전용상품 포함된경우 무통장결제수단 제외설정
        if (orderRequest.isContainNpuRpuProduct()) {
            paymentPolicyMethodResponse.setExceptVBankYn(Y);
        }

        //우선 순위가 높은 결제 정책을 1개 가져온다
        PaymentPolicyApplyMethod paymentPolicyApplyMethod = orderPolicyService.selectPaymentPolicyApplyMethodList(paymentPolicyMethodResponse);

        if (EscrowStringUtils.isNotEmpty(paymentPolicyApplyMethod.getPpolicyNo())) {
            paymentPolicyMethodResponse.setPpolicyNo(new ArrayList(Arrays.asList(paymentPolicyApplyMethod.getPpolicyNo())));
        }
        paymentPolicyMethodResponse.setParentMethodCd(orderRequest.getPayment().getParentMethodCd().getName());
        paymentPolicyMethodResponse.setMethodCd(orderRequest.getPayment().getMethodCd());
        MngPgDivision mngPgDivision = orderPolicySlaveService.selectPaymentPgDivisionPolicy(paymentPolicyMethodResponse);

        // TODO: List<CardFreeInterest> cartFreeInterest = cardFreeInterestService.selectCardFreeInterest("", WmpHeaders.getUserAgentType()); -- 전체 무이자 카드리스트를 가져온다 / 검증시 필요

        //포인트사용가능
        paymentPolicy.setIsPoint(paymentPolicyApplyMethod.getIsPoint());
        //할부사용가능
        paymentPolicy.setIsInstallment(paymentPolicyApplyMethod.getIsInstallment());
        //무이자지원여부
        paymentPolicy.setIsFreeInterest(paymentPolicyApplyMethod.getIsFreeInterest());
        //우선순위정책 세팅
        paymentPolicy.setPaymentMethodList(paymentPolicyApplyMethod.getPaymentMethod());
        //PG배분율 세팅
        paymentPolicy.setMngPgDivision(mngPgDivision);
        //결제정책 구분
        paymentPolicy.setPpolicyType(paymentPolicyApplyMethod.getPpolicyType());

        return paymentPolicy;

    }

    /**
     * 결제정책 리스트를 담기 위해 카테고리를 구성한다
     *
     * @return
     */
    private PaymentPolicyMethodResponse setPaymentPolicy(OrderRequest orderRequest) {

        PaymentPolicyMethodResponse paymentPolicyMethodResponse = new PaymentPolicyMethodResponse();

        List<Long> prodNoList = new ArrayList<>();
        List<Integer> lCateList = new ArrayList<>();
        List<Integer> mCateList = new ArrayList<>();
        List<Integer> sCateList = new ArrayList<>();
        List<Integer> dCateList = new ArrayList<>();

        for (Bundle bundle : orderRequest.getBundleList()) {
            for (OrderProd orderProd : bundle.getOrderProdList()) {
                Prod prod = orderRequest.getProduct(orderProd.getProdNo());
                prodNoList.add(prod.getBasic().getProdNo());
                lCateList.add(prod.getBasic().getLcateCd());
                mCateList.add(prod.getBasic().getMcateCd());
                sCateList.add(prod.getBasic().getScateCd());
                dCateList.add(prod.getBasic().getDcateCd());
            }
        }

        paymentPolicyMethodResponse.setProdNoList(prodNoList);
        paymentPolicyMethodResponse.setLcateList(lCateList);
        paymentPolicyMethodResponse.setMcateList(mCateList);
        paymentPolicyMethodResponse.setScateList(sCateList);
        paymentPolicyMethodResponse.setDcateList(dCateList);
        paymentPolicyMethodResponse.setPlatform(orderRequest.getUserAgentType() == UserAgentType.PC ? PAYMENT_POLICY_PLATFORM_PC : PAYMENT_POLICY_PLATFORM_MOBILE);

        log.info("[ORDER_VALIDATION_LOGIC] 주문생성 결제정책 조회 - paymentPolicyMethodResponse - {}", paymentPolicyMethodResponse);

        return paymentPolicyMethodResponse;
    }

    /**
     * 결제수단 카드 일때 pg사 배분율에 맞는지 검증
     *
     * @param paymentOrder
     * @param paymentPolicy
     * @throws Exception
     */
    private void validatePossiblePg(PaymentOrder paymentOrder, PaymentPolicy paymentPolicy) {
        if (AffiliateId.WMP0000008.getId().equals(paymentOrder.getPayment().getPgMid()) || PaymentAttr.CHARGE_DISCOUNT.name().equals(paymentOrder.getPayment().getAttr())) {
            return;
        }

        Payment payment = paymentOrder.getPayment();
        MngPgDivision mngPgDivision = paymentPolicy.getMngPgDivision();

        if (ParentMethodCd.CARD == paymentOrder.getPayment().getParentMethodCd()) {
            if (EscrowStringUtils.isEmpty(mngPgDivision)) {
                log.warn("[ORDER_CREATE_ERROR_5216] - mngPgDivision is null!");
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5216, EscrowApiResult.ORDER_CREATE_ERROR_5216.getMessage());
            }

            if (PgKind.LGU == payment.getPgKind()) {
                if (mngPgDivision.getLguRate() <= 0 || !payment.getPgMid().equals(mngPgDivision.getLguMid())) {

                    log.warn("[ORDER_CREATE_ERROR_5216] - PG사 정보 변조 [mngPpolicyNo:{}, chgDt:{}, 주문서 pgMid:{}, 주문서 pgKind:{}, mngMid:{}, mngPgKind:LGU, mngRate:{}]",
                            mngPgDivision.getPpolicyNo(),mngPgDivision.getChgDt(), payment.getPgMid(), payment.getPgKind(),
                            mngPgDivision.getLguMid(), mngPgDivision.getLguRate());
                    throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5216, EscrowApiResult.ORDER_CREATE_ERROR_5216.getMessage());
                }
            } else if (PgKind.KCP == payment.getPgKind()) {
                if (mngPgDivision.getKcpRate() <= 0 || !payment.getPgMid().equals(mngPgDivision.getKcpMid())) {
                    log.warn("[ORDER_CREATE_ERROR_5216] - PG사 정보 변조 [mngPpolicyNo:{}, chgDt:{}, 주문서 pgMid:{}, 주문서 pgKind:{}, mngMid:{}, mngPgKind:KCP, mngRate:{}]",
                            mngPgDivision.getPpolicyNo(), mngPgDivision.getChgDt(), payment.getPgMid(), payment.getPgKind(), mngPgDivision.getKcpMid(), mngPgDivision.getKcpRate());
                    throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5216, EscrowApiResult.ORDER_CREATE_ERROR_5216.getMessage());
                }
            } else if (PgKind.INICIS == payment.getPgKind()) {
                if (mngPgDivision.getInicisRate() <= 0 || !payment.getPgMid().equals(mngPgDivision.getInicisMid())) {
                    log.warn("[ORDER_CREATE_ERROR_5216] - PG사 정보 변조 [mngPpolicyNo:{}, chgDt:{}, 주문서 pgMid:{}, 주문서 pgKind:{}, mngMid:{}, mngPgKind:INICIS, mngRate:{}]",
                            mngPgDivision.getPpolicyNo(), mngPgDivision.getChgDt(), payment.getPgMid(), payment.getPgKind(), mngPgDivision.getInicisMid(), mngPgDivision.getInicisRate());
                    throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5216, EscrowApiResult.ORDER_CREATE_ERROR_5216.getMessage());
                }
            } else if (PgKind.KICC == payment.getPgKind()) {
                if (mngPgDivision.getKiccRate() <= 0 || !payment.getPgMid().equals(mngPgDivision.getKiccMid())) {
                    log.warn("[ORDER_CREATE_ERROR_5216] - PG사 정보 변조 [mngPpolicyNo:{}, chgDt:{}, 주문서 pgMid:{}, 주문서 pgKind:{}, mngMid:{}, mngPgKind:INICIS, mngRate:{}]",
                            mngPgDivision.getPpolicyNo(), mngPgDivision.getChgDt(), payment.getPgMid(), payment.getPgKind(), mngPgDivision.getKiccMid(), mngPgDivision.getKiccRate());
                    throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5216, EscrowApiResult.ORDER_CREATE_ERROR_5216.getMessage());
                }
            } else if (PgKind.WONDER == payment.getPgKind()) {
                if (mngPgDivision.getWonderRate() <= 0 || !payment.getPgMid().equals(mngPgDivision.getWonderMid())) {
                    log.warn("[ORDER_CREATE_ERROR_5216] - PG사 정보 변조 [mngPpolicyNo:{}, chgDt:{}, 주문서 pgMid:{}, 주문서 pgKind:{}, mngMid:{}, mngPgKind:WONDER, mngRate:{}]",
                            mngPgDivision.getPpolicyNo(), mngPgDivision.getChgDt(), payment.getPgMid(), payment.getPgKind(), mngPgDivision.getWonderMid(), mngPgDivision.getWonderRate());
                    throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5216, EscrowApiResult.ORDER_CREATE_ERROR_5216.getMessage());
                }
            } else {
                log.warn("[ORDER_CREATE_ERROR_5216] - PG사 정보 변조(미존재 PG사) 주문서 pgKind:{}", payment.getPgKind());
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5216, EscrowApiResult.ORDER_CREATE_ERROR_5216.getMessage());
            }
        }
    }
}
