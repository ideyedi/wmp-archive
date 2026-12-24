package com.wemakeprice.escrow.api.service.cashReceipt;

import com.google.common.collect.Lists;
import com.wemakeprice.escrow.api.mapper.admin.CommonAdminTargetMapper;
import com.wemakeprice.escrow.api.mapper.order.CashReceiptMapper;
import com.wemakeprice.escrow.common.dto.admin.CashReceiptGetDto;
import com.wemakeprice.escrow.common.dto.admin.CashReceiptSetDto;
import com.wemakeprice.escrow.common.dto.admin.CommonAdminTarget;
import com.wemakeprice.escrow.common.dto.admin.ManageKey;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.admin.TargetType;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.payment.EasyPaymentMethodCd;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.green.crypto.CryptoService;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

@Slf4j
@RequiredArgsConstructor
@Service
public class CashReceiptService {

    private final CryptoService cryptoService;
    private final CashReceiptMapper paymentMapper;
    private final CommonAdminTargetMapper commonAdminTargetMapper;

    public List<CashReceiptGetDto> getCashReceiptList(CashReceiptSetDto cashReceiptSetDto) {
        if ("N".equals(cashReceiptSetDto.getSchMemberType())) {
            if ("name".equals(cashReceiptSetDto.getSchNonMemberKind())) {
                cashReceiptSetDto.setSchMemberValue(cryptoService.encryptName(cashReceiptSetDto.getSchMemberValue()));
            } else {
                cashReceiptSetDto.setSchMemberValue(cryptoService.encryptMobile(cashReceiptSetDto.getSchMemberValue()));
            }
        }
        return paymentMapper.selectCashReceiptList(cashReceiptSetDto);
    }

    /**
     * 현금영수증이 필요 없는 카테고리 체크
     */
    public boolean isSkipCashReceiptByBundles(List<Bundle> bundleList) {
        Set<String> categorySet = new HashSet<>();
        bundleList.stream()
            .flatMap(bundle -> bundle.getOrderProdList().stream())
            .forEach(orderProd -> {
                categorySet.add(String.valueOf(orderProd.getLcateCd()));
                categorySet.add(String.valueOf(orderProd.getMcateCd()));
                categorySet.add(String.valueOf(orderProd.getScateCd()));
                categorySet.add(String.valueOf(orderProd.getDcateCd()));
            });
        return isSkipCashReceiptByCategory(categorySet);
    }

    /**
     * 어드민 > PG관리 > 결제관리 > 현금영수증관리
     * 특정 카테고리 기준 현금영수증 미발급 처리
     */
    public boolean isSkipCashReceiptByCategory(Set<String> categoryCodes) {
        if (CollectionUtils.isEmpty(categoryCodes)) {
            return false;
        }

        CommonAdminTarget commonAdminTarget = new CommonAdminTarget();
        commonAdminTarget.setManageKey(ManageKey.NO_CASH_RECEIPT);
        commonAdminTarget.setTargetType(TargetType.CATEGORY);
        commonAdminTarget.setValues(Lists.newArrayList(categoryCodes));
        return commonAdminTargetMapper.targetMatchCount(commonAdminTarget) > 0;
    }

    public boolean isSkipCashReceiptByPaymentMethod(Payment payment) {
        // 주문서에서 현금영수증 컴포넌트가 노출된 경우에만(=현금영수증 발급 가능한 결제수단)
        if (!payment.isCashReceiptAvailable()) {
            return true;
        }

        ParentMethodCd parentMethodCd = payment.getParentMethodCd();
        if (ParentMethodCd.EASY.equals(parentMethodCd)) {
            String methodCd = payment.getMethodCd();
            return !EasyPaymentMethodCd.WDPY.name().equals(methodCd);

        } else {
            return ParentMethodCd.FREE.equals(parentMethodCd) ||
                ParentMethodCd.CARD.equals(parentMethodCd) ||
                ParentMethodCd.PHONE.equals(parentMethodCd);
        }
    }

    /**
     * 주문서 결제시 현금영수증이 필요없는 경우
     */
    public boolean isSkipCashReceiptValidationForOrder(Payment payment, List<Bundle> bundleList) {
        return isSkipCashReceiptByPaymentMethod(payment) || isSkipCashReceiptByBundles(bundleList);
    }
}
