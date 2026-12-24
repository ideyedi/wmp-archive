package com.wemakeprice.escrow.common.dto.payment;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.cart.CartPathSeed;
import com.wemakeprice.escrow.common.dto.certicate.Certicate;
import com.wemakeprice.escrow.common.dto.order.JoinNonuserParam;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscount;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscountCart;
import com.wemakeprice.escrow.common.dto.order.production.OrderPromotion;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.order.production.PurchaseMart;
import com.wemakeprice.escrow.common.dto.partner.AffiliateChannelInfo;
import com.wemakeprice.escrow.common.dto.pg.PgMobileSetAuth;
import com.wemakeprice.escrow.common.dto.pg.PgReturn;
import com.wemakeprice.escrow.common.dto.pg.PgSetAuth;
import com.wemakeprice.escrow.common.dto.prod.Gift;
import com.wemakeprice.escrow.common.dto.ship.Shipping;
import com.wemakeprice.escrow.common.dto.ship.ShippingAddress;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.green.web.client.header.CartHeader;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.green.web.client.header.UserDeviceOsType;
import com.wemakeprice.order.product.ProductType;
import com.wmp.point.adapter.UseTransactionData;
import com.wmp.point.dto.CancelPointDTO;
import com.wmp.point.dto.UsePointDTO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import org.springframework.util.ObjectUtils;

/**
 * Created by escrow on 2017. 4. 27..
 */
@Data
@Api(description = "주문 생성")
public class PaymentOrder {
    private int version;
    @ApiModelProperty(notes = "결제정보", required = true, position = 1)
    private PaymentSeed paymentSeed;
    @ApiModelProperty(notes = "결제상세정보", required = true, position = 2)
    private Payment payment;
    @ApiModelProperty(notes = "구매정보", required = true, position = 3)
    private Purchase purchase;
    @ApiModelProperty(notes = "배송결제정보(묶음배송 포함)", required = true, position = 4)
    private List<Bundle> bundleList;
    @ApiModelProperty(notes = "배송단위 배송정보", required = true, position = 5)
    private Shipping shipping;
    @ApiModelProperty(notes = "배송주소록", required = true, position = 6)
    private ShippingAddress shippingAddress;
    @ApiModelProperty(notes = "할인정보(상품쿠폰,즉시할인,배송비쿠폰,배송비즉시할인,장바구니할인(장바구니,카드사)", required = true, position = 7)
    private List<OrderDiscount> orderDiscount;
    @ApiModelProperty(notes = "장바구니/카드사할인정보", required = true, position = 8)
    private OrderDiscountCart orderDiscountCart;
    @JsonIgnore
    @ApiModelProperty(notes = "PG결제정보", required = true, position = 9)
    private PgReturn pgReturn = new PgReturn();
    @ApiModelProperty(notes = "PG PC 승인요청정보", required = true, position = 10)
    private PgSetAuth pgSetAuth;
    @ApiModelProperty(notes = "PG Mobile 승인요청정보", required = true, position = 11)
    private PgMobileSetAuth pgMobileSetAuth;
    @JsonIgnore
    @ApiModelProperty(notes = "포인트사용 Transaction", required = true, position = 13)
    private UseTransactionData useTransactionData;
    @JsonIgnore
    @ApiModelProperty(notes = "포인트사용정보", required = true, position = 14)
    private UsePointDTO usePointDTO;
    @JsonIgnore
    @ApiModelProperty(notes = "포인트취소정보", required = true, position = 15)
    private CancelPointDTO cancelPointDTO;
    @ApiModelProperty(notes = "비회원주문정보", required = true, position = 16)
    private JoinNonuserParam joinNonuserParam;
    @ApiModelProperty(notes = "최근결제수단정보", required = true, position = 17)
    private RecentlyMemberMethod recentlyMemberMethod;
    // TODO: 2017- 12- 14 PG결제사용자 정보를 purchase등에 다른 객체를 이용하는 방안 검토
    @ApiModelProperty(notes = "PG결제사용자 정보", required = true, position = 18)
    private PaymentUser paymentUser;
    @ApiModelProperty(notes = "본인인증정보", required = true, position = 19)
    private Certicate certicate;
    @ApiModelProperty(notes = "장바구니Header정보", required = true, position = 20)
    private CartHeader cartHeader;
    @ApiModelProperty(notes = "포인트 SMS인증 성공토큰", required = true, position = 21)
    private PointCertification pointCertification;
    @ApiModelProperty(notes = "장바구니 -> 주문서 이동 정보", required = true, position = 22)
    private CartPathSeed cartPathSeed;
    @ApiModelProperty(notes = "플랫폼정보(PC,APP,MWEB)", required = true, position = 23)
    private UserAgentType userAgentType;
    @ApiModelProperty(notes = "userAgent 단말 OS 정보", required = true, position = 24)
    private UserDeviceOsType userDeviceOsType;
    @ApiModelProperty(notes = "제휴채널", required = true, position = 25)
    private Long affiliateCd;
    @ApiModelProperty(notes = "제휴매출코드", required = true, position = 26)
    private String affiliateExtraNo;
    @ApiModelProperty(notes = "제휴채널정보", required = true)
    private AffiliateChannelInfo affiliateChannelInfo;
    @JsonIgnore
    @ApiModelProperty(notes = "배송주소번호", required = true, position = 27)
    private long shipAddrNo;
    @ApiModelProperty(notes = "개인고유통관번호", required = true, position = 28)
    private String personalOverseaNo;
    @JsonIgnore
    @ApiModelProperty(notes = "유저 정보", required = true)
    private User user;
    @ApiModelProperty(notes = "현금영수증정보")
    private MemberCashReceipt memberCashReceipt;
    @ApiModelProperty(notes = "환불정보")
    private Refund refund;
    @ApiModelProperty(notes = "마트정보")
    private PurchaseMart purchaseMart;
    public PurchaseMart getPurchaseMart() {
        return purchaseMart == null ? new PurchaseMart() : purchaseMart;
    }
    @ApiModelProperty(notes = "프로모셥정보")
    private OrderPromotion orderPromotion;

    private String utmTerm;

    @ApiModelProperty(notes = "wmp_pcstamp")
    private String pcstamp;

    @ApiModelProperty(notes = "제휴업체 추가정보")
    private String affiliateExtraInfo;

    @ApiModelProperty(notes = "선물하기 정보")
    private Gift gift;

    public List<OrderDiscount> getOrderDiscount() {
        if (orderDiscount == null) {
            return new ArrayList<>();
        }
        return orderDiscount;
    }

    public boolean isMobile() {
        return userAgentType == UserAgentType.MWEB || userAgentType == UserAgentType.APP;
    }

    public void setParentMethod() {
        if (!ObjectUtils.isEmpty(pgSetAuth)) {
            pgSetAuth.setParentMethodCd(payment.getParentMethodCd().getName());
            if (payment.getParentMethodCd() == ParentMethodCd.EASY) {
                pgSetAuth.setMethodCd((payment.getMethodCd().equals(EasyPaymentMethodCd.WPKO.name())) ? "QPAY" : payment.getMethodCd());
            }
        }

        if (!ObjectUtils.isEmpty(pgMobileSetAuth)) {
            pgMobileSetAuth.setParentMethodCd(payment.getParentMethodCd().getName());
            if (payment.getParentMethodCd() == ParentMethodCd.EASY && !payment.getMethodCd().equals(EasyPaymentMethodCd.WPKO.name())) {
                pgMobileSetAuth.setMethodCd(payment.getMethodCd());
            }

        }
    }

    @JsonIgnore
    public PaymentStatus getPaymentStatus() {
        return payment.getPaymentStatus();
    }

    /**
     * 구매상품유형 체크
     * - e티켓/지역상품 여부(ContainTicket)
     */
    public boolean hasTicketOrLocalProduct() {
        return this.bundleList.stream()
            .flatMap(bundle -> bundle.getOrderProdList().stream())
            .anyMatch(orderProd -> ProductType.E_TICKET.getCode().equals(orderProd.getProdType())
                || ProductType.LOCAL.getCode().equals(orderProd.getProdType()));
    }

    /**
     * 선물하기 주문 여부
     */
    public boolean isGift() {
        return this.gift != null;
    }

    /**
     * 선물하기 SNS로 보내기 여부
     */
    public boolean isGiftBySNS() {
        return this.gift != null && "SNS".equals(this.gift.getGiftChannelType());
    }
}
