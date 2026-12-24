package com.wemakeprice.escrow.common.dto.order;

import com.google.common.collect.ImmutableList;
import com.wemakeprice.order.product.ProductType;
import lombok.Data;

import java.util.List;

import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_MALL_TYPE_ICP;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_MALL_TYPE_NPU;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_MALL_TYPE_RP1;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_MALL_TYPE_RP2;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_MALL_TYPE_RP3;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_MALL_TYPE_RP4;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_MALL_TYPE_RP5;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_MALL_TYPE_RP6;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_MALL_TYPE_RP7;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_MALL_TYPE_RP8;

/**
 * 구매 상품 유형정보
 */
@Data
public class PurchaseProdType {
    /* 성인상품 포함 여부 */
    private boolean adultLimit = false;
    /* 전통주 상품 포함 여부*/
    private boolean localLiquor = false;
    /* 해외상품 포함 여부 */
    private boolean personalOversea = false;
    /* NPU/RPU 전용상품 포함 여부 */
    private boolean containNpuRpu = false;
    /* NPU 전용상품 포함 여부 */
    private boolean containNpu = false;
    /* 안심번호 사용 비노출 상품 포함 여부 */
    private boolean containSafetyNumberNonDisp = false;
    /* e티켓 상품 포함여부 */
    private boolean containTicket = false;
    /* 도서산간제외 배송상품 포함여부 */
    private boolean shipAreaNoMountainIsland = false;
    /* 본인인증 상품 포함여부 */
    private boolean containIcp = false;
    /* 지역 상품 포함여부 */
    private boolean containLocalProd = false;
    /* 마트상품 포함여부*/
    private boolean containMartProd = false;

    private boolean noCashReceipt = false;

    private static final List<String> NPU_RPU_MALL_TYPE = ImmutableList.of(
            ORDER_PROD_MALL_TYPE_NPU,
            ORDER_PROD_MALL_TYPE_RP1,
            ORDER_PROD_MALL_TYPE_RP2,
            ORDER_PROD_MALL_TYPE_RP3,
            ORDER_PROD_MALL_TYPE_RP4,
            ORDER_PROD_MALL_TYPE_RP5,
            ORDER_PROD_MALL_TYPE_RP6,
            ORDER_PROD_MALL_TYPE_RP7,
            ORDER_PROD_MALL_TYPE_RP8
    );

    /* 안심번호 사용여부 노출 여부 */
    private boolean isDisplaySafetyNumber() {
        return !(containSafetyNumberNonDisp || containMartProd);
    }

    /* 배송정보 노출여부 (true:노출, false:미노출) */
    private boolean isDisplayShipAddr() {
        return !(containTicket || containLocalProd);
    }

    public void applyProdType(ProductType productType) {
        if (ProductType.LOCAL == productType) {
            containLocalProd = true;
        }
        if (ProductType.MART == productType) {
            containMartProd = true;
        }
        if (ProductType.E_TICKET == productType) {
            containTicket = true;
        }
    }


    public void applyMallType(String mallType) {
        // NPU 전용상품 포함여부
        if (ORDER_PROD_MALL_TYPE_NPU.equals(mallType)) {
            setContainNpu(true);
        }
        // 본인인증 상품 포함여부
        if (ORDER_PROD_MALL_TYPE_ICP.equals(mallType)) {
            setContainIcp(true);
        }
        if(NPU_RPU_MALL_TYPE.contains(mallType)) {
            setContainNpuRpu(true);
        }
    }
}