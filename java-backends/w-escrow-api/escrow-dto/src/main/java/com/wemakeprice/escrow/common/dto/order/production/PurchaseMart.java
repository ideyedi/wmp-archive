package com.wemakeprice.escrow.common.dto.order.production;

import lombok.Data;

import java.util.Date;

@Data
public class PurchaseMart {
    private long purchaseNo;            // 구매번호
    private String martType;            // 마트구분
    private String branchId;            // 지점코드
    private String branchName;          // 지점명
    private Date deliveryStartDt;       // 배송시작일시
    private Date deliveryEndDt;         // 배송종료일시
    private String deliveryId;          // 배송ID
    @Deprecated
    private boolean agreeAlterProd;     // 품절상품대체여부
    private String regDt;               // 등록일시
}