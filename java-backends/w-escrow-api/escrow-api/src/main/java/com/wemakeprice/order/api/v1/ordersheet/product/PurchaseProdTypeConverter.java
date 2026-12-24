package com.wemakeprice.order.api.v1.ordersheet.product;

import com.wemakeprice.order.adaptor.v1.ordersheet.PurchaseType;
import com.wemakeprice.order.adaptor.v1.ordersheet.product.PurchaseProdType;

public class PurchaseProdTypeConverter {

    private PurchaseProdTypeConverter() {
    }

    public static PurchaseProdType toAdaptorDto(com.wemakeprice.escrow.common.dto.order.PurchaseProdType purchaseProdType) {
        return PurchaseProdType.builder()
                .adultLimit(purchaseProdType.isAdultLimit())
                .localLiquor(purchaseProdType.isLocalLiquor())
                .personalOversea(purchaseProdType.isPersonalOversea())
                .containNpuRpu(purchaseProdType.isContainNpuRpu())
                .containNpu(purchaseProdType.isContainNpu())
                .containSafetyNumberNonDisp(purchaseProdType.isContainSafetyNumberNonDisp())
                .containTicket(purchaseProdType.isContainTicket())
                .shipAreaNoMountainIsland(purchaseProdType.isShipAreaNoMountainIsland())
                .containIcp(purchaseProdType.isContainIcp())
                .containLocalProd(purchaseProdType.isContainLocalProd())
                .containMartProd(purchaseProdType.isContainMartProd())
                .displaySafetyNumber(!(purchaseProdType.isContainSafetyNumberNonDisp() || purchaseProdType.isContainMartProd()))
                .displayShipAddr(!(purchaseProdType.isContainTicket() || purchaseProdType.isContainLocalProd()))
                .purchaseType(getPurchaseType(purchaseProdType))
                .noCashReceipt(purchaseProdType.isNoCashReceipt())
                .build();
    }

    public static PurchaseType getPurchaseType(com.wemakeprice.escrow.common.dto.order.PurchaseProdType purchaseProdType) {
        if (purchaseProdType.isContainTicket()) {
            return PurchaseType.TICKET;
        } else if (purchaseProdType.isContainLocalProd()) {
            return PurchaseType.LOCAL;
        } else if (purchaseProdType.isContainMartProd()) {
            return PurchaseType.MART;
        } else {
            return PurchaseType.NORMAL;
        }
    }
}
