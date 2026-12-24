package com.wemakeprice.escrow.common.dto.cart;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.wemakeprice.escrow.common.dto.BaseModel;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderGetDto;
import com.wemakeprice.escrow.common.dto.prod.MartPromotionKind;
import com.wemakeprice.escrow.common.dto.prod.Option;
import com.wemakeprice.escrow.common.dto.prod.Partner;
import com.wemakeprice.escrow.common.dto.prod.Ship;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.mart.adaptor.RemoteBranchType;
import com.wemakeprice.order.OrderableItem;
import com.wemakeprice.order.product.DesiredDelivery;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Created by we on 2017- 2- 14.
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Api(description = "장바구니")
public class Cart extends BaseModel implements OrderableItem {

    @ApiModelProperty(notes = "장바구니통로번호", required = true, position = 1)
    private long cartPathNo;
    @ApiModelProperty(notes = "장바구니번호", required = true, position = 2)
    private long cartNo;
    @ApiModelProperty(notes = "회원일련번호", required = true, position = 3)
    private long mid;
    @ApiModelProperty(notes = "세션아이디", required = true, position = 4)
    private String sessionId;
    @ApiModelProperty(notes = "장바구니순번", required = true, position = 5)
    private long cartSeq;
    @ApiModelProperty(notes = "딜번호")
    private long dealNo;
    @ApiModelProperty(notes = "상품번호", required = true, position = 6)
    private long prodNo;
    @ApiModelProperty(notes = "옵션번호", required = true, position = 7)
    private long optNo;
    @ApiModelProperty(notes = "옵션 depth", position = 8)
    private int depth;
    @ApiModelProperty(notes = "상품텍스트옵션1타이틀", required = true, position = 9)
    private String prodTopt1Title;
    @ApiModelProperty(notes = "상품텍스트옵션2타이틀", required = true, position = 10)
    private String prodTopt2Title;
    @ApiModelProperty(notes = "옵션1타이틀", required = true, position = 11)
    private String topt1Title;
    @ApiModelProperty(notes = "옵션2타이틀", required = true, position = 12)
    private String topt2Title;
    @ApiModelProperty(notes = "옵션1텍스트", required = true, position = 13)
    private String topt1Val;
    @ApiModelProperty(notes = "옵션2텍스트", required = true, position = 14)
    private String topt2Val;
    @ApiModelProperty(notes = "수량", required = true, position = 15)
    private int qty;
    @ApiModelProperty(notes = "상품가격", required = true, position = 16)
    private long salePrice;
    @ApiModelProperty(notes = "선택여부(Y/N)", required = true, position = 17)
    private String selectionYn;
    @ApiModelProperty(notes = "배송정책번호", required = true, position = 17)
    private String shipPolicyNo;
    @ApiModelProperty(notes = "등록일", required = true, position = 19)
    private Date regDt;
    @ApiModelProperty(notes = "변경일", required = true, position = 20)
    private Date chgDt;
    @ApiModelProperty(notes = "회원여부", required = true, position = 21)
    private String memberYn;
    @ApiModelProperty(notes = "상품판매상태(A:판매중,S:품절/판매중지,F:판매종료)", required = true, position = 22)
    private String saleStatus;
    @ApiModelProperty(notes = "옵션여부(Y/N)", required = true, position = 23)
    private String optYn;
    @ApiModelProperty(notes = "텍스트형옵션여부(Y/N)", required = true, position = 24)
    private String txtOptYn;
    @ApiModelProperty(notes = "제휴코드(가격비교,제휴업체를 통해 인입시 생성되는 코드값)", required = true, position = 25)
    private Long affiliateCd;
    @ApiModelProperty(notes = "전시상품명", required = true, position = 26)
    private String prodNm;
    @ApiModelProperty(value = "상품기준 상품판매가", required = true, position = 27)
    private long prodSalePrice;
    @ApiModelProperty(value = "상품판매수량 SUM(옵션별수량)", required = true, position = 28)
    private long salePriceQty;
    @ApiModelProperty(value = "썸네일이미지URL", required = true, position = 29)
    private String imgUrl;
    @ApiModelProperty(value = "대카테고리", required = true, position = 30)
    private Integer lcateCd;
    @ApiModelProperty(value = "중카테고리", required = true, position = 31)
    private Integer mcateCd;
    @ApiModelProperty(value = "소카테고리", required = true, position = 32)
    private Integer scateCd;
    @ApiModelProperty(value = "세카테고리", required = true, position = 33)
    private Integer dcateCd;
    @ApiModelProperty(value = "파트너ID", required = true, position = 34)
    private String partnerId;
    @ApiModelProperty(value = "파트너명", required = true, position = 35)
    private String partnerNm;
    @ApiModelProperty(value = "노출여부(Y:노출,D:비노출-상세접근만가능,N:비노출-상세접근불가", required = true, position = 36)
    private String dispYn;
    @ApiModelProperty(value = "구매제한여부(Y:사용,N:미사용)", required = true, position = 37)
    private String purchaseLimitYn;
    @ApiModelProperty(value = "구매제한 > 타입 (O:1회, P:기간제한)", required = true, position = 38)
    private String purchaseLimitDuration;
    @ApiModelProperty(value = "구매제한 > 일자 - ?일", required = true, position = 39)
    private int purchaseLimitDay;
    @ApiModelProperty(value = "구매제한 > 개수 - ?개", required = true, position = 40)
    private int purchaseLimitCount;
    @ApiModelProperty(value = "최소구매수량", required = true, position = 41)
    private int purchaseMinCount;
    @ApiModelProperty(value = "구매하기요청(PROD:딜(상품상세), CART:장바구니)", required = true, position = 42)
    private String purchaseRequest;
    @ApiModelProperty(value = "딜여부(Y:딜상세접근,N:상품상세접근)", required = true, position = 43)
    private String dealYn;
    @ApiModelProperty(value = "19금 제한여부 (Y:제한사용, N:제한미사용)", required = true, position = 44)
    private String adultLimitYn;
    @ApiModelProperty(notes = "장바구니추가정보", required = true, position = 45)
    private List<CartOption> cartOption = new ArrayList<>();
    @ApiModelProperty(notes = "즉시할인(상품,제휴)정보", required = true, position = 46)
    private List<DiscountOrderGetDto> directProdList;
    @ApiModelProperty(notes = "배송정책", required = true, position = 47)
    private Ship ship;
    @ApiModelProperty(value = "파트너몰정보", required = true)
    private Partner partner;
    @ApiModelProperty(notes = "텍스트옵션타이틀변경여부", required = true, position = 48)
    private boolean prodTxtOptionChangeFlag;
    @ApiModelProperty(value = "전통주 여부 (Y:전통주, N:전통주아님)", required = true, position = 49)
    private String localLiquorYn;
    @ApiModelProperty(notes = "생성일시", required = true, position = 50)
    private Date createDt;
    @ApiModelProperty(notes = "문화비 소득공제 대상상품 여부", required = true, position = 51)
    private boolean cultureCostProdFlag;
    @ApiModelProperty(notes = "판매유형 (NOR:일반, HDN:히든프라이스, BIZ:비즈몰)", required = true, position = 52)
    private String mallType;
    @ApiModelProperty(value = "장바구니제한여부(Y:제한설정,N:제한없음)", position = 53)
    private String cartLimitYn;
    @ApiModelProperty(value = "상품유형 (N:새상품, U:중고, R:리퍼, B:반품(리세일), O:주문제작, E:E티켓, L:지역상품, M:마트상품)", position = 54)
    private String prodType;
    @ApiModelProperty(value = "화면표시브랜드명", position = 55)
    private String displayBrandName;

    @ApiModelProperty(value = "카트구분")
    private CartType cartType;
    @ApiModelProperty(value = "마트구분")
    private String martType;
    @ApiModelProperty(value = "지점번호")
    private String branchId;
    @ApiModelProperty(value = "지점사용여부")
    private String branchUesYn;
    @ApiModelProperty(value = "지점이름")
    private String branchName;
    @ApiModelProperty(value = "지점타입")
    private RemoteBranchType branchType;
    @ApiModelProperty(value = "프로모션 중인 유형 목록")
    private List<MartPromotionKind> activePromotionKinds;
    @ApiModelProperty(value = "업체상품코드")
    private String sellerProdCd;

    public Cart.CartType getCartType() {
        if (cartType == null) {
            return ObjectUtils.isEmpty(branchId) ? Cart.CartType.NORMAL : Cart.CartType.MART;
        } else {
            return cartType;
        }
    }

    /**
     * 장바구니 화면에서 사용함
     **/

    public Cart(long cartNo, long cartSeq) {
        this.cartNo = cartNo;
        this.cartSeq = cartSeq;
    }

    public Cart() {

    }

    public static Cart create(long cartNo, long mid, String sessionId, String selectionYn, Long affiliateCd) {
        Cart cart = new Cart();
        cart.setCartNo(cartNo);
        cart.setMid(mid);
        cart.setSessionId(sessionId);
        cart.setSelectionYn(selectionYn);
        cart.setAffiliateCd(affiliateCd);
        return cart;
    }

    public static Cart create(long cartNo, long mid, String sessionId, String selectionYn, Long affiliateCd, String purchaseRequest, long cartPathNo) {
        Cart cart = Cart.create(cartNo, mid, sessionId, selectionYn, affiliateCd);
        cart.setPurchaseRequest(purchaseRequest);
        cart.setCartPathNo(cartPathNo);
        return cart;
    }

    @Override
    public long getProductNo() {
        return getProdNo();
    }

    @Override
    public int getQuantity() {
        return getCartOption().stream().mapToInt(CartOption::getQty).sum();
    }

    @Override
    public long getSalePrice() {
        return salePrice;
    }

    public long getTotalAmount() {
        if (isOptSelect()) {
            // 상품 optSalePrice에 gsfresh 지점가 적용이 안됨(당일배송은 옵션가 미적용)
            return cartOption.stream()
                    .filter(c -> (StringUtils.isBlank(c.getProdTopt1Title()) && StringUtils.isBlank(c.getSaleStatus()) || !c.isNotSale()))
                    .mapToLong(c -> c.getOptSalePrice() * c.getQty()).reduce(0L, Long::sum);
        }
        // 지점가 포함된 금액
        return prodSalePrice * salePriceQty;
    }

    public void setTextOption(Option option, CartOption cartOption) {
        if ("Y".equals(option.getTxt().getOptUseYn())) {
            //상품에 텍스트옵션 타이틀 저장
            prodTopt1Title = option.getTxt().getOptTitle1();
            prodTopt2Title = option.getTxt().getOptTitle2();
            //텍스트 옵션 변경유무(true:변경,false:미변경)
            if (!EscrowStringUtils.NVL(cartOption.getProdTopt1Title()).equals(cartOption.getTopt1Title())
                    || !EscrowStringUtils.NVL(cartOption.getProdTopt2Title()).equals(cartOption.getTopt2Title())) {
                prodTxtOptionChangeFlag = true;
            }
            //텍스트 옵션 단계 변경 유무.
            if (cartOption.getProdDepth() != cartOption.getDepth()) {
                prodTxtOptionChangeFlag = true;
            }
        }
    }

    public enum CartType {
        NORMAL, MART, WST
    }

    @JsonIgnore
    public long getTotalOriginPrice() {
        return salePrice * salePriceQty;
    }

    @JsonIgnore
    public long getDirectDiscountAmount() {
        if (CollectionUtils.isEmpty(directProdList)) {
            return 0L;
        }
        return directProdList.get(0).getSalePriceDiscount();
    }

    @JsonIgnore
    public long getDiscountedPrice() {
        return getTotalOriginPrice() - getDirectDiscountAmount();
    }

    @JsonIgnore
    public boolean isOptSelect() {
        return "Y".equals(optYn);
    }

    @Deprecated // todo - 모바일 주문서에서 product.hopeDeliveryType 제거 후 삭제 (미사용)
    @JsonIgnore
    public String getHopeDeliveryType() {
        return DesiredDelivery.from(this.ship.getDesiredDelivery()).getHopeDeliveryType();
    }
}
