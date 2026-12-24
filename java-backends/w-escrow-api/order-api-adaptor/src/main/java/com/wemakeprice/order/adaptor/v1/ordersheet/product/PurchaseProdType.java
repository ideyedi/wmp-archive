package com.wemakeprice.order.adaptor.v1.ordersheet.product;

import com.wemakeprice.order.adaptor.v1.ordersheet.PurchaseType;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 구매 상품 유형정보
 */
@Setter
@Getter
@Builder
public class PurchaseProdType {
    /* 성인상품 포함 여부 */
    private boolean adultLimit;
    /* 전통주 상품 포함 여부*/
    private boolean localLiquor;
    /* 해외상품 포함 여부 */
    private boolean personalOversea;
    /* NPU/RPU 전용상품 포함 여부 */
    private boolean containNpuRpu;
    /* NPU 전용상품 포함 여부 */
    private boolean containNpu;
    /* 안심번호 사용 비노출 상품 포함 여부 */
    private boolean containSafetyNumberNonDisp;
    /* e티켓 상품 포함여부 */
    private boolean containTicket;
    /* 도서산간제외 배송상품 포함여부 */
    private boolean shipAreaNoMountainIsland;
    /* 본인인증 상품 포함여부 */
    private boolean containIcp;
    /* 지역 상품 포함여부 */
    private boolean containLocalProd;
    /* 마트상품 포함여부*/
    private boolean containMartProd;

    /* 안심번호 사용여부 노출 여부 */
    private boolean displaySafetyNumber;

    /* 배송정보 노출여부 (true:노출, false:미노출) */
    private boolean displayShipAddr;

    private PurchaseType purchaseType;

    private boolean noCashReceipt;
}