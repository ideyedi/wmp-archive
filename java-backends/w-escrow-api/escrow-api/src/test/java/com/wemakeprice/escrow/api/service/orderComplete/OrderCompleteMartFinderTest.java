package com.wemakeprice.escrow.api.service.orderComplete;

import com.wemakeprice.escrow.api.mapper.order.OrderCompleteMapper;
import com.wemakeprice.escrow.common.dto.order.production.PurchaseMart;
import com.wemakeprice.mart.adaptor.RemoteBranchType;
import com.wemakeprice.mart.adaptor.RemoteMartType;
import com.wemakeprice.mart.adaptor.internal.v1.BranchDto;
import com.wemakeprice.mart.adaptor.internal.v1.MartAdaptor;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static com.wemakeprice.escrow.api.service.orderComplete.OrderCompleteMartFinder.OrderCompleteMart;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class OrderCompleteMartFinderTest {

    @Mock
    private MartAdaptor martAdaptor;

    @Mock
    private OrderCompleteMapper orderCompleteMapper;

    @InjectMocks
    private OrderCompleteMartFinder orderCompleteMartFinder;


    @Test
    public void 주문완료상품_조회시_마트정보가_있을_경우() {
        //given
        long purchaseNo = 1L;
        String branchId = "A4";
        RemoteBranchType branchType = RemoteBranchType.D;
        PurchaseMart purchaseMart = createPurchaseMart(branchId);
        given(orderCompleteMapper.selectOrderCompletePurchaseMartInfo(purchaseNo)).willReturn(purchaseMart);
        given(martAdaptor.getBranchById(RemoteMartType.GS_FRESH, branchId)).willReturn(createBranchDto(branchId, branchType));

        //when
        OrderCompleteMart result = orderCompleteMartFinder.find(purchaseNo);

        //then
        verify(orderCompleteMapper).selectOrderCompletePurchaseMartInfo(purchaseNo);
        verify(martAdaptor).getBranchById(RemoteMartType.GS_FRESH, branchId);

        assertThat(result).isNotNull();
        assertThat(result.getBranchId()).isEqualTo(branchId);
        assertThat(result.getBranchType()).isEqualTo(branchType);
    }

    @Test
    public void 주문완료상품_조회시_마트정보가_없을_경우() {
        //given
        long purchaseNo = 1L;
        given(orderCompleteMapper.selectOrderCompletePurchaseMartInfo(purchaseNo)).willReturn(null);

        //when
        OrderCompleteMart resultMap = orderCompleteMartFinder.find(purchaseNo);

        //then
        verify(orderCompleteMapper).selectOrderCompletePurchaseMartInfo(purchaseNo);
        verify(martAdaptor, never()).getBranchById(eq(RemoteMartType.GS_FRESH), anyString());
        assertThat(resultMap).isNull();
    }

    private PurchaseMart createPurchaseMart(String branchId){
        PurchaseMart purchaseMart = new PurchaseMart();
        purchaseMart.setBranchId(branchId);
        return purchaseMart;
    }

    private BranchDto createBranchDto(String branchId, RemoteBranchType branchType){
        BranchDto branchDto = new BranchDto();
        branchDto.setBranchId(branchId);
        branchDto.setType(branchType);
        return branchDto;
    }
}
