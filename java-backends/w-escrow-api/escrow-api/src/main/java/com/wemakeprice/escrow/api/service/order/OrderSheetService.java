package com.wemakeprice.escrow.api.service.order;

import static com.wemakeprice.escrow.common.Constants.FREE_INTEREST_USE;
import static com.wemakeprice.escrow.common.Constants.WMP_COMPANY_ADDR1;
import static com.wemakeprice.escrow.common.Constants.WMP_COMPANY_ADDR2;
import static com.wemakeprice.escrow.common.Constants.WMP_COMPANY_ROADADDR1;
import static com.wemakeprice.escrow.common.Constants.WMP_COMPANY_ROADADDR2;
import static com.wemakeprice.escrow.common.Constants.WMP_COMPANY_ZIPCODE;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_COMMON_VALIDATION_50302;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_COMMON_VALIDATION_50304;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_COMMON_VALIDATION_50306;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_COMMON_VALIDATION_50307;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_COMMON_VALIDATION_50308;

import com.google.common.annotations.VisibleForTesting;
import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.mapper.order.CartPathMapper;
import com.wemakeprice.escrow.api.mapper.order.CartPathSelectMapper;
import com.wemakeprice.escrow.api.mapper.order.OrderSelectSlaveMapper;
import com.wemakeprice.escrow.api.service.cart.CartService;
import com.wemakeprice.escrow.api.service.cart.CartSortService;
import com.wemakeprice.escrow.api.service.cart.CartValidationService;
import com.wemakeprice.escrow.api.service.cart.CartProductSortCollection;
import com.wemakeprice.escrow.api.service.common.CommonMngCodeService;
import com.wemakeprice.escrow.api.service.common.CommonShipAddressService;
import com.wemakeprice.escrow.api.service.external.ExternalService;
import com.wemakeprice.escrow.api.service.mart.MartProdValidationService;
import com.wemakeprice.escrow.api.service.order.discount.charge.ChargeDiscountConverter;
import com.wemakeprice.escrow.api.service.point.OrderSheetPointDecider;
import com.wemakeprice.escrow.api.service.user.UserInfoService;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.admin.CardFreeInterest;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.admin.PaymentMethod;
import com.wemakeprice.escrow.common.dto.admin.PaymentPolicyApplyMethod;
import com.wemakeprice.escrow.common.dto.admin.PaymentPolicyMethodResponse;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartCouponPath;
import com.wemakeprice.escrow.common.dto.cart.CartOption;
import com.wemakeprice.escrow.common.dto.cart.CartPath;
import com.wemakeprice.escrow.common.dto.cart.CartRequest;
import com.wemakeprice.escrow.common.dto.cart.CartResponse;
import com.wemakeprice.escrow.common.dto.cart.CartShipPolicyNo;
import com.wemakeprice.escrow.common.dto.cart.SearchType;
import com.wemakeprice.escrow.common.dto.common.MngCode;
import com.wemakeprice.escrow.common.dto.external.AppExamination;
import com.wemakeprice.escrow.common.dto.order.AppPlatform;
import com.wemakeprice.escrow.common.dto.order.Conditions;
import com.wemakeprice.escrow.common.dto.order.OrderBannerManage;
import com.wemakeprice.escrow.common.dto.order.PurchaseProdType;
import com.wemakeprice.escrow.common.dto.order.coupon.CouponDirectDiscountResponse;
import com.wemakeprice.escrow.common.dto.order.manage.OrderSetManage;
import com.wemakeprice.escrow.common.dto.order.production.GlobalPartner;
import com.wemakeprice.escrow.common.dto.payment.MemberCashReceipt;
import com.wemakeprice.escrow.common.dto.payment.PaymentPolicyType;
import com.wemakeprice.escrow.common.dto.payment.Platform;
import com.wemakeprice.escrow.common.dto.payment.RecentlyMemberMethod;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.escrow.common.model.DisplayAreaType;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.escrow.common.util.OrderUtils;
import com.wemakeprice.escrow.support.discount.charge.ChargeDiscountAdaptor;
import com.wemakeprice.green.crypto.CryptoService;
import com.wemakeprice.green.header.WmpHeaders;
import com.wemakeprice.green.util.WmpUserDeviceParserUtils;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.green.web.client.header.UserDeviceInfo;
import com.wemakeprice.green.web.client.header.UserDeviceOsType;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountParam;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.CertificationMethod;
import com.wemakeprice.order.api.v1.ordersheet.discount.DiscountParamConverter;
import com.wemakeprice.order.api.v1.ordersheet.display.RequiredCertificationMethodDecider;
import com.wemakeprice.order.cart.bundle.BundleResult;
import com.wemakeprice.order.cart.bundle.CartBundleService;
import com.wemakeprice.order.create.validator.cashReceipt.CashReceiptType;
import com.wemakeprice.order.discount.coupon.temp.CouponRequestContext;
import com.wemakeprice.order.ordersheet.OrderSheetRequest;
import com.wemakeprice.order.product.PurchaseProdTypeCreator;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * Created by we on 2017- 2- 14.
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class OrderSheetService {

    private final CartPathMapper cartPathMapper;
    private final CartPathSelectMapper cartPathSelectMapper;
    private final OrderSelectSlaveMapper orderSelectSlaveMapper;
    private final SlaveMasterService slaveMasterService;

    private final UserInfoService userInfoService;
    private final CartService cartService;
    private final CartBundleService cartBundleService;
    private final CartSortService cartSortService;
    private final CartValidationService cartValidationService;
    private final OrderCouponService orderCouponService;
    private final OrderPolicyService orderPolicyService;
    private final OrderBannerManageService orderBannerManageService;
    private final OrderMemberExtService orderMemberExtService;
    private final PaymentAdvantageService paymentAdvantageService;
    private final MartProdValidationService martProdValidationService;
    private final CommonMngCodeService commonMngCodeService;
    private final CommonShipAddressService commonShipAddressService;
    private final ExternalService externalService;
    private final CryptoService cryptoService;

    private final EscrowUtils escrowUtils;
    private final ChargeDiscountAdaptor chargeDiscountAdaptor;
    private final OrderSheetPointDecider orderSheetPointDecider;
    private final PurchaseProdTypeCreator purchaseProdTypeCreator;


    /**
     * 주문 대상 상품 정보 조회
     * 스텝 순서 변경 금지.
     */
    public CartResponse selectOrderSheet(OrderSheetRequest request) throws Exception {

        // CartResponse default 값 set
        CartResponse cartResponse = new CartResponse();
        cartResponse.setPlatForm(request.getUserAgentType().toString());
        cartResponse.setChannelId(request.getCart().getAffiliateCd());
        cartResponse.setCouponCount(0); // 쿠폰개수

        /* 주문설정관리(장애) 조회 후 orderSetManage 에 세팅 Map<setCd, setVal> */
        Map<String, String> orderSetManage = this.getOrderSetManage();

        // 1.app 관련 정보 set
        this.setAppInfo(cartResponse, request);

        // 2.주문대상 상품 조회 & set(0.주문설정관리(장애) 조회 후 호출)
        this.selectCartPathListInfoAndValidation(cartResponse, request, orderSetManage);

        // 3.제외될 결제수단 set
        this.setExcludePaymentMethod(cartResponse);

        // 4.우선순위 가장 높은 결제정책 get
        PaymentPolicyApplyMethod paymentPolicyApplyMethod = this.getPaymentPolicyApplyMethod(cartResponse, request.getUserAgentType());

        // 5.주문서 정책 조회 & set
        this.orderPaymentSetting(cartResponse, paymentPolicyApplyMethod);

        // 6.장바구니쿠폰, 카드사즉시할인 조회 & set
        this.selectCartCouponAndCardDiscount(cartResponse, request.getCart(), request.getUserAgentType(), paymentPolicyApplyMethod);

        // 6-1 청구할인 조회
        this.setChargeDiscount(cartResponse, request);

        // 7.결제수단 혜택문구 리스트
        this.orderPaymentAdvantageSetting(cartResponse);

        // 8.회원 주문설정 정보 조회 & set
        this.memberOrderInfoSetting(cartResponse, paymentPolicyApplyMethod);

        // 9.포인트 조회 & set(8.장애 조회 & set 후 호출 해야 함)
        long mid = request.getCart().getMid();
        boolean isDisplayPoint = "Y".equalsIgnoreCase(orderSetManage.get(EscrowUtils.IS_POINT_DISPLAY));
        //todo PC변경범위 발생으로 주문서 개편 이후 진행
        //cartResponse.setIsPoint(orderSheetPointDecider.decideCanUsePoint(isDisplayPoint, mid, paymentPolicyApplyMethod.getIsPoint()) ? Y : N);
        cartResponse.setUserPoint(orderSheetPointDecider.decideUserPoint(isDisplayPoint, mid));


        // 10.결제수단이 없을 경우 메인 페이지로 이동
        if (CollectionUtils.isEmpty(cartResponse.getPaymentMethods())) {
            throw new CartValidationException(CART_COMMON_VALIDATION_50307, CART_COMMON_VALIDATION_50307.getMessage());
        }

        // 11. 주문서 배너 정보 조회 & set
        this.orderBannerSetting(cartResponse, request.getUserAgentType());

        return cartResponse;
    }

    /**
     * App 관련 정보 set
     */
    private void setAppInfo(CartResponse cartResponse, OrderSheetRequest request) {
        cartResponse.setWmpAppName(request.getAppName()); // WeMakePrice
        cartResponse.setOsType("");
        cartResponse.setAppOsVersion(EscrowStringUtils.NVL(request.getAppOsVersion()));

        UserDeviceInfo userDeviceInfo = WmpUserDeviceParserUtils.parse(WmpHeaders.getUserAgent());
        boolean isIos = userDeviceInfo.getUserDeviceOsType() == UserDeviceOsType.IOS;
        // IOS일 경우에만 IOS
        if (isIos) {
            cartResponse.setOsType(UserDeviceOsType.IOS.toString());
        }
    }

    /**
     * 주문대상 상품 정보를 조회
     */
    private void selectCartPathListInfoAndValidation(CartResponse cartResponse, OrderSheetRequest request, Map<String, String> orderSetManage) {
        // 장바구니통로번호
        Cart cart = request.getCart();
        long cartPathNo = cart.getCartPathNo();

        // 회원정보조회
        User user = userInfoService.userInfo(cart.getMid());
        cartResponse.setUser(user);

        // 장바구니 기본정보를 조회
        Cart cartInfo = cartService.selectCartSeed(cart.getMid(), cart.getSessionId(), cart.getCartNo());

        // 고객의 주문상품을 조회
        List<Cart> cartList = this.getCartPathList(cart);

        /* 주문정보 조회전 Validation */
        this.preCartPurchaseValidation(cart, user, cartList, orderSetManage);

        /*
         * 장바구니 상품정렬
         * 1. 상품별 옵션모음
         * 2. 상품API에서 상품정보 Setting
         * 3. 배송정책별 묶음배송 모음
         */
        CartProductSortCollection cartProductSortCollection = cartSortService.getCartProductSortCollection(
            CartRequest.create(cartInfo.getMid(), cart.getAffiliateCd(), request.getUserAgentName(), cart.getSelectionYn(), SearchType.CART), cartList, user.getIsAdult());

        // 묶음배송 Json 형식 생성
        BundleResult bundleResult = cartBundleService.toBundle(cartProductSortCollection.getCarts());

        /* 구매 상품유형 체크 */
        PurchaseProdType purchaseProdType = purchaseProdTypeCreator.create(cartProductSortCollection.getProducts());

        /* 주문서 구매하기 Validation **/
        this.cartPurchaseValidation(cartProductSortCollection.getProducts(), bundleResult.getBundles(), cart, user, cartInfo.getCartNo(), purchaseProdType, cartProductSortCollection.getCarts());

        /* 제 3자 제공동의 리스트 */
        List<Conditions> rtnConditionList = cartProductSortCollection.getRtnConditionList();

        /* cartResponse 설정 */
        this.setCartResponse(cartInfo, user, cartResponse, purchaseProdType);

        /* 개인정보 국외이전 글로벌 파트너 리스트 */
        List<GlobalPartner> globalPartnerList = cartProductSortCollection.getGlobalPartnerList();

        /* 희망배송일 설정 */
        List<String> deliveryAvailableDateList = cartBundleService.getDeliveryAvailableDates(bundleResult.getBundles());

        CertificationMethod requiredCertificationMethod = RequiredCertificationMethodDecider.requiredCertificationMethod(cartResponse.getUser(), cartResponse.getPurchaseProdType());
        cartResponse.setRequiredCertificationMethod(requiredCertificationMethod.name());
        cartResponse.setCartShipPolicyNoList(bundleResult.getBundles());
        cartResponse.setDirectList(cartProductSortCollection.getDiscounts());
        cartResponse.setCartPathNo(cartPathNo);
        cartResponse.setTotalPrice(bundleResult.getSumTotalPrice()); // 총 상품금액
        cartResponse.setTotalShipPrice(bundleResult.getSumShipTotalPrice()); // 배송비 총 금액
        cartResponse.setTotalSalePriceDiscount(cartProductSortCollection.getSumTotalSalePriceDiscount());
        cartResponse.setCartListLength(bundleResult.getTotalItemCount());
        cartResponse.setConditionsList(rtnConditionList);
        cartResponse.setGlobalPartnerList(globalPartnerList);
        cartResponse.setDeliveryAvailableDateList(deliveryAvailableDateList);

        /* 쿠폰팝업 데이타 저장 */
        this.insertCouponPopUpInfo(cartResponse, cartPathNo, cartInfo.getMid(), cartInfo.getSessionId());
        this.updateCartPathOptPrice(cartResponse);
    }

    /**
     * 주문정보 조회전 Validation
     * <p>
     * 1. 개인회원 14미만 회원 주문제한
     * 2. 주문서 조회 Validation
     */
    private void preCartPurchaseValidation(Cart cart, User user, List<Cart> cartList, Map<String, String> orderSetManage) {

        // 개인회원이고 14세 미만일 경우 주문서로 진입전 튕긴다.
        if (cart.getMid() != 0 && "N".equals(user.getBusinessMember())
                && OrderUtils.getAge(user.getBirthDay()) != 999 && OrderUtils.getAge(user.getBirthDay()) < 14) {
            throw new CartValidationException(CART_COMMON_VALIDATION_50304, CART_COMMON_VALIDATION_50304.getMessage());
        }

        // 주문서조회 Validation
        cartValidationService.selectCartValidation(cart.getMid(), cart.getSessionId(), cart.getCartNo(), user.getUserStatus());
    }

    /**
     * 구매하기시 상품 Validation 체크
     * <p>
     * 1. 전통주 사업자 또는 판매업체 구매제한
     * 2. 장바구니 구매하기 Validation
     */
    private void cartPurchaseValidation(List<Prod> prodList, List<CartShipPolicyNo> rtnCartList, Cart cart, User user, long cartNo, PurchaseProdType purchaseProdType, List<Cart> rtnProdOptionList) {

        /* 주문서 진입 불가: 전통주 사업자 또는 판매업체가 구매할 경우 */
        if (purchaseProdType.isLocalLiquor()) {
            if ("Y".equals(user.getBusinessMember())) {
                throw new CartValidationException(CART_COMMON_VALIDATION_50306, CART_COMMON_VALIDATION_50306.getMessage(), new String[]{user.getUserClassify() == 15 ? "사업자" : "판매업체"});
            }
        }

        if ("CART".equals(cart.getPurchaseRequest())) { // 카트에서 구매하기 눌렀을때.
            cartValidationService.purchaseValidationFromCart(prodList, rtnCartList, cart.getSelectionYn(), user, cartNo, purchaseProdType, rtnProdOptionList);
        }

        // 마트상품 이면 validation
        if (StringUtils.isNotEmpty(rtnProdOptionList.get(0).getBranchId())) {
            martProdValidationService.validateZipCodeBranchMapping(user.getBaseShipZipcode(), rtnProdOptionList.get(0).getBranchId());
        }
    }

    /**
     * 주문서 장바구니쿠폰, 카드사즉시할인 조회
     */
    private void selectCartCouponAndCardDiscount(CartResponse cartResponse, Cart cart, UserAgentType userAgentType, PaymentPolicyApplyMethod paymentPolicyApplyMethod) throws Exception {

        // 지역상품 주문시 장바구니쿠폰, 카드사즉시할인 제한
        if (cartResponse.getPurchaseProdType().isContainLocalProd()) {
            return;
        }

        List<DiscountParam> discountParams = DiscountParamConverter.from(cartResponse.getCartShipPolicyNoList());
        CouponRequestContext couponRequestContext = CouponRequestContext.create(
            discountParams, cart.getMid(), cart.getAffiliateCd(), userAgentType, paymentPolicyApplyMethod.getCardPaymentMethodList(), cartResponse.getUser().getUserClassifyType());
        CouponDirectDiscountResponse couponDirectDiscountResponse = orderCouponService.selectOrderCartCouponAndCardDiscount(couponRequestContext);
        cartResponse.setCouponDirectDiscountResponse(couponDirectDiscountResponse);
    }

    /**
     * 결제수단 제외 대상 set
     */
    private void setExcludePaymentMethod(CartResponse cartResponse) {

        // 원더페이 제외(일반 회원만 위메프페이 결제 가능)
        cartResponse.setExistsWonder("N");
        if (!(cartResponse.getMid() > 0 && cartResponse.getUser().getUserClassify() == 10)) {
            cartResponse.setExistsWonder("Y");
        }

        // 휴대폰결제 제외(IOS 심사대상)
        cartResponse.setExistsIos("N");
        boolean isIos = (UserDeviceOsType.IOS.toString()).equals(cartResponse.getOsType());
        int appType = AppPlatform.WMP.getDecideReviewAppKind();
        if (StringUtils.isNotEmpty(cartResponse.getAppOsVersion()) && isIos) {
            AppExamination appExamination = externalService.getAppExamination(appType);
            if (appExamination != null) {
                if ("Y".equals(appExamination.getUseYn()) && cartResponse.getAppOsVersion().equals(appExamination.getAppVer())) {
                    cartResponse.setExistsIos("Y");
                }
            }
        }

        // NPU/RPU 전용상품이 포함되어 있을경우 무통장 결제수단 제외
        if (cartResponse.isExistsNpuRpuProd()) {
            cartResponse.setExceptVBankYn("Y");
        }
    }

    /**
     * 우선순위 가장 높은 결제정책 리턴 (결제정책을 들고 다니기 위함)
     */
    private PaymentPolicyApplyMethod getPaymentPolicyApplyMethod(CartResponse cartResponse, UserAgentType userAgentType) {

        // 장바구니에서 넘어온 상품 , 카테고리를 담는다
        PaymentPolicyMethodResponse paymentPolicyMethodResponse = this.setCartResponseToPaymentPolicy(cartResponse.getCartShipPolicyNoList());
        paymentPolicyMethodResponse.setChannelId(cartResponse.getChannelId());
        paymentPolicyMethodResponse.setExistsIos(cartResponse.getExistsIos());
        paymentPolicyMethodResponse.setExistsWonder(cartResponse.getExistsWonder());
        paymentPolicyMethodResponse.setExceptVBankYn(cartResponse.getExceptVBankYn()); // 무통장 결제수단 제외여부 설정
        paymentPolicyMethodResponse.setPlatform(userAgentType == UserAgentType.PC ? "PC" : "모바일");

        // 우선 순위가 높은 결제 정책을 1개 리턴한다
        return orderPolicyService.selectPaymentPolicyApplyMethodList(paymentPolicyMethodResponse);
    }

    /**
     * 주문서 정책 세팅
     */
    private void orderPaymentSetting(CartResponse cartResponse, PaymentPolicyApplyMethod paymentPolicyApplyMethod) throws Exception {
        // 포인트사용가능
        cartResponse.setIsPoint(paymentPolicyApplyMethod.getIsPoint());
        // 할부사용가능
        cartResponse.setIsInstallment(paymentPolicyApplyMethod.getIsInstallment());
        // 장바구니에서 사용하는 정책이지만...
        cartResponse.setIsComment(paymentPolicyApplyMethod.getIsComment());
        // 무이자지원여부
        cartResponse.setIsFreeInterest(paymentPolicyApplyMethod.getIsFreeInterest());
        // 우선순위정책 세팅
        cartResponse.setPaymentMethods(paymentPolicyApplyMethod.getPaymentMethod());
        // 결제정책 구분
        cartResponse.setPaymentPolicyType(PaymentPolicyType.findByCode(paymentPolicyApplyMethod.getPpolicyType()));
        // 현금영수증 미발급 여부 셋팅
        cartResponse.setNoCashReceipt(cartResponse.getPurchaseProdType().isNoCashReceipt());

        // 공통코드(환불은행)
        MngCode mngCode = new MngCode();
        mngCode.setGmcCd("bank");
        mngCode.setUseYn("Y");
        cartResponse.setRefundCodeList(commonMngCodeService.selectMngCodeByGmcCd(mngCode));
        // 무이자할부 설정
        this.setFreeInterest(paymentPolicyApplyMethod);
    }

    /**
     * 결제정책 리스트를 담기 위해 카테고리를 구성한다
     */
    private PaymentPolicyMethodResponse setCartResponseToPaymentPolicy(List<CartShipPolicyNo> prodInfo) {

        // 장바구니에서 넘어온 상품 , 카테고리를 담는다
        List<Long> prodNoList = new ArrayList<>();
        List<Integer> lCateList = new ArrayList<>();
        List<Integer> mCateList = new ArrayList<>();
        List<Integer> sCateList = new ArrayList<>();
        List<Integer> dCateList = new ArrayList<>();
        for (CartShipPolicyNo cartShipPolicyNo : prodInfo) {
            for (Cart cart : cartShipPolicyNo.getCartList()) {
                prodNoList.add(cart.getProdNo());
                lCateList.add(cart.getLcateCd());
                mCateList.add(cart.getMcateCd());
                sCateList.add(cart.getScateCd());
                dCateList.add(cart.getDcateCd());
            }
        }

        PaymentPolicyMethodResponse paymentPolicyMethodResponse = new PaymentPolicyMethodResponse();
        paymentPolicyMethodResponse.setProdNoList(prodNoList);
        paymentPolicyMethodResponse.setLcateList(lCateList);
        paymentPolicyMethodResponse.setMcateList(mCateList);
        paymentPolicyMethodResponse.setScateList(sCateList);
        paymentPolicyMethodResponse.setDcateList(dCateList);

        return paymentPolicyMethodResponse;
    }

    /**
     * 주문서 쿠폰대상 상품정보 저장
     */
    private void insertCouponPopUpInfo(CartResponse cartResponse, long cartPathNo, long mid, String sessionId) {

        cartPathMapper.deleteCartCouponPath(cartPathNo, mid, sessionId);

        List<CartCouponPath> cartCouponPathList = new ArrayList<>();
        for (CartShipPolicyNo cartShipPolicyNo : cartResponse.getCartShipPolicyNoList()) {
            for (Cart cart : cartShipPolicyNo.getCartList()) {
                CartCouponPath cartCouponPath = new CartCouponPath();
                cartCouponPath.setCartPathNo(cartPathNo);
                cartCouponPath.setMid(cartResponse.getMid());
                cartCouponPath.setSessionId(cartResponse.getSessionId());
                cartCouponPath.setProdNo(cart.getProdNo());
                cartCouponPath.setProdNm(cart.getProdNm());
                cartCouponPath.setImgUrl(cart.getImgUrl());
                cartCouponPath.setLcateCd(cart.getLcateCd());
                cartCouponPath.setMcateCd(cart.getMcateCd());
                cartCouponPath.setScateCd(cart.getScateCd());
                cartCouponPath.setDcateCd(cart.getDcateCd());
                cartCouponPath.setSalePrice(cart.getSalePrice());
                cartCouponPath.setSalePriceQty(cart.getSalePriceQty());
                cartCouponPath.setShipPolicyNo(cart.getShip().getShipPolicyNo());
                cartCouponPath.setShipFee(cart.getShip().getShipFee());
                cartCouponPath.setShipType(cart.getShip().getShipType());
                cartCouponPath.setFreeCondition(cart.getShip().getFreeCondition());
                cartCouponPath.setBundleKind(cart.getShip().getBundleKind());
                cartCouponPath.setPrepaymentYn(cart.getShip().getPrepaymentYn());
                cartCouponPath.setDiffYn(cart.getShip().getDiffYn());
                cartCouponPath.setDiffCount(cart.getShip().getDiffCount());
                cartCouponPath.setShipSalePrice(cartShipPolicyNo.getShipSalePrice());
                cartCouponPath.setProdType(cart.getProdType());
                cartCouponPath.setTotalAmount(cart.getTotalAmount());

                cartCouponPathList.add(cartCouponPath);
            }
        }

        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("cartCouponList", cartCouponPathList);
        cartPathMapper.insertCartCouponPath(paramMap);
    }

    /**
     * 장애 관련 조회
     */
    private Map<String, String> getOrderSetManage() {
        List<String> setCdList = new ArrayList<>();
        setCdList.add(EscrowUtils.IS_POINT_DISPLAY); // 포인트 장애 발생시 포인트 화면을 없애준다

        Map<String, String> orderSetManage = new HashMap<>();
        List<OrderSetManage> orderSetManageList = escrowUtils.getOrderSetManageList(setCdList);
        for (OrderSetManage resultOrderSetManage : orderSetManageList) {
            orderSetManage.put(resultOrderSetManage.getSetCd(), resultOrderSetManage.getSetVal());
        }

        return orderSetManage;
    }

    /**
     * 결제 수단 혜택 문구 조회
     */
    private void orderPaymentAdvantageSetting(CartResponse cartResponse) throws Exception {

        String platform;
        if (UserAgentType.APP.name().equals(cartResponse.getPlatForm()) || UserAgentType.MWEB.name().equals(cartResponse.getPlatForm())) {
            platform = Platform.MOBILE.name();
        } else {
            platform = Platform.PC.name();
        }

        cartResponse.setPaymentAdvantageList(paymentAdvantageService.selectPaymentAdvantage(platform));
    }

    /**
     * 회원 주문설정 정보 조회 & set
     */
    private void memberOrderInfoSetting(CartResponse cartResponse, PaymentPolicyApplyMethod paymentPolicyApplyMethod) throws Exception {

        long mid = cartResponse.getMid();
        if (mid <= 0) {
            return;
        }

        // 현금영수증 정보 세팅
        cartResponse.setMemberCashReceipt(this.getMemberCashReceipt(mid));
        // 최근결제수단 정보 세팅
        cartResponse.setRecentlyMemberMethod(this.getRecentlyMemberMethod(mid));

        // 티켓/지역상품 존재하는경우, 최근배송메시지 설정제외
        if (!(cartResponse.getPurchaseProdType().isContainLocalProd() || cartResponse.getPurchaseProdType().isContainTicket())) {
            // 회원 확장 정보(최근배송 메세지) 셋팅
            cartResponse.setOrderMemberExtInfo(orderMemberExtService.getOrderMemberExtInfo(mid));
        }

        // 결제정책 타입이 상품권인 경우 기본배송지 정보를 주문자 정보로 변경
        if (PaymentPolicyType.GIFT_CARD.getCode().equals(paymentPolicyApplyMethod.getPpolicyType())
                && (cartResponse.getPurchaseProdType().isContainTicket() || cartResponse.getPurchaseProdType().isContainLocalProd())) {
            cartResponse.getUser().setReceiverName(cartResponse.getUser().getUserName());
            cartResponse.getUser().setShipMobileNo(cartResponse.getUser().getMobile());
        }
    }

    /**
     * 현금영수증 정보 조회
     */
    private MemberCashReceipt getMemberCashReceipt(long mid) {
        MemberCashReceipt memberCashReceipt;
        try {
            memberCashReceipt = orderSelectSlaveMapper.selectSlaveMemberCashReceipt(mid);
            // 요청타입이 휴대폰 인 경우 복호화
            if (memberCashReceipt != null && CashReceiptType.M.name().equals(memberCashReceipt.getCashReceiptType())) {
                memberCashReceipt.setCashReceiptNo(cryptoService.decryptMobile(memberCashReceipt.getCashReceiptNo()));
            }

        } catch (Exception e) {
            log.error("[getMemberCashReceipt] 현금영수증 정보 조회 실패 : m_id => {}", mid, e);
            memberCashReceipt = new MemberCashReceipt();
        }
        return memberCashReceipt;
    }

    /**
     * 최근 결제 수단 조회
     */
    private RecentlyMemberMethod getRecentlyMemberMethod(long mid) {
        RecentlyMemberMethod recentlyMemberMethod;
        try {
            recentlyMemberMethod = orderSelectSlaveMapper.selectSlaveRecentlyMemberMethod(mid);
        } catch (Exception e) {
            log.error("[getMemberCashReceipt] 최근결제수단 정보 조회 실패", e);
            recentlyMemberMethod = new RecentlyMemberMethod();
        }
        return recentlyMemberMethod;
    }

    /**
     * 고객의 주문상품을 조회
     */
    private List<Cart> getCartPathList(Cart cart) {
        List<Cart> cartList = cartPathSelectMapper.selectCartPathList(cart.getMid(), cart.getSessionId(), cart.getCartPathNo(), cart.getCartNo());
        // 주문가능한 상품이 없음
        if (CollectionUtils.isEmpty(cartList)) {
            throw new CartValidationException(CART_COMMON_VALIDATION_50302, CART_COMMON_VALIDATION_50302.getMessage());
        }

        Date compareDate = DateTimeUtils.addMinutes(DateTimeUtils.getCurrentDate(), Constants.CART_PATH_SEED_INTERVAL_MINUTE);
        boolean isOrderLimit = cartList.stream()
            .anyMatch(p -> p.getCreateDt().getTime() < compareDate.getTime());

        if (isOrderLimit) {
            throw new CartValidationException(CART_COMMON_VALIDATION_50308, CART_COMMON_VALIDATION_50308.getMessage());
        }

        return cartList;
    }

    /**
     * 주문 상품정보 설정
     */
    private void setCartResponse(Cart cartInfo, User user, CartResponse cartResponse, PurchaseProdType purchaseProdType) {

        // 성인상품 제한여부 설정
        cartResponse.setAdultLimitYn(purchaseProdType.isAdultLimit() ? "Y" : "N");

        // 전통주 여부 설정
        cartResponse.setLocalLiquorYn(purchaseProdType.isLocalLiquor() ? "Y" : "N");

        // 안심번호 사용 여부 설정. 안심번호 사용 노출 여부 N 상품 포함
        // 마트상품이면 안심번호 사용여부 설정 안함.
        cartResponse.setDisplaySafetyNumber(true);
        if (purchaseProdType.isContainSafetyNumberNonDisp() || purchaseProdType.isContainMartProd()) {
            cartResponse.setDisplaySafetyNumber(false);
        }

        // e티켓/지역 상품주문시 사용자 배송지 정보 없을경우 위메프회사 주소로 설정
        if (purchaseProdType.isContainTicket() || purchaseProdType.isContainLocalProd()) {
            if (StringUtils.isEmpty(user.getAddr1()) || StringUtils.isEmpty(user.getAddr2())) {
                user.setZipcode(WMP_COMPANY_ZIPCODE);
                user.setAddr1(WMP_COMPANY_ADDR1);
                user.setAddr2(WMP_COMPANY_ADDR2);
                user.setRoadNmAddr1(WMP_COMPANY_ROADADDR1);
                user.setRoadNmAddr2(WMP_COMPANY_ROADADDR2);

                cartResponse.setUser(user);
            }
        }
        cartResponse.setCartNo(cartInfo.getCartNo());
        cartResponse.setMid(cartInfo.getMid());
        cartResponse.setSessionId(cartInfo.getSessionId());
        cartResponse.setPersonalOverseaFlag(purchaseProdType.isPersonalOversea());
        cartResponse.setExistsNpuRpuProd(purchaseProdType.isContainNpuRpu());  // npu/rpu 전용상품 포함여부 설정

        // 배송정보 노출
        // 티켓/지역 상품 포함된경우 배송정보 미노출
        cartResponse.setDisplayShipAddr(!(purchaseProdType.isContainTicket() || purchaseProdType.isContainLocalProd()));

        // 도서산간제외 배송 포함여부 설정
        cartResponse.setShipAreaNoMountainIslandYn(purchaseProdType.isShipAreaNoMountainIsland() ? "Y" : "N");

        // E티켓/지역 상품 주문이 아니면서 우편번호가 존재하는경우 배송지유형 체크
        if (!(purchaseProdType.isContainTicket() || purchaseProdType.isContainLocalProd()) && StringUtils.isNotEmpty(user.getBaseShipZipcode())) {
            // 기본배송지 우편번호로 배송지역유형 조회
            cartResponse.setShipAreaType(commonShipAddressService.getShipAreaType(user.getMid(), user.getBaseShipZipcode()));
        }

        // 마트상품일경우
        if (purchaseProdType.isContainMartProd()) {
            cartResponse.setBranchName(cartInfo.getBranchName());
        }

        // 구매상품 상품유형 정보설정
        cartResponse.setPurchaseProdType(purchaseProdType);
    }

    /**
     * 주문서 배너 정보 조회 & set
     */
    //TODO orderBannerManageService 에 위임후 return type OrderBannerManage
    private void orderBannerSetting(CartResponse cartResponse, UserAgentType userAgentType) {
        Map<String, OrderBannerManage> orderBannerManageMap = new HashMap<>();

        List<OrderBannerManage> banners = orderBannerManageService.getOrderSheetBannerInfo(userAgentType.toString());
        banners.stream()
            .collect(Collectors.groupingBy(OrderBannerManage::getDisplayArea))
            .forEach((area, bannerList) -> orderBannerManageMap.put(area, bannerList.get(0)));

        cartResponse.setOrderBannerManageMap(orderBannerManageMap);

        // escrow-web 바인딩
        for (OrderBannerManage banner : banners) {
            if (DisplayAreaType.ORDER_SHEET.name().equals(banner.getDisplayArea())) {
                cartResponse.setOrderBannerManage(banner);
            }
        }
    }

    /**
     * 무이자할부 설정
     */
    @Deprecated
    private void setFreeInterest(PaymentPolicyApplyMethod paymentPolicyApplyMethod) {
        // 무이자 지원하는 경우
        if (!FREE_INTEREST_USE.equals(paymentPolicyApplyMethod.getIsFreeInterest()) || CollectionUtils.isEmpty(paymentPolicyApplyMethod.getPaymentMethod())) {
            return;
        }

        List<PaymentMethod> paymentMethodList = paymentPolicyApplyMethod.getPaymentMethod();
        boolean isCardMethod = paymentMethodList.stream()
            .anyMatch(p -> ParentMethodCd.CARD.getName().equals(p.getParentMethodCd()));

        // 신용카드 결제수단이 존재하고
        if (!isCardMethod) {
            return;
        }

        // 신용카드 무이자할부 정보가 존재하고
        List<CardFreeInterest> cardFreeInterestList = slaveMasterService.getAllCardFreeInterest(DateTimeUtils.getCurrentYyyymm() + "01");
        if (CollectionUtils.isEmpty(cardFreeInterestList)) {
            return;
        }

        // 할부개월수 설정
        for (PaymentMethod paymentMethod : paymentMethodList) {
            if (!ParentMethodCd.CARD.getName().equals(paymentMethod.getParentMethodCd())) {
                continue;
            }

            for (CardFreeInterest cardFreeInterest : cardFreeInterestList) {
                // 무이자할부개월수가 존재하면 설정
                if (paymentMethod.getMethodCd().equals(cardFreeInterest.getMethodCd())) {
                    paymentMethod.setWmpCardFree(cardFreeInterest.getWmpInterset());
                    break;
                }
            }
        }
    }

    private static void getCartPath(Cart cart, List<CartPath> cartPaths) {
        for (CartOption cartOption : cart.getCartOption()) {
            CartPath cartOptPath = CartPath.createWithOptPrice(cart.getProdNo(), cartOption.getOptNo(), cartOption.getOptPrice());
            cartPaths.add(cartOptPath);
        }
    }

    @VisibleForTesting
    public CartResponse selectOrderSheet(Cart cart, UserAgentType userAgentType, String appOsVersion, String appName) throws Exception {
        OrderSheetRequest orderSheetRequest = new OrderSheetRequest();
        orderSheetRequest.setCart(cart);
        orderSheetRequest.setUserAgentType(userAgentType);
        orderSheetRequest.setAppOsVersion(appOsVersion);
        orderSheetRequest.setAppName(appName);

        return selectOrderSheet(orderSheetRequest);
    }

    @VisibleForTesting
    void setChargeDiscount(CartResponse cartResponse, OrderSheetRequest request) throws Exception {

        // 청구할인 대상 채널 ID가 존재하면서, 회원, 상품 1개인경우
        if (StringUtils.isNotBlank(request.getDirectChannelId()) && cartResponse.getCartListLength() == 1 && cartResponse.getMid() > 0) {
            long prodNo = cartResponse.getCartShipPolicyNoList().stream()
                .flatMap(cartShipPolicyNo -> cartShipPolicyNo.getCartList().stream())
                .map(Cart::getProdNo)
                .findFirst().orElse(0L);

            cartResponse.setChargeDiscountList(ChargeDiscountConverter.toChargeDiscount(chargeDiscountAdaptor.getChargeDiscount(prodNo, request.getDirectChannelId())));
        }
    }

    @VisibleForTesting
    void updateCartPathOptPrice(CartResponse cartResponse) {
        List<CartPath> cartPaths = new ArrayList<>();
        cartResponse.getCartShipPolicyNoList().stream()
            .flatMap(policy -> policy.getCartList().stream())
            .filter(c -> CollectionUtils.isNotEmpty(c.getCartOption()))
            .forEach(cart -> getCartPath(cart, cartPaths));

        if (CollectionUtils.isNotEmpty(cartPaths)) {
            cartPathMapper.updateCartPathOptPrice(cartResponse.getCartPathNo(), cartPaths);
        }
    }
}
