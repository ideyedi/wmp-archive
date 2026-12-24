package com.wemakeprice.escrow.common.dto.order.mq;

import com.wemakeprice.escrow.common.dto.cart.CartPathSeed;
import com.wemakeprice.escrow.common.dto.order.JoinNonuserParam;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscountCart;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.payment.MemberCashReceipt;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentSeed;
import com.wemakeprice.escrow.common.dto.payment.RecentlyMemberMethod;
import com.wemakeprice.escrow.common.dto.pg.PgReturn;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.prod.Gift;
import com.wemakeprice.escrow.common.dto.ship.ShippingAddress;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * MQ 데이터정보
 */
@ToString
@Getter
@Setter
public class WmpMqDataInfo {

    // 정상 결제여부
    private boolean isApproval = false;
    // mid
    private long dbMid = 0;
    // 이메일
    private String email;
    // 멤버쉽 등급
    private String innerGrade;

    // 결제 정보
    private PgReturn pgReturn;
    private Purchase purchase;
    private JoinNonuserParam joinNonuserParam;
    private ShippingAddress shippingAddress;
    private Payment payment;
    private CartPathSeed cartPathSeed;
    private List<Bundle> bundles;
    private RecentlyMemberMethod recentlyMemberMethod;
    private PaymentSeed paymentSeed;
    private MemberCashReceipt memberCashReceipt;
    private OrderDiscountCart orderDiscountCart;
    private Gift gift;

    // 상품 정보
    private Map<Long, Prod> prodMap;

    // 제휴업체 정보
    private Long affiliateCd;
    private String affiliateExtraInfo;
}
