package com.wemakeprice.order.vbank.cancel;

import com.wemakeprice.escrow.api.mapper.order.ExternalOrderMapper;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscount;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.support.coupon.CouponAdaptor;
import com.wemakeprice.green.web.client.header.WmpAppName;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.Silent.class)
public class VBankCouponCancelTest {

    @InjectMocks
    private VBankCouponCancel cancel;

    @Mock
    private ExternalOrderMapper externalOrderMapper;

    @Mock
    private CouponAdaptor couponAdaptor;

    @Test
    public void testCancel() {
        long mid = 991L;
        long purchaseNo = 121L;

        List<OrderDiscount> discounts = Lists.newArrayList(aDiscount(3L, 5));
        given(externalOrderMapper.selectOrderDiscount(purchaseNo)).willReturn(discounts);

        Purchase purchase = new Purchase();
        purchase.setAppNm(WmpAppName.WE_MAKE_PRICE);
        given(externalOrderMapper.selectPurchase(purchaseNo)).willReturn(purchase);

        cancel.cancel(mid, purchaseNo);
        verify(couponAdaptor).cancel(anyLong(),  anyList());
    }

    @Test
    public void testCancel_empty() {
        long mid = 991;
        long purchaseNo = 121L;

        given(externalOrderMapper.selectOrderDiscount(purchaseNo)).willReturn(null);

        cancel.cancel(mid, purchaseNo);
        verify(couponAdaptor, never()).cancel(anyLong(), anyList());
    }

    @Test
    public void testCancel_exception() {
        long mid = 991;
        long purchaseNo = 121L;

        List<OrderDiscount> discounts = Lists.newArrayList(aDiscount(3L, null));
        given(externalOrderMapper.selectOrderDiscount(purchaseNo)).willReturn(discounts);

        willThrow(new RuntimeException("e")).given(couponAdaptor).cancel(anyLong(), anyList());
        cancel.cancel(mid, purchaseNo);
    }

    private OrderDiscount aDiscount(Long issueNo, Integer couponNo) {
        OrderDiscount orderDiscount = new OrderDiscount();
        orderDiscount.setIssueNo(issueNo);
        orderDiscount.setCouponNo(couponNo);
        return orderDiscount;
    }
}
