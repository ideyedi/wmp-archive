package com.wemakeprice.order.adaptor.v1.ordersheet.product;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class ProductBundle {

    private List<Product> products;

    private String shipPolicyNo;
    private ShipType shipType;            // 배송종류 (COND:조건부, FIXED:유료, FREE:무료)
    private long shipSalePrice;
    private long freeConditionAmt;      // 무료조건비 - 할인적용
    private boolean freeShipping;        // 조건부 배송 무료배송 만족여부
    private boolean prepayment;         // 선결제여부
    private boolean addShipPrice;       // 추가배송비 포함여부
    private long jejuShipPrice;         // 제주배송비(차등수량계산 포함)
    private long islandMountainShipPrice;   // 도서산간배송비(차등수량계산 포함)
    private String shipMethod;          // 배송방법 ( KP : 택배배송 / KD : 직접배송 / OP : 해외구매대행(택배) / OD : 해외구매대행(직접) )
    private long shipFee;               // 배송정책비
    private long totalShipFee;          // 배송정책비
    private boolean diffShipping;       // 차등적용여부
    private int diffCount;              // 차등수량
}
