package com.wemakeprice.escrow.api.service.orderComplete;

import com.wemakeprice.escrow.api.mapper.order.OrderCompleteMapper;
import com.wemakeprice.escrow.common.dto.order.production.PurchaseMart;
import com.wemakeprice.mart.adaptor.RemoteBranchType;
import com.wemakeprice.mart.adaptor.RemoteMartType;
import com.wemakeprice.mart.adaptor.internal.v1.BranchDto;
import com.wemakeprice.mart.adaptor.internal.v1.MartAdaptor;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class OrderCompleteMartFinder {

    private final MartAdaptor martAdaptor;
    private final OrderCompleteMapper orderCompleteMapper;

    public OrderCompleteMart find(long purchaseNo) {

        PurchaseMart purchaseMart = orderCompleteMapper.selectOrderCompletePurchaseMartInfo(purchaseNo);
        if (purchaseMart == null || purchaseMart.getBranchId() == null) {
            return null;
        }

        String branchId = purchaseMart.getBranchId();

        BranchDto branchDto = martAdaptor.getBranchById(RemoteMartType.GS_FRESH, branchId);
        RemoteBranchType branchType = branchDto != null ? branchDto.getType() : null;

        return OrderCompleteMart.builder()
                .branchId(branchId)
                .branchType(branchType)
                .build();
    }

    @Getter
    public static class OrderCompleteMart {
        private final String branchId;
        private final RemoteBranchType branchType;

        @Builder
        public OrderCompleteMart(String branchId, RemoteBranchType branchType) {
            this.branchId = branchId;
            this.branchType = branchType;
        }
    }
}
