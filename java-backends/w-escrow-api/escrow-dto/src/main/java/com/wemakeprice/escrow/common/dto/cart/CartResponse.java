package com.wemakeprice.escrow.common.dto.cart;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.escrow.common.dto.BaseModel;
import com.wemakeprice.escrow.common.dto.admin.PaymentMethod;
import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderCartGetDto;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderCardGetDto;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderGetDto;
import com.wemakeprice.escrow.common.dto.common.MngCode;
import com.wemakeprice.escrow.common.dto.order.*;
import com.wemakeprice.escrow.common.dto.order.coupon.CouponDirectDiscountResponse;
import com.wemakeprice.escrow.common.dto.order.payment.WPayPaymentMethod;
import com.wemakeprice.escrow.common.dto.order.production.GlobalPartner;
import com.wemakeprice.escrow.common.dto.payment.MemberCashReceipt;
import com.wemakeprice.escrow.common.dto.payment.PaymentAdvantage;
import com.wemakeprice.escrow.common.dto.payment.PaymentPolicyType;
import com.wemakeprice.escrow.common.dto.payment.RecentlyMemberMethod;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.escrow.common.dto.user.UserPoint;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.wemakeprice.escrow.common.Constants.CONDITION_TYPE_C;
import static com.wemakeprice.escrow.common.Constants.N;

/**
 * Created by we on 2017- 3- 2.
 */
@Data
@EqualsAndHashCode(callSuper = false)
@ToString(exclude = {"paymentMethods", "refundCodeList"})
@Api(description = "장바구니조회결과")
public class CartResponse extends BaseModel {
    private static final long serialVersionUID = -8419768246379157259L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "장바구니번호", required = true)
    private long cartNo;
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "회원일련번호", required = true)
    private long mid;
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "세션아이디", required = true)
    private String sessionId;
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "장바구니통로번호", required = true)
    private long cartPathNo;
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "장바구니배송정책별리스트", required = true)
    List<CartShipPolicyNo> cartShipPolicyNoList = new ArrayList<>();
    @ApiModelProperty(notes = "마트상품배송정책별리스트", required = true)
    List<MartBranchGroup> martBranchGroupList = new ArrayList<>();
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "사용가능한 쿠폰 수", required = true)
    private int couponCount;
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "사용 가능한 결제수단", required = true)
    private OrderMethodList orderMethodList;
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "장바구니쿠폰리스트", required = true)
    private List<CouponOrderCartGetDto> couponCartOrderGetDtoList;
    @ApiModelProperty(notes = "카드사할인 대상 상품정보", required = true)
    private List<DiscountOrderCardGetDto> discountOrderCardGetDtoList;
    @ApiModelProperty(notes = "즉시할인 정보", required = true)
    private List<DiscountOrderGetDto> directList;
    @ApiModelProperty(notes = "해외배송상품 존재 여부", required = true)
    private boolean personalOverseaFlag;
    @ApiModelProperty(notes = "고객정보", required = true)
    private User user;
    @ApiModelProperty(notes = "상품상세URL정보", required = true)
    private String productUrl;
    @ApiModelProperty(notes = "포인트사용여부", required = true)
    private String isPoint;
    @ApiModelProperty(notes = "카드 할부 사용 여부", required = true)
    private String isInstallment;
    @ApiModelProperty(notes = "결제수단 안내 사용 여부", required = true)
    private String isComment;
    @ApiModelProperty(notes = "무이자 지원여부(1:지원,0:미지원)", required = true)
    private String isFreeInterest;
    @ApiModelProperty(notes = "결제정책 구분", required = true)
    private PaymentPolicyType paymentPolicyType;

    @ApiModelProperty(notes = "현금영수증 미발급 처리")
    private boolean noCashReceipt = false;
    @ApiModelProperty(notes = "PG상점설정", required = true)
    @Deprecated
    private String pgDivisionType;

    @ApiModelProperty(notes = "대표 상품 외 몇개", required = true)
    @Deprecated
    private String prodTitle;
    @ApiModelProperty(notes = "최근 결제정보", required = true)
    private RecentlyMemberMethod recentlyMemberMethod;
    @ApiModelProperty(notes = "환불은행 공통코드 리스트", required = true)
    private List<MngCode> refundCodeList;
    @ApiModelProperty(notes = "결제수단", required = true)
    private List<PaymentMethod> paymentMethods;
    @ApiModelProperty(notes = "상품 전체금액", required = true)
    private long totalPrice;
    @ApiModelProperty(notes = "배송비 문구", required = true)
    private long totalShipPrice;
    @ApiModelProperty(notes = "장바구니쿠폰,카드사할인 존재유무", required = true)
    private boolean cartDiscount;
    @ApiModelProperty(notes = "즉시할인 할인금액 합계", required = true)
    private long totalSalePriceDiscount;
    @ApiModelProperty(value = "19금 제한여부 (Y:제한사용, N:제한미사용)", required = true)
    private String adultLimitYn;

    @Deprecated
    @ApiModelProperty(notes = "총 결제금액", required = true)
    public long totalPayPrice;
    @ApiModelProperty(notes = "장바구니 상품 갯수", required = true)
    private int cartListLength;
    @ApiModelProperty(notes = "채널ID", required = true)
    private Long channelId;
    @ApiModelProperty(notes = "플랫폼", required = true)
    private String platForm;
    @ApiModelProperty(value = "전통주 여부 (Y:전통주, N:전통주아님)", required = true)
    private String localLiquorYn;
    @ApiModelProperty(value = "디바이스타입", required = true)
    private String osType;

    @ApiModelProperty(value = "appOsVersion 버전의 IOS 앱 심사중", required = true)
    private String existsIos;
    @ApiModelProperty(value = "제3자동의 리스트", required = true)
    private List<Conditions> conditionsList;
    @ApiModelProperty(value = "appOsVer", required = true)
    private String appOsVersion;
    @ApiModelProperty(notes = "원더페이제외버전")
    private String existsWonder; // exclude가 맞는 변수명 아닐까..
    @ApiModelProperty(notes = "위메프 앱이름")
    private String wmpAppName;
    @ApiModelProperty(notes = "안심번호 사용여부 노출 여부")
    private boolean displaySafetyNumber;
    @ApiModelProperty(notes = "결제수단 혜택문구")
    private List<PaymentAdvantage> paymentAdvantageList;
    @ApiModelProperty(notes = "고객 포인트 정보")
    private UserPoint userPoint;
    @ApiModelProperty(notes = "현금영수증 정보")
    private MemberCashReceipt memberCashReceipt;
    @ApiModelProperty(notes = "NPU/RPU 전용상품 포함여부")
    private boolean existsNpuRpuProd;
    @ApiModelProperty(notes = "무통장 결제수단 제외여부")
    private String exceptVBankYn;
    @ApiModelProperty(notes = "배송정보 노출여부 (true:노출, false:미노출)")
    private boolean displayShipAddr;
    @ApiModelProperty(value = "배너 맵")
    private Map<String, OrderBannerManage> orderBannerManageMap;
    @ApiModelProperty(value = "배너 정보")
    private OrderBannerManage orderBannerManage;
    @ApiModelProperty(value = "회원 주문 확장 정보(최근 배송메세지)")
    private OrderMemberExtInfo orderMemberExtInfo;
    @ApiModelProperty(value = "도서산간제외 배송 포함여부", required = true)
    private String shipAreaNoMountainIslandYn;
    @ApiModelProperty(value = "기본 배송지 배송지역유형", required = true)
    private String shipAreaType;
    @ApiModelProperty(notes = "구매상품 상품유형 정보")
    private PurchaseProdType purchaseProdType;

    @ApiModelProperty(notes = "위메프페이 결제 수단")
    private List<WPayPaymentMethod> wPayPaymentMethods;

    @ApiModelProperty(notes = "지점명")
    private String branchName;
    private String orderBranchId;

    private List<ChargeDiscount> chargeDiscountList;

    @ApiModelProperty(notes = "개인정보 국외이전 글로벌 파트너 리스트")
    private List<GlobalPartner> globalPartnerList;

    @ApiModelProperty(notes = "배송 가능 날짜")
    private List<String> deliveryAvailableDateList;

    public String getOrderBranchId() {
        return cartShipPolicyNoList
                .stream()
                .flatMap(ship -> ship.getCartList().stream())
                .filter(c -> !ObjectUtils.isEmpty(c.getBranchId()))
                .findFirst()
                .orElse(new Cart())
                .getBranchId();
    }

    public boolean canWonderPay() {
        return N.equals(existsWonder);
    }

    public void setCouponDirectDiscountResponse(CouponDirectDiscountResponse couponDirectDiscountResponse) {
        this.setCouponCartOrderGetDtoList(couponDirectDiscountResponse.getCouponCartOrderGetDtoList());
        this.setDiscountOrderCardGetDtoList(couponDirectDiscountResponse.getDiscountOrderCardGetDtoList());
        this.setCartDiscount(EscrowStringUtils.isEmpty(couponDirectDiscountResponse.getCouponCartOrderGetDtoList())
                && EscrowStringUtils.isEmpty(couponDirectDiscountResponse.getDiscountOrderCardGetDtoList()));
    }

    public String getConditionsStr() {
        if (!CollectionUtils.isEmpty(conditionsList) && conditionsList.stream().anyMatch(c -> c.getShowType().equals(CONDITION_TYPE_C))) {
            return "Y";
        }
        return "N";
    }

    private String requiredCertificationMethod;
}
