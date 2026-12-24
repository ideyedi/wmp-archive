package com.wemakeprice.escrow.api.service.cashReceipt;

import com.google.common.collect.Sets;
import com.wemakeprice.escrow.api.mapper.admin.CommonAdminTargetMapper;
import com.wemakeprice.escrow.common.dto.admin.CommonAdminTarget;
import com.wemakeprice.escrow.common.dto.admin.ManageKey;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.admin.TargetType;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.payment.EasyPaymentMethodCd;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import org.assertj.core.util.Lists;
import org.jetbrains.annotations.NotNull;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class CashReceiptServiceTest {
    @InjectMocks
    private CashReceiptService cashReceiptService;

    @Mock
    private CommonAdminTargetMapper commonAdminTargetMapper;


    @Test
    public void 상품카테고리에_따라_현금영수증이_필요없는_경우_False() {
        // given
        Set<String> categoryCodes = Sets.newHashSet("null", "1111", "2222", "3333", "4444");
        CommonAdminTarget commonAdminTarget = createCommonAdminTarget(categoryCodes);
        given(commonAdminTargetMapper.targetMatchCount(commonAdminTarget)).willReturn(0);

        // when
        boolean noCashReceipt = cashReceiptService.isSkipCashReceiptByCategory(categoryCodes);

        // then
        assertThat(noCashReceipt).isFalse();
    }

    @Test
    public void 상품카테고리에_따라_현금영수증이_필요없는_경우_True() {
        // given
        Set<String> categoryCodes = Sets.newHashSet("null", "1111", "2222", "3333", "4444");
        CommonAdminTarget commonAdminTarget = createCommonAdminTarget(categoryCodes);
        given(commonAdminTargetMapper.targetMatchCount(commonAdminTarget)).willReturn(1);

        // when
        boolean noCashReceipt = cashReceiptService.isSkipCashReceiptByCategory(categoryCodes);

        // then
        assertThat(noCashReceipt).isTrue();
    }


    @Test
    public void 무료결제시_현금영수증이_필요없음() {
        // given
        Payment payment = new Payment();
        payment.setParentMethodCd(ParentMethodCd.FREE);

        // when
        boolean noCashReceipt = cashReceiptService.isSkipCashReceiptByPaymentMethod(payment);

        // then
        assertThat(noCashReceipt).isTrue();
    }

    @Test
    public void 카드결제시_현금영수증이_필요없음() {
        // given
        Payment payment = new Payment();
        payment.setParentMethodCd(ParentMethodCd.CARD);

        // when
        boolean noCashReceipt = cashReceiptService.isSkipCashReceiptByPaymentMethod(payment);

        // then
        assertThat(noCashReceipt).isTrue();
    }

    @Test
    public void 휴대폰결제시_현금영수증이_필요없음() {
        // given
        Payment payment = new Payment();
        payment.setParentMethodCd(ParentMethodCd.PHONE);

        // when
        boolean noCashReceipt = cashReceiptService.isSkipCashReceiptByPaymentMethod(payment);

        // then
        assertThat(noCashReceipt).isTrue();
    }

    @Test
    public void 간편결제_위메프페이가_아닌경우_현금영수증이_필요없음() {
        // given
        Payment payment = new Payment();
        payment.setParentMethodCd(ParentMethodCd.EASY);
        payment.setMethodCd(EasyPaymentMethodCd.WKAO.name());

        // when
        boolean noCashReceipt = cashReceiptService.isSkipCashReceiptByPaymentMethod(payment);

        // then
        assertThat(noCashReceipt).isTrue();
    }


    @Test
    public void 간편결제_위메프페이일경우_현금영수증이_필요함() {
        // given
        Payment payment = new Payment();
        payment.setParentMethodCd(ParentMethodCd.EASY);
        payment.setMethodCd(EasyPaymentMethodCd.WDPY.name());

        // when
        boolean noCashReceipt = cashReceiptService.isSkipCashReceiptByPaymentMethod(payment);

        // then
        assertThat(noCashReceipt).isFalse();
    }

    @Test
    public void 주문서_결제시_유효성검사_현금결제수단이고_현금영수증_미발급_카테고리일때_True() {
        // given
        Payment payment = new Payment();
        payment.setParentMethodCd(ParentMethodCd.EASY);
        payment.setMethodCd(EasyPaymentMethodCd.WDPY.name());

        given(commonAdminTargetMapper.targetMatchCount(any(CommonAdminTarget.class))).willReturn(1);


        // when
        boolean noCashReceipt = cashReceiptService.isSkipCashReceiptValidationForOrder(payment, createBundles());

        // then
        assertThat(noCashReceipt).isTrue();
    }

    @Test
    public void 주문서_결제시_유효성검사_현금결제수단이고_현금영수증_미발급_카테고리가_아닐때_False() {
        // given
        Payment payment = new Payment();
        payment.setParentMethodCd(ParentMethodCd.EASY);
        payment.setMethodCd(EasyPaymentMethodCd.WDPY.name());

        given(commonAdminTargetMapper.targetMatchCount(any(CommonAdminTarget.class))).willReturn(0);


        // when
        boolean noCashReceipt = cashReceiptService.isSkipCashReceiptValidationForOrder(payment, createBundles());

        // then
        assertThat(noCashReceipt).isFalse();
    }

    @Test
    public void 주문서_결제시_유효성검사_현금결제수단이_아닐때_Ture() {
        // given
        Payment payment = new Payment();
        payment.setParentMethodCd(ParentMethodCd.EASY);
        payment.setMethodCd(EasyPaymentMethodCd.WKAO.name());

        // when
        boolean noCashReceipt = cashReceiptService.isSkipCashReceiptValidationForOrder(payment, createBundles());

        // then
        assertThat(noCashReceipt).isTrue();
    }

    @NotNull
    private CommonAdminTarget createCommonAdminTarget(Set<String> categoryCodes) {
        CommonAdminTarget commonAdminTarget = new CommonAdminTarget();
        commonAdminTarget.setManageKey(ManageKey.NO_CASH_RECEIPT);
        commonAdminTarget.setTargetType(TargetType.CATEGORY);
        commonAdminTarget.setValues(Lists.newArrayList(categoryCodes));
        return commonAdminTarget;
    }

    private List<Bundle> createBundles(){
        List<Bundle> bundles = new ArrayList<>();

        Bundle bundle = new Bundle();
        List<OrderProd> orderProdList = new ArrayList<>();

        OrderProd orderProd = new OrderProd();
        orderProd.setLcateCd(1);
        orderProd.setMcateCd(2);
        orderProd.setScateCd(3);
        orderProd.setDcateCd(4);

        orderProdList.add(orderProd);

        bundle.setOrderProdList(orderProdList);

        bundles.add(bundle);

        return bundles;
    }
}
