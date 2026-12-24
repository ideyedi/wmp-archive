package com.wemakeprice.escrow.domain.order.create.validator;

import static com.wemakeprice.escrow.common.model.Delimiter.UNDERLINE;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.prod.Basic;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.model.YesNoType;
import com.wemakeprice.escrow.support.coupon.CouponAdaptor;
import com.wemakeprice.escrow.support.coupon.RemoteBenefitProd;
import com.wemakeprice.escrow.support.coupon.RemoteBenefitRequest;
import com.wemakeprice.escrow.support.coupon.RemoteBenefitValidRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class ShipFeeDiscountValidator {

    private final CouponAdaptor couponAdaptor;

    /**
     * 배송비 즉시할인 유효성 검사
     */
    public void validate(OrderRequest orderRequest) {
        List<Bundle> bundleList = orderRequest.getBundleList();
        for (Bundle bundle : bundleList) {
            /* 배송비 즉시할인 유효성 검증 */
            if (bundle.getShipPolicyNo().contains(UNDERLINE.text())) {
                String shipPolicyNo = bundle.getShipPolicyNo();
                int shipDiscountNo = Integer.parseInt(shipPolicyNo.substring(shipPolicyNo.indexOf(UNDERLINE.text()) + 1));
                List<Long> bundleProdNo = bundle.getOrderProdList().stream()
                    .map(OrderProd::getProdNo)
                    .collect(Collectors.toList());

                this.validationShipFee(orderRequest, shipDiscountNo, bundleProdNo);
            }
        }
    }

    /**
     * 배송비 즉시할인 유효성 체크
     */
    private void validationShipFee(OrderRequest orderRequest, int shipDiscountNo, List<Long> prodNoList) {

        RemoteBenefitRequest benefitRequest = new RemoteBenefitRequest();
        benefitRequest.setDiscountNo(shipDiscountNo);

        List<RemoteBenefitProd> benefitProds = new ArrayList<>();
        List<RemoteBenefitRequest> benefitRequests = new ArrayList<>();
        for (long prodNo : prodNoList) {
            Prod prod = orderRequest.getProduct(prodNo);
            Basic basic = prod.getBasic();

            benefitProds.add(RemoteBenefitProd.create(prodNo, basic.getLcateCd(), basic.getMcateCd(), basic.getScateCd(), basic.getDcateCd()));
            benefitRequest.setBenefitForOrderByProdSetDtoList(benefitProds);

            benefitRequests.add(benefitRequest);
        }

        RemoteBenefitValidRequest validRequest = new RemoteBenefitValidRequest();
        validRequest.setMid(orderRequest.getMid());
        validRequest.setChannelId(orderRequest.getAffiliateCd());
        validRequest.setAgentType(orderRequest.getUserAgentType());
        validRequest.setValidDtYn(YesNoType.YES.stringValue());
        validRequest.setBenefitForOrderSetDtoList(benefitRequests);

        Map<Integer, String> rtnDiscountMap = couponAdaptor.validProdDiscount(validRequest);

        String rtnIsDiscount = rtnDiscountMap.get(0);
        if (!YesNoType.isYes(rtnIsDiscount)) {
            log.info(" - 검증실패  배송비즉시할인번호:{}, 검증결과값:{}", shipDiscountNo, rtnIsDiscount);
            throw new InvalidRequestParameterException(EscrowApiResult.NOT_COUPON_USE, EscrowApiResult.NOT_COUPON_USE.getMessage());
        }
    }
}
