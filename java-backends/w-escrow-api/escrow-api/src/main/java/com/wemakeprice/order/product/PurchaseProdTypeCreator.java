package com.wemakeprice.order.product;

import com.google.common.collect.ImmutableList;
import com.wemakeprice.escrow.api.service.cashReceipt.CashReceiptService;
import com.wemakeprice.escrow.common.dto.order.PurchaseProdType;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.wemakeprice.escrow.common.Constants.N;
import static com.wemakeprice.escrow.common.Constants.PROD_SHIP_METHOD_OD;
import static com.wemakeprice.escrow.common.Constants.PROD_SHIP_METHOD_OP;
import static com.wemakeprice.escrow.common.Constants.Y;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_SHIP_TYPE_NO_MOUNTAIN_ISLAND;

@AllArgsConstructor
@Component
public class PurchaseProdTypeCreator {
    private static final List<String> PERSONAL_OVERSEA_SHIP_METHOD = ImmutableList.of(PROD_SHIP_METHOD_OP, PROD_SHIP_METHOD_OD);
    private CashReceiptService cashReceiptService;
    /**
     * 구매 상품유형 체크
     *
     * @return
     */
    public PurchaseProdType create(List<Prod> products) {

        PurchaseProdType result = new PurchaseProdType();
        for (Prod product : products) {
            // 성인 상품 포함여부
            if (Y.equals(product.getEtc().getAdultLimitYn())) {
                result.setAdultLimit(true);
            }
            // 전통주 상품 포함여부
            if (Y.equals(product.getEtc().getLocalLiquorYn())) {
                result.setLocalLiquor(true);
            }

            // 도서산간제외 배송상품 포함여부
            if (ORDER_PROD_SHIP_TYPE_NO_MOUNTAIN_ISLAND.equals(product.getShip().getShipArea())) {
                result.setShipAreaNoMountainIsland(true);
            }

            // 안심번호 미노출 상품 포함 여부 체크
            if(N.equals(product.getShip().getSafetyNoDispYn())) {
                result.setContainSafetyNumberNonDisp(true);
            }

            // 해외상품 포함여부 체크
            if(PERSONAL_OVERSEA_SHIP_METHOD.contains(product.getShip().getShipMethod())) {
                result.setPersonalOversea(true);
            }

            result.applyMallType(product.getBasic().getMallType());
            result.applyProdType(product.getProductType());
        }
        result.setNoCashReceipt(isNoCashReceipt(products));
        return result;
    }

    boolean isNoCashReceipt(List<Prod> products) {
        Set<String> categorySet = products.stream()
                .flatMap(p -> p.getCategoryIds().stream())
                .collect(Collectors.toSet());

        return cashReceiptService.isSkipCashReceiptByCategory(categorySet);
    }
}
