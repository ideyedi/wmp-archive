package com.wemakeprice.escrow.api.service.order;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.mapper.order.PolicyMapper;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.WPayAffiliateCard;
import com.wemakeprice.escrow.api.service.slave.order.OrderPolicySlaveService;
import com.wemakeprice.escrow.common.dto.admin.MngPgDivision;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.admin.PaymentMethod;
import com.wemakeprice.escrow.common.dto.admin.PaymentPolicyApplyMethod;
import com.wemakeprice.escrow.common.dto.admin.PaymentPolicyMethodResponse;
import com.wemakeprice.escrow.common.dto.order.RtnPg;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.payment.EasyPaymentMethodCd;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.escrow.common.util.OrderUtils;
import com.wemakeprice.green.header.WmpHeaders;
import com.wemakeprice.green.util.WmpUserDeviceParserUtils;
import com.wemakeprice.green.web.client.header.UserDeviceInfo;
import com.wemakeprice.green.web.client.header.UserDeviceOsType;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.h2.util.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

/**
 * Created by hoons on 2017. 6. 15..
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class OrderPolicyService {

    private final PolicyMapper policyMapper;
    private final OrderPolicySlaveService orderPolicySlaveService;

    @Value("${channel-id.payco}")
    private Long paycoChannelId;

    /**
     * 결제정책 우선순위의 결제수단을 가져온다
     */
    public PaymentPolicyApplyMethod selectPaymentPolicyApplyMethodList(PaymentPolicyMethodResponse paymentPolicyMethodResponse) {

        // 아이폰에서 특정결제 수단이 먹지 않아야 됨으로 osType를 가져온다.
        String osType = "";
        UserDeviceInfo userDeviceInfo = WmpUserDeviceParserUtils.parse(WmpHeaders.getUserAgent());
        if (userDeviceInfo.getUserDeviceOsType() == UserDeviceOsType.IOS) {
            osType = UserDeviceOsType.IOS.toString();
        }

        String platform = paymentPolicyMethodResponse.getPlatform();
        if(StringUtils.isNullOrEmpty(paymentPolicyMethodResponse.getPlatform())) {
            platform = EscrowStringUtils.NVL(WmpHeaders.getUserAgentType().toString()).equals("PC") ? "PC" : "모바일";
        }

        // 우선순위가 높은 결제 정책을 가져옴
        // 결제 정책이 있는 경우 결제 정책에 해당되는 결제 수단을 없으면 기본결제수단을 가져온다
        PaymentPolicyApplyMethod paymentPolicyApplyMethod = orderPolicySlaveService.selectPaymentPolicyApply(paymentPolicyMethodResponse);
        if (paymentPolicyApplyMethod != null) {
            paymentPolicyApplyMethod.setOsType(osType);
            paymentPolicyApplyMethod.setExistsIos(paymentPolicyMethodResponse.getExistsIos());
            paymentPolicyApplyMethod.setExistsWonder(paymentPolicyMethodResponse.getExistsWonder());
            paymentPolicyApplyMethod.setExceptVBankYn(paymentPolicyMethodResponse.getExceptVBankYn());  // 무통장 결제수단 제외여부 설정
            paymentPolicyApplyMethod.setPlatform(platform);

            // 위메프페이 제휴카드 삭제
            List<PaymentMethod> oriPaymentMethods = orderPolicySlaveService.selectPaymentPolicyApplyMethodList(paymentPolicyApplyMethod);
            /**
             * TODO: 결제수단 노출방식 개선 이후 payments -> payment 로 교체할때 필터링 삭제
             *       운영 배포시 기존 주문서에서 위메프페이 제휴카드 비노출 처리되야해서 추가함
             */
            List<PaymentMethod> paymentMethods = oriPaymentMethods.stream()
                .filter(method -> !WPayAffiliateCard.isWPayAffiliateCard(method.getMethodCd()))
                .collect(Collectors.toList());
            paymentPolicyApplyMethod.setPaymentMethod(paymentMethods);

        } else {
            paymentPolicyMethodResponse.setOsType(osType);

            // 기본결제수단을 가져온다.(없으면 안됨)
            paymentPolicyApplyMethod = new PaymentPolicyApplyMethod();
            paymentPolicyApplyMethod.setPlatform(platform);

            // 위메프페이 제휴카드 삭제
            List<PaymentMethod> oriPaymentMethods = orderPolicySlaveService.selectPaymentMethod(paymentPolicyMethodResponse);
            /**
             * TODO: 결제수단 노출방식 개선 이후 payments -> payment 로 교체할때 필터링 삭제
             *       운영 배포시 기존 주문서에서 위메프페이 제휴카드 비노출 처리되야해서 추가함
             */
            List<PaymentMethod> paymentMethods = oriPaymentMethods.stream()
                .filter(method -> !WPayAffiliateCard.isWPayAffiliateCard(method.getMethodCd()))
                .collect(Collectors.toList());
            paymentPolicyApplyMethod.setPaymentMethod(paymentMethods);

            // 결제정책이 없는 경우 무이자 , 할부 , 포인트는 기본 사용으로 셋팅(기획에 다시 확답 받아야함)
            paymentPolicyApplyMethod.setIsComment("1"); // 결제수단 안내 사용여부
            paymentPolicyApplyMethod.setIsInstallment("1"); // 할부 사용여부
            paymentPolicyApplyMethod.setIsPoint("1"); // 포인트 사용여부
            paymentPolicyApplyMethod.setIsFreeInterest("1"); // 무이자 지원여부
        }

        return paymentPolicyApplyMethod;
    }

    /**
     * 결제정책 우선순위의 결제수단을 가져온다
     * TODO: 결제수단 노출방식 개선 이후 payments -> payment 로 교체할때 삭제
     *       운영 배포시 기존 주문서에서 위메프페이 제휴카드 비노출 처리되야해서 추가함
     */
    public PaymentPolicyApplyMethod selectPaymentPolicyApplyMethodListV2(PaymentPolicyMethodResponse paymentPolicyMethodResponse) {

        // 아이폰에서 특정결제 수단이 먹지 않아야 됨으로 osType를 가져온다.
        String osType = "";
        UserDeviceInfo userDeviceInfo = WmpUserDeviceParserUtils.parse(WmpHeaders.getUserAgent());

        if (userDeviceInfo.getUserDeviceOsType() == UserDeviceOsType.IOS) {
            osType = UserDeviceOsType.IOS.toString();
        }

        String platform = paymentPolicyMethodResponse.getPlatform();

        if (StringUtils.isNullOrEmpty(paymentPolicyMethodResponse.getPlatform())) {
            platform = EscrowStringUtils.NVL(WmpHeaders.getUserAgentType().toString()).equals("PC") ? "PC" : "모바일";
        }

        // 우선순위가 높은 결제 정책을 가져옴
        // 결제 정책이 있는 경우 결제 정책에 해당되는 결제 수단을 없으면 기본결제수단을 가져온다
        PaymentPolicyApplyMethod paymentPolicyApplyMethod = orderPolicySlaveService.selectPaymentPolicyApply(paymentPolicyMethodResponse);

        if (paymentPolicyApplyMethod != null) {
            paymentPolicyApplyMethod.setOsType(osType);
            paymentPolicyApplyMethod.setExistsIos(paymentPolicyMethodResponse.getExistsIos());
            paymentPolicyApplyMethod.setExistsWonder(paymentPolicyMethodResponse.getExistsWonder());
            paymentPolicyApplyMethod.setExceptVBankYn(paymentPolicyMethodResponse.getExceptVBankYn());  // 무통장 결제수단 제외여부 설정
            paymentPolicyApplyMethod.setPlatform(platform);
            paymentPolicyApplyMethod.setPaymentMethod(orderPolicySlaveService.selectPaymentPolicyApplyMethodList(paymentPolicyApplyMethod));

        } else {
            paymentPolicyMethodResponse.setOsType(osType);

            // 기본결제수단을 가져온다.(없으면 안됨)
            paymentPolicyApplyMethod = new PaymentPolicyApplyMethod();
            paymentPolicyApplyMethod.setPlatform(platform);
            paymentPolicyApplyMethod.setPaymentMethod(orderPolicySlaveService.selectPaymentMethod(paymentPolicyMethodResponse));
            // 결제정책이 없는 경우 무이자 , 할부 , 포인트는 기본 사용으로 셋팅(기획에 다시 확답 받아야함)
            paymentPolicyApplyMethod.setIsComment("1"); // 결제수단 안내 사용여부
            paymentPolicyApplyMethod.setIsInstallment("1"); // 할부 사용여부
            paymentPolicyApplyMethod.setIsPoint("1"); // 포인트 사용여부
            paymentPolicyApplyMethod.setIsFreeInterest("1"); // 무이자 지원여부
        }

        return paymentPolicyApplyMethod;
    }

    /**
     * IOS 제외 버전 건수
     */
    public int selectExistsIosVer(String appOsVersion) {
        return policyMapper.selectExistsIosVer(appOsVersion);
    }

    /**
     * PG분배 우선순위가 제일 높은것을 가져온다
     * <p>
     * PaymentOrder에서 결제수단 및 상품정보로 PG분배 우선순위 높은것을 조회
     */
    public RtnPg getPgDivisionPolicy(PaymentOrder paymentOrder, long mid) {

        Payment payment = paymentOrder.getPayment();
        if (payment.getParentMethodCd() == null) {
            throw InvalidRequestParameterException.create(EscrowApiResult.CART_COMMON_VALIDATION_50307);
        }

        List<Bundle> bundleList = paymentOrder.getBundleList();

        PaymentPolicyMethodResponse paymentPolicyMethodResponse = new PaymentPolicyMethodResponse();
        paymentPolicyMethodResponse.setPlatform(EscrowStringUtils.NVL(paymentOrder.getUserAgentType().toString()).equals("PC") ? "PC" : "모바일");
        paymentPolicyMethodResponse.setParentMethodCd(payment.getParentMethodCd().getName());
        paymentPolicyMethodResponse.setMethodCd(payment.getMethodCd());

        paymentPolicyMethodResponse.setProdNoList(bundleList.stream()
            .flatMap(p -> p.getOrderProdList().stream())
            .map(OrderProd::getProdNo)
            .collect(Collectors.toList()));
        paymentPolicyMethodResponse.setLcateList(bundleList.stream()
            .flatMap(p -> p.getOrderProdList().stream())
            .map(OrderProd::getLcateCd)
            .collect(Collectors.toList()));
        paymentPolicyMethodResponse.setMcateList(bundleList.stream()
            .flatMap(p -> p.getOrderProdList().stream())
            .map(OrderProd::getMcateCd)
            .collect(Collectors.toList()));
        paymentPolicyMethodResponse.setScateList(bundleList.stream()
            .flatMap(p -> p.getOrderProdList().stream())
            .map(OrderProd::getScateCd)
            .collect(Collectors.toList()));
        paymentPolicyMethodResponse.setDcateList(bundleList.stream()
            .flatMap(p -> p.getOrderProdList().stream())
            .map(OrderProd::getDcateCd)
            .collect(Collectors.toList()));

        if (paymentOrder.getAffiliateCd() != null && paymentOrder.getAffiliateCd() > 0) {
            paymentPolicyMethodResponse.setChannelId(paymentOrder.getAffiliateCd());
            log.info("getPgDivsionPolicy : affiliateCd : {}", paymentOrder.getAffiliateCd());
        }

        // 모든 결제 정책을 받아 온다
        List<String> paymentPolicyNoList = null;
        StringBuilder pgDivisionLog = new StringBuilder();

        List<PaymentPolicyApplyMethod> paymentPolicyApplyMethodList = orderPolicySlaveService.selectPaymentPolicyApplyList(paymentPolicyMethodResponse);
        if (!CollectionUtils.isEmpty(paymentPolicyApplyMethodList)) {
            paymentPolicyNoList = paymentPolicyApplyMethodList.stream()
                .map(PaymentPolicyApplyMethod::getPpolicyNo)
                .collect(Collectors.toList());

            pgDivisionLog.append("ppolicyNo : ").append(paymentPolicyNoList).append("\n");
        }
        paymentPolicyMethodResponse.setPpolicyNo(paymentPolicyNoList);

        MngPgDivision mngPgDivision = orderPolicySlaveService.selectPaymentPgDivisionPolicy(paymentPolicyMethodResponse);
        if (!ObjectUtils.isEmpty(mngPgDivision)) {
            pgDivisionLog.append("mngPgDivision : div_nm " + EscrowStringUtils.NVL(mngPgDivision.getDivNm()))
                .append(", priority : " + EscrowStringUtils.NVL(String.valueOf(mngPgDivision.getPriority())))
                .append(", mng_type : " + EscrowStringUtils.NVL(mngPgDivision.getMngType())).append("\n");
        } else {
            pgDivisionLog.append("mngPgDivision is null");
        }

        RtnPg rtnPg = setPgDivision(mngPgDivision);
        // 해당 제휴채널(1000152)일 경우 페이코 간편결제인 경우에만 사이트코드 고정 적용 (OC-1075)
        if (ObjectUtils.nullSafeEquals(paycoChannelId, paymentPolicyMethodResponse.getChannelId())) {
            if (ParentMethodCd.EASY.equals(payment.getParentMethodCd()) && EasyPaymentMethodCd.WPKO.getCode().equals(payment.getMethodCd())) {
                rtnPg.setMid("K0040");
            }
        }
        log.info(">>> selectPaymentPgDivisionPolicy PG 분배 : logText={}, \n rtnPg={}", pgDivisionLog, rtnPg);
        return rtnPg;
    }

    /**
     * Pg배분 셋팅
     */
    private RtnPg setPgDivision(MngPgDivision mngPgDivision) {

        /* 각각의 Pg 배분율을 DTO에 담는다 */
        // LGU+
        RtnPg lgu = new RtnPg(EscrowStringUtils.NVL(mngPgDivision.getLguMid()), mngPgDivision.getLguRate(), "LGU");
        // INICIS
        RtnPg inicis = new RtnPg(EscrowStringUtils.NVL(mngPgDivision.getInicisMid()), mngPgDivision.getInicisRate(), "INICIS");
        // KCP
        RtnPg kcp = new RtnPg(EscrowStringUtils.NVL(mngPgDivision.getKcpMid()), mngPgDivision.getKcpRate(), "KCP");
        // KICC
        RtnPg kicc = new RtnPg(EscrowStringUtils.NVL(mngPgDivision.getKiccMid()), mngPgDivision.getKiccRate(), "KICC");
        // WONDER
        RtnPg wonder = new RtnPg(EscrowStringUtils.NVL(mngPgDivision.getWonderMid()), mngPgDivision.getWonderRate(), "WONDER");

        // 분배율이 100% 인경우는 해당 pg사로 셋팅
        if (wonder.getRate() == 100 || "WDPY".equals(mngPgDivision.getMethodCd())) {
            return wonder;
        }
        if (lgu.getRate() == 100) {
            return lgu;
        }
        if (inicis.getRate() == 100) {
            return inicis;
        }
        if (kcp.getRate() == 100) {
            return kcp;
        }
        if (kicc.getRate() == 100) {
            return kicc;
        }

        /* 원더페이 결제수단의 경우, 원더페이에서 100% 인증/승인 하므로 아래 배분로직에 추가 안함. */
        // 랜덤함수에 돌리기 위해서 Map에 다시 한번 담아준다(리턴될 map)
        Map<String, RtnPg> rtnPgMap = new HashMap<>();
        rtnPgMap.put(mngPgDivision.getLguMid(), lgu);
        rtnPgMap.put(mngPgDivision.getInicisMid(), inicis);
        rtnPgMap.put(mngPgDivision.getKcpMid(), kcp);
        rtnPgMap.put(mngPgDivision.getKiccMid(), kicc);

        //가중치별 확률 계산을 위해 map구성
        Map<String, Double> pgRandom = new HashMap<>();
        pgRandom.put(mngPgDivision.getLguMid(), lgu.getRate());
        pgRandom.put(mngPgDivision.getInicisMid(), inicis.getRate());
        pgRandom.put(mngPgDivision.getKcpMid(), kcp.getRate());
        pgRandom.put(mngPgDivision.getKiccMid(), kicc.getRate());

        return rtnPgMap.get(OrderUtils.getWeightedRandom(pgRandom, new Random()));
    }
}
