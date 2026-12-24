package com.wemakeprice.order.adaptor.v1.ordersheet.display;

import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.order.adaptor.v1.ordersheet.PurchaseType;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class OrderSheetDisplayControlRequest {
    //user
    private long mid;
    private UserAgentType userAgentType;
    private boolean businessMember; //사업자회원여부
    private String mobile1; //핸드폰 첫번째자리"
    private boolean certificate; // 본인인증 여부
    private boolean adult; // 성인인증 여부
    private boolean smsCert; //첫구매 SMS인증여부
    private String baseShipZipcode;

    private Set<Integer> categoryCodes;  //  List<CartShipPolicyNo>에서 중복이 제거된 카테고리 코드

    private PurchaseType purchaseType;
    //PurchaseProdType
    /* 성인상품 포함 여부 */
    private boolean adultLimit;
    /* 전통주 상품 포함 여부*/
    private boolean localLiquor;
    /* NPU 전용상품 포함 여부 */
    private boolean containNpu;
    /* 본인인증 상품 포함여부 */
    private boolean containIcp;

    private Long channelId;

    // 제휴 전용 주문서
    private boolean allianceOrder;
}
