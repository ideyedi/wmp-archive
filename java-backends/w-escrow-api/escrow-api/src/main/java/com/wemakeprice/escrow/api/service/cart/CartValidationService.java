package com.wemakeprice.escrow.api.service.cart;

import static com.wemakeprice.escrow.common.Constants.CART_SESSION_ID_LENGTH;
import static com.wemakeprice.escrow.common.ProdConstants.E_TICKET_PROD_PURCHASE_LIMIT_COUNT;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_CART_MID_NOT_EXIST;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_CART_NO_NOT_EXIST;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_CART_SESSION_NOT_EXIST;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_COMMON_VALIDATION_50300;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_COMMON_VALIDATION_50301;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_COMMON_VALIDATION_JSON_503001;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_NO_DIFFERENT;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_PURCHASE_VALIDATION_50100;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_PURCHASE_VALIDATION_50200;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_PURCHASE_VALIDATION_50201;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_PURCHASE_VALIDATION_50202;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_PURCHASE_VALIDATION_50203;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_PURCHASE_VALIDATION_50204;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_PURCHASE_VALIDATION_50205;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_PURCHASE_VALIDATION_50206;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_PURCHASE_VALIDATION_50207;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_PURCHASE_VALIDATION_50208;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_PURCHASE_VALIDATION_50209;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_PURCHASE_VALIDATION_50210;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_PURCHASE_VALIDATION_50211;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_PURCHASE_VALIDATION_50212;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_PURCHASE_VALIDATION_50213;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_PURCHASE_VALIDATION_50214;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_PURCHASE_VALIDATION_50215;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_PURCHASE_VALIDATION_50222;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_PURCHASE_VALIDATION_50223;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_VALIDATION_80011;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_VALIDATION_80013;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_VALIDATION_80015;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_VALIDATION_80016;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50017;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50047;
import static com.wemakeprice.order.LogMarker.VALIDATION_FAIL;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.mapper.order.CartMapper;
import com.wemakeprice.escrow.api.mapper.order.CartValidationMapper;
import com.wemakeprice.escrow.api.mapper.order.StockMapper;
import com.wemakeprice.escrow.api.service.mart.MartProdValidationService;
import com.wemakeprice.escrow.api.service.user.UserHelper;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.cart.CartRequest;
import com.wemakeprice.escrow.common.dto.cart.CartSave;
import com.wemakeprice.escrow.common.dto.cart.CartShipPolicyNo;
import com.wemakeprice.escrow.common.dto.cart.PurchaseLimitDuration;
import com.wemakeprice.escrow.common.dto.order.PurchaseProdType;
import com.wemakeprice.escrow.common.dto.prod.Basic;
import com.wemakeprice.escrow.common.dto.prod.Option;
import com.wemakeprice.escrow.common.dto.prod.OptionSel;
import com.wemakeprice.escrow.common.dto.prod.OptionSelValue;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.prod.Sale;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.dto.stock.StockSell;
import com.wemakeprice.escrow.common.dto.user.BlackUserInfo;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import com.wemakeprice.escrow.common.util.ProdAdditionUtils;
import com.wemakeprice.order.LogMarker;
import com.wemakeprice.order.product.ProductType;
import com.wemakeprice.order.product.Products;
import com.wemakeprice.order.product.PurchaseLimitDurationType;
import com.wemakeprice.order.product.SaleStatus;
import com.wemakeprice.order.user.BlackUserFilter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

/**
 * Created by we on 2017- 2- 14.
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class CartValidationService {

    private final CartMapper cartMapper;
    private final StockMapper stockMapper;
    private final CartValidationMapper cartValidationMapper;

    private final PurchaseValidationService purchaseValidationService;
    private final MartProdValidationService martProdValidationService;
    private final BlackUserFilter blackUserFilter;


    /**
     * 장바구니 공통 Validation
     * CartNo, SessionId, mid 검증
     */
    public void commonCartValidation(long cartNo, String sessionId, long mid) {

        // 장바구니 번호 필수
        if (cartNo <= 0) {
            throw new CartValidationException(CART_CART_NO_NOT_EXIST, CART_CART_NO_NOT_EXIST.getMessage());
        }
        // 세션 ID 필수
        if (ObjectUtils.isEmpty(sessionId) || sessionId.length() > CART_SESSION_ID_LENGTH) {
            throw new CartValidationException(CART_CART_SESSION_NOT_EXIST, CART_CART_SESSION_NOT_EXIST.getMessage());
        }
        // mid >= 0 이어야 함. 0: 비회원
        if (mid < 0) {
            throw new CartValidationException(CART_CART_MID_NOT_EXIST, CART_CART_MID_NOT_EXIST.getMessage());
        }
    }

    /**
     * 장바구니조회 Validation
     */
    public void selectCartValidation(long mid, String sessionId, long cartNo, Integer userStatus) {

        this.commonCartValidation(cartNo, sessionId, mid);

        // 회원일 경우 회원의 상태를 조회
        if (mid > 0) {
            // 로그인 -> 비로그인
            if (UserHelper.isNotMember(mid)) {
                throw new CartValidationException(CART_COMMON_VALIDATION_50301, CART_COMMON_VALIDATION_50301.getMessage());
            }
            // 회원상태 3:탈퇴, 4:탈퇴완료
            if (userStatus == 3 || userStatus == 4) {
                throw new CartValidationException(CART_COMMON_VALIDATION_50300, CART_COMMON_VALIDATION_50300.getMessage());
            }
        }
    }

    public void selectMartValidation(CartRequest cartRequest, Cart cartSeedInfo) {
        // 저장된 장바구니번호와 조회한 장바구니 번호가 동일한지 체크
        // 2개의 정보가 다를경우는 Exception 발생 (타인정보 노출 방지용)
        if (cartSeedInfo.getCartNo() != cartRequest.getCartNo()) {
            throw new CartValidationException(CART_NO_DIFFERENT, CART_NO_DIFFERENT.getMessage());
        }
    }

    /**
     * 장바구니저장 검증
     */
    public void saveCartProdValidation(CartSave cartSave, List<Prod> prodList) {
        // 저장하는 상품에 장바구니제한 여부 값을 가져온다. - 장바구니 머지일 경우에 수행
        if ("M".equals(cartSave.getProdDetailSaveYn())) {
            if (prodList.isEmpty()) {
                throw new CartValidationException(PROD_VALIDATION_50017, PROD_VALIDATION_50017.getMessage());
            }
            cartSave.setCartLimitYn(prodList.get(0).getSale().getBasketLimitYn());
            log.info(VALIDATION_FAIL, "장바구니 merge - cartLimitYn:{}", prodList.get(0).getSale().getBasketLimitYn());
        }

        // 장바구니 담기위한 기본 정합성 검사 #1
        if (cartSave.getCartNo() <= 0 || CollectionUtils.isEmpty(cartSave.getCartOptionSave())) {
            throw new CartValidationException(CART_CART_NO_NOT_EXIST, CART_CART_NO_NOT_EXIST.getMessage());
        }
        if (!"N".equals(cartSave.getSelectionYn()) && !"Y".equals(cartSave.getSelectionYn())) {
            throw new CartValidationException(CART_VALIDATION_80011, CART_VALIDATION_80011.getMessage());
        }
        if (cartSave.getProdNo() <= 0) {
            throw new CartValidationException(CART_VALIDATION_80013, CART_VALIDATION_80013.getMessage());
        }
    }

    public void saveCartValidation(CartSave cartSave) {
        // 장바구니 담기위한 정합성 검사 #2
        if (ObjectUtils.isEmpty(cartSave.getSessionId()) || cartSave.getSessionId().length() > CART_SESSION_ID_LENGTH) {
            throw new CartValidationException(CART_CART_SESSION_NOT_EXIST, CART_CART_SESSION_NOT_EXIST.getMessage());
        }

        // 옵션 정보 검증
        if (!CollectionUtils.isEmpty(cartSave.getCartOptionSave())) {
            for (CartOptionSave option : cartSave.getCartOptionSave()) {
                saveCartOptionValidation(option);
            }
        }
    }

    /**
     * 옵션저장 검증
     */
    public void saveCartOptionValidation(CartOptionSave cartOptionSave) {
        if (cartOptionSave.getOptNo() <= 0) {
            throw new CartValidationException(CART_VALIDATION_80015, CART_VALIDATION_80015.getMessage());
        }
        if (cartOptionSave.getQty() <= 0) {
            throw new CartValidationException(CART_VALIDATION_80016, CART_VALIDATION_80016.getMessage());
        }
    }

    /**
     * 장바구니 구매하기
     */
    public void updateCartSelection(CartSave cartSave) {
        // 장바구니 구매하기 필수 조건 체크
        if (cartSave.getCartNo() <= 0) {
            throw new CartValidationException(CART_COMMON_VALIDATION_JSON_503001, CART_COMMON_VALIDATION_JSON_503001.getMessage());
        }
        if (ObjectUtils.isEmpty(cartSave.getSessionId())) {
            throw new CartValidationException(CART_COMMON_VALIDATION_JSON_503001, CART_COMMON_VALIDATION_JSON_503001.getMessage());
        }
        if (cartSave.getMid() < 0) {
            throw new CartValidationException(CART_COMMON_VALIDATION_JSON_503001, CART_COMMON_VALIDATION_JSON_503001.getMessage());
        }
    }

    /**
     * 주문서조회 관련 Validation
     */
    public void purchaseValidationFromCart(List<Prod> prodList, List<CartShipPolicyNo> rtnCartList, String selectionYn, User user, long cartNo, PurchaseProdType purchaseProdType, List<Cart> rtnProdOptionList) {
        if (CollectionUtils.isEmpty(rtnProdOptionList)) {
            throw new CartValidationException(PROD_VALIDATION_50047, PROD_VALIDATION_50047.getMessage());
        }

        // 장바구니 구매하기 Validation
        long salePriceQty = rtnProdOptionList.stream()
            .mapToLong(Cart::getSalePriceQty)
            .sum();

        long mid = user.getMid();

        // (회원) 블랙컨슈머 구매제한 체크
        this.purchaseRestrictValidation(user, CART_PURCHASE_VALIDATION_50213);

        // (주문단위 검증) 구매상품타입 기준 상품검증
        this.cartPurchaseOrderValidation(prodList, purchaseProdType, mid, salePriceQty);

        // (상품단위 검증)
        this.validateCartProd(prodList, rtnCartList, user, cartNo);

        validateMartProduct(prodList, rtnProdOptionList);
    }

    private void validateCartProd(List<Prod> prodList, List<CartShipPolicyNo> rtnCartList, User user, long cartNo) {
        if (CollectionUtils.isEmpty(prodList)) {
            return;
        }

        Map<String, List<CartOptionSave>> prodOptionMap = new HashMap<>();
        for (CartShipPolicyNo cartShipPolicyNo : rtnCartList) {
            for (Cart tempCart : cartShipPolicyNo.getCartList()) {
                String prodNo = Long.toString(tempCart.getProdNo());

                List<CartOptionSave> targetCartOptionSaveList = tempCart.getCartOption().stream()
                    .map(sourceCartOption -> {
                        CartOptionSave targetCartOptionSave = new CartOptionSave();
                        BeanUtils.copyProperties(sourceCartOption, targetCartOptionSave);

                        return targetCartOptionSave;
                    })
                    .collect(Collectors.toList());

                prodOptionMap.put(prodNo, targetCartOptionSaveList);
            }
        }

        for (Prod prod : prodList) {
            Basic basic = prod.getBasic();
            Sale sale = prod.getSale();

            // 상품 상태 검증
            this.prodStatusValidation(basic);

            // 4.장바구니 제한 상품 포함
            if ("Y".equals(sale.getBasketLimitYn()) && prodList.size() > 1) {
                // 장바구니 제한 상품을 삭제처리 한다.
                prodList.forEach(subProd -> {
                    if ("Y".equals(subProd.getSale().getBasketLimitYn())) {
                        log.info(LogMarker.CART, "장바구니 제한 상품 삭제 -  prodNo:{}", subProd.getBasic().getProdNo());
                        cartMapper.deleteCartLimitProd(cartNo, subProd.getBasic().getProdNo());
                    }
                });

                throw new CartValidationException(CART_PURCHASE_VALIDATION_50200, CART_PURCHASE_VALIDATION_50200.getMessage(), basic.getProdNo());
            }

            /* 옵션관련 제약 사항 체크 **/
            List<CartOptionSave> cartOptionSaveList = prodOptionMap.get(Long.toString(basic.getProdNo()));
            this.cartOptionValidation(prod, cartOptionSaveList, cartNo);

            int totProdQty = cartOptionSaveList.stream()
                .mapToInt(CartOptionSave::getQty)
                .sum();

            this.cartProdPurchaseValidation(prod, user.getMid(), totProdQty, cartOptionSaveList.get(0), cartNo);

            // 구매하기 공통 validation
            purchaseValidationService.commonPurchaseValidation(prod, cartOptionSaveList, "", cartNo, user);
        }
    }

    private void prodStatusValidation(Basic basic) {
        // 1.상품-(비노출-상세접근불가)
        if ("N".equals(basic.getDispYn())) {
            throw new CartValidationException(CART_PURCHASE_VALIDATION_50201, CART_PURCHASE_VALIDATION_50201.getMessage(), basic.getProdNo());
        }
        // 2.상품상태='판매종료'
        if (SaleStatus.CLOSE.getCode().equals(basic.getSaleStatus())) {
            throw new CartValidationException(CART_PURCHASE_VALIDATION_50202, CART_PURCHASE_VALIDATION_50202.getMessage(), basic.getProdNo());
        }
        // 3.상품상태='판매중지', 6.상품의 판매상태='품절'
        if (SaleStatus.STOP.getCode().equals(basic.getSaleStatus())) {
            throw new CartValidationException(CART_PURCHASE_VALIDATION_50203, CART_PURCHASE_VALIDATION_50203.getMessage(), basic.getProdNo());
        }
    }

    void validateMartProduct(List<Prod> prodList, List<Cart> rtnProdOptionList) {
        // 마트상품 실시간재고체크
        Products products = Products.create(prodList);
        if (products.containMartProduct()) {
            String branchId = rtnProdOptionList.get(0).getBranchId();
            martProdValidationService.invalidStock(products, rtnProdOptionList, branchId);
        }
    }

    /**
     * (주문단위 검증) 구매상품타입 기준 상품검증
     */
    void cartPurchaseOrderValidation(List<Prod> prodList, PurchaseProdType purchaseProdType, long mid, long salePriceQty) {
        /* 문화비 소득공제 상품이 포함된 경우*/
        if (ProdAdditionUtils.hasCultureWithNormalProducts(prodList)) {
            // 대상/비대상 합주문 시 진입불가
            throw new CartValidationException(CART_PURCHASE_VALIDATION_50214, CART_PURCHASE_VALIDATION_50214.getMessage());
        }

        /* 지역상품이 포함된 경우 */
        if (purchaseProdType.isContainLocalProd()) {
            // 비회원 진입불가
            if (mid <= 0) {
                throw new CartValidationException(CART_PURCHASE_VALIDATION_50215, CART_PURCHASE_VALIDATION_50215.getMessage());
            }
            // 지역상품 단독주문이 아니면 진입불가
            boolean onlyLocalProdOrder = prodList.stream()
                .allMatch(p -> ProductType.LOCAL.getCode().equals(p.getBasic().getProdType()));
            if (!onlyLocalProdOrder) {
                throw new CartValidationException(CART_PURCHASE_VALIDATION_50222, CART_PURCHASE_VALIDATION_50222.getMessage());
            }
            // 구매 상품 개수 총 합이 30개가 넘으면 진입불가
            if (salePriceQty > E_TICKET_PROD_PURCHASE_LIMIT_COUNT) {
                throw new CartValidationException(CART_PURCHASE_VALIDATION_50223, CART_PURCHASE_VALIDATION_50223.getMessage());
            }
        }
    }

    /**
     * 장바구니 구매하기 상품관련 Validation
     */
    private void cartProdPurchaseValidation(Prod prod, long mid, int totProdQty, CartOptionSave cartOptionSave, long cartNo) {

        Sale sale = prod.getSale();

        /* 구매수량 체크 */
        // 8.총 구매수량 < 상품의 최소구매수량
        if (totProdQty < sale.getPurchaseMinCount()) {
            log.info(VALIDATION_FAIL, "fail(totProdQty < sale.getPurchaseMinCount()) prodNo:{}, optNo:{}, minCount:{}, qty:{}", prod.getBasic().getProdNo(), cartOptionSave.getOptNo(), sale.getPurchaseMinCount(), totProdQty);
            throw new CartValidationException(CART_PURCHASE_VALIDATION_50208, CART_PURCHASE_VALIDATION_50208.getMessage(), prod.getBasic().getProdNo(), cartOptionSave.getOptNo());
        }

        // 구매수량 제한
        this.purchaseLimitValidation(prod, sale, mid, totProdQty, cartOptionSave);

        /* 일반상품 재고 체크 */
        if ("N".equals(prod.getOption().getSel().getOptUseYn())) {
            Map<String, Object> stockSellParams = new HashMap<>();
            stockSellParams.put("prodNo", prod.getBasic().getProdNo());
            stockSellParams.put("optNo", cartOptionSave.getOptNo());

            StockSell stockSell = stockMapper.selectStockSell(stockSellParams);
            if (stockSell != null) {
                // 10.상품구매수량 > 상품재고수량
                if (totProdQty > stockSell.getRemainQty()) {
                    // 해당 상품에 장바구니 수량을 재고 수량으로 변경한다.
                    cartMapper.updateCartStockCount(cartNo, cartOptionSave, stockSell.getRemainQty());
                    log.info(VALIDATION_FAIL, "상품구매수량>상품재고수량 - prodNo:{}, optNo:{}, qty:{}, stockCount:{}",
                        prod.getBasic().getProdNo(), cartOptionSave.getOptNo(), totProdQty, stockSell.getRemainQty());
                    throw new CartValidationException(CART_PURCHASE_VALIDATION_50207, CART_PURCHASE_VALIDATION_50207.getMessage(), prod.getBasic().getProdNo(), cartOptionSave.getOptNo());
                }
            } else {
                // 재고정보가 주문에 없을경우
                log.info(VALIDATION_FAIL, "stockSell 재고 정보 없음 - prodNo:{}, optNo:{}", prod.getBasic().getProdNo(), cartOptionSave.getOptNo());
                throw new CartValidationException(CART_PURCHASE_VALIDATION_50211, CART_PURCHASE_VALIDATION_50211.getMessage(), prod.getBasic().getProdNo(), cartOptionSave.getOptNo());
            }
        }
    }

    private void purchaseLimitValidation(Prod prod, Sale sale, long mid, int totProdQty, CartOptionSave cartOptionSave) {
        if (!"Y".equals(sale.getPurchaseLimitYn())) {
            return;
        }

        // 10.구매수량제한='제한설정 & 1회 최대구매제한' 총구매수량 > 상품 최대 구매수량
        if (PurchaseLimitDurationType.ORDER.getCode().equals(sale.getPurchaseLimitDuration())) {
            if (totProdQty > sale.getPurchaseLimitCount()) {
                log.info(VALIDATION_FAIL, "총구매수량>상품최대구매수량 -  totProdQty:{}, saleLimitCount:{}, prodNo:{}, optNo:{}",
                    totProdQty, sale.getPurchaseLimitCount(), prod.getBasic().getProdNo(), cartOptionSave.getOptNo());
                throw new CartValidationException(CART_PURCHASE_VALIDATION_50209, CART_PURCHASE_VALIDATION_50209.getMessage(), prod.getBasic().getProdNo(), cartOptionSave.getOptNo());
            }
        }

        // 11.구매수량제한 ='제한설정 & 기간제한' 총구매수량 > 상품 최대 구매수량
        if (PurchaseLimitDurationType.PERIOD.getCode().equals(sale.getPurchaseLimitDuration())) {
            //제한설정 : Y, 기간제한 상품은 비회원 구매 불가
            if (mid <= 0) {
                throw new CartValidationException(CART_PURCHASE_VALIDATION_50100, CART_PURCHASE_VALIDATION_50100.getMessage(), prod.getBasic().getProdNo());
            }
            PurchaseLimitDuration purchaseLimitDuration = cartValidationMapper.selectOrderPurchaseLimitDurationPeriod(mid, prod.getBasic().getProdNo(), prod.getSale().getPurchaseLimitDay());
            if (purchaseLimitDuration == null) {
                purchaseLimitDuration = new PurchaseLimitDuration();
            }
            // (주문수량+기간내주문수량) > 구매제한 갯수
            if ((totProdQty + purchaseLimitDuration.getProdQty()) > sale.getPurchaseLimitCount()) {
                log.info(VALIDATION_FAIL, "(주문수량+기간내주문수량)>구매제한 갯수 -  , prodNo:{}, , optNo:{}, totProdQty:{}, limitDurationQty:{}, saleLimitCount:{}",
                    prod.getBasic().getProdNo(), cartOptionSave.getOptNo(), totProdQty, purchaseLimitDuration.getProdQty(), sale.getPurchaseLimitCount());
                throw new CartValidationException(CART_PURCHASE_VALIDATION_50209, CART_PURCHASE_VALIDATION_50209.getMessage(), prod.getBasic().getProdNo(), cartOptionSave.getOptNo());
            }
        }
    }

    /**
     * 장바구니 구매하기 옵션관련 Validation
     */
    private void cartOptionValidation(Prod prod, List<CartOptionSave> cartOptionSaveList, long cartNo) {

        Option option = prod.getOption();
        OptionSel sel = option.getSel();
        long prodNo = prod.getBasic().getProdNo();

        for (CartOptionSave cartOptionSave : cartOptionSaveList) {
            // TODO: 2017- 7- 10 상품에 재고수량을 조회한다. 상품에 재고가 주문에 아직 정상적으로 안들어오구 있어 개발하고 예외처리 미발생하게 함.
            Map<String, Object> stockSellParams = new HashMap<>();
            stockSellParams.put("prodNo", prodNo);
            stockSellParams.put("optNo", cartOptionSave.getOptNo());

            // 상품 재고수량과 상품의 최소구매수량 비교
            StockSell stockSell = stockMapper.selectStockSell(stockSellParams);
            this.stockSellQtyValidation(cartOptionSave, stockSell, prod, cartNo);

            /* 옵션 validation */
            this.cartOptionValidation(cartOptionSave, sel, stockSell, prodNo, cartNo);

            /* 텍스트 옵션일경우 */
            this.txtOptionValidate(cartOptionSave, option, stockSell, prodNo, cartOptionSaveList);
        }
    }

    private void stockSellQtyValidation(CartOptionSave cartOptionSave, StockSell stockSell, Prod prod, long cartNo) {
        // TODO: 2017- 7- 10 Null일경우는 Skip하도록 한다. 모든 상품에 재고가 현재는 I/F되고 있지 않음
        // 재고정보가 주문에 없을경우
        if (stockSell == null) {
            throw new CartValidationException(CART_PURCHASE_VALIDATION_50211, CART_PURCHASE_VALIDATION_50211.getMessage(), prod.getBasic().getProdNo());
        }

        // 7.상품 재고수량 < 상품의 최소구매수량
        if (stockSell.getRemainQty() < prod.getSale().getPurchaseMinCount()) {
            // 해당 상품에 장바구니 수량을 재고 수량으로 변경한다.
            cartMapper.updateCartStockCount(cartNo, cartOptionSave, stockSell.getRemainQty());
            throw new CartValidationException(CART_PURCHASE_VALIDATION_50206, CART_PURCHASE_VALIDATION_50206.getMessage(), prod.getBasic().getProdNo());
        }
    }

    private void cartOptionValidation(CartOptionSave cartOptionSave, OptionSel sel, StockSell stockSell, long prodNo, long cartNo) {
        /* 옵션일경우만 */
        if (!"Y".equals(sel.getOptUseYn())) {
            return;
        }

        OptionSelValue optionSelValue = sel.getSelectedOption(cartOptionSave.getOptNo()).get();
        // 옵션노출여부
        cartOptionDispValidation(optionSelValue.getDispYn(), prodNo, optionSelValue.getOptNo());
        // 옵션판매상태
        cartOptionSaleStatusValidation(optionSelValue.getSaleStatus(), prodNo, optionSelValue.getOptNo());
        // 구매하기 Action 일경우
        cartOptionStockCountValidation(stockSell.getRemainQty(), cartOptionSave.getQty(), prodNo, optionSelValue.getOptNo(), cartOptionSave, cartNo);
    }

    /**
     * 옵션상품 노출여부='비노출'일경우
     */
    private void cartOptionDispValidation(String dispYn, long prodNo, long optNo) {
        // 7.옵션의 노출여부='비노출'
        if ("N".equals(dispYn)) {
            throw new CartValidationException(CART_PURCHASE_VALIDATION_50205, CART_PURCHASE_VALIDATION_50205.getMessage(), prodNo, optNo);
        }
    }

    /**
     * 옵션상품 판매상태='품절'일경우
     */
    private void cartOptionSaleStatusValidation(String saleStatus, long prodNo, long optNo) {
        // 7.옵션의 판매상태='품절'
        if (!SaleStatus.SALE.getCode().equals(saleStatus)) {
            throw new CartValidationException(CART_PURCHASE_VALIDATION_50204, CART_PURCHASE_VALIDATION_50204.getMessage(), prodNo, optNo);
        }
    }

    /**
     * 옵션상품 재고수량
     */
    private void cartOptionStockCountValidation(int stockCount, int qty, long prodNo, long optNo, CartOptionSave cartOptionSave, long cartNo) {
        // 11.옵션구매수량 > 옵션재고수량
        if (qty > stockCount) {
            // 해당 상품에 장바구니 수량을 재고 수량으로 변경한다.
            cartMapper.updateCartStockCount(cartNo, cartOptionSave, stockCount);
            throw new CartValidationException(CART_PURCHASE_VALIDATION_50206, CART_PURCHASE_VALIDATION_50206.getMessage(), prodNo, optNo);
        }
    }

    private void txtOptionValidate(CartOptionSave cartOptionSave, Option option, StockSell stockSell, long prodNo, List<CartOptionSave> cartOptionSaveList) {
        /* 텍스트 옵션일경우 */
        if (!"Y".equals(option.getTxt().getOptUseYn())) {
            return;
        }

        boolean optTitleFlag = false;
        if (option.getTxt().getOptDepth() == 1) {
            if (!option.getTxt().getOptTitle1().equals(cartOptionSave.getTopt1Title()) || ObjectUtils.isEmpty(cartOptionSave.getTopt1Val())) {
                optTitleFlag = true;
            }
        } else if (option.getTxt().getOptDepth() == 2) {
            if (!option.getTxt().getOptTitle1().equals(cartOptionSave.getTopt1Title()) || ObjectUtils.isEmpty(cartOptionSave.getTopt1Val())) {
                optTitleFlag = true;
            }
            if (!option.getTxt().getOptTitle2().equals(cartOptionSave.getTopt2Title()) || ObjectUtils.isEmpty(cartOptionSave.getTopt2Val())) {
                optTitleFlag = true;
            }
        }

        // option_depth 텍스트 옵션 단계 변경 유무 TODO 타이틀 변경 유무와 분리할지 확인. OPT_DEPTH_171212
        if (option.getTxt().getOptDepth() != cartOptionSave.getDepth()) {
            optTitleFlag = true;
        }

        if (optTitleFlag) {
            throw new CartValidationException(CART_PURCHASE_VALIDATION_50210, CART_PURCHASE_VALIDATION_50210.getMessage());
        }

        // 옵션 전체 수량 합 > 옵션 재고 수량 체크
        cartTextOptionStockCountValidation(cartOptionSaveList, stockSell.getRemainQty(), prodNo, cartOptionSave.getOptNo());
    }

    private void cartTextOptionStockCountValidation(List<CartOptionSave> cartOptionSaveList, int stockCount, long prodNo, long optNo) {
        // 11.옵션구매수량 > 옵션재고수량. 텍스트 옵션의 경우 옵션 번호가 동일하기 때문에 옵션번호 전체 수량으로 체크 함
        int totQty = 0;
        for (CartOptionSave cartOptionSave : cartOptionSaveList) {
            if (optNo == cartOptionSave.getOptNo()) {
                totQty += cartOptionSave.getQty();
            }
        }
        if (totQty > stockCount) {
            throw new CartValidationException(CART_PURCHASE_VALIDATION_50212, CART_PURCHASE_VALIDATION_50212.getMessage(), prodNo, optNo);
        }
    }

    /**
     * 구매제한 체크(cartProdValidation, cartValidation에 동일 메소드 존재)
     */
    private void purchaseRestrictValidation(User user, EscrowApiResult resultCode) {
        if (user.getMid() <= 0 || CollectionUtils.isEmpty(user.getBlackUserInfo())) {
            return;
        }

        BlackUserInfo blackUserInfo = blackUserFilter.filterPurchaseRestrict(user.getBlackUserInfo());
        if (blackUserInfo != null && StringUtils.hasText(blackUserInfo.getEndDate())) {
            String dispEndDate = DateTimeUtils.parseDateStrToDateStr(blackUserInfo.getEndDate(), DateTimeUtils.LONG_DATE_TIME, DateTimeUtils.SHORT_DATE);
            log.info(VALIDATION_FAIL, "purchaseRestrictValidation fail... endDate:{}", dispEndDate);
            throw new CartValidationException(resultCode, resultCode.getMessage(), new String[]{dispEndDate});
        }
    }
}
