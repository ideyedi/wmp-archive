package com.wemakeprice.escrow.api.service.cart;

import static com.wemakeprice.escrow.common.Constants.CART_SESSION_ID_LENGTH;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_ACTION_SAVE;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_CART_SESSION_NOT_EXIST;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_COMMON_VALIDATION_50301;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_COMMON_VALIDATION_50302;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_COMMON_VALIDATION_50303;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_NO_DIFFERENT;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_PURCHASE_VALIDATION_50218;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.REBUY_VALIDATION_59999;

import com.google.common.annotations.VisibleForTesting;
import com.wemakeprice.escrow.api.config.db.construct.TransactionManagerName;
import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.mapper.order.CartMapper;
import com.wemakeprice.escrow.api.mapper.order.CartPathMapper;
import com.wemakeprice.escrow.api.mapper.order.CartSelectMapper;
import com.wemakeprice.escrow.api.mapper.order.CartSlaveMapper;
import com.wemakeprice.escrow.api.service.slave.cart.CartSlaveService;
import com.wemakeprice.escrow.api.util.AppPlatformUtils;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.Cart.CartType;
import com.wemakeprice.escrow.common.dto.cart.CartCount;
import com.wemakeprice.escrow.common.dto.cart.CartDelete;
import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.cart.CartPathSeed;
import com.wemakeprice.escrow.common.dto.cart.CartSave;
import com.wemakeprice.escrow.common.dto.cart.CartSaveByOrderNoRequest;
import com.wemakeprice.escrow.common.dto.cart.CartSaveByPurchaseNoRequest;
import com.wemakeprice.escrow.common.dto.cart.CartSaveMerge;
import com.wemakeprice.escrow.common.dto.cart.CartSaveResponse;
import com.wemakeprice.escrow.common.dto.cart.DealCartSave;
import com.wemakeprice.escrow.common.dto.cart.ProdCartSave;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.prod.Sale;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.green.web.client.header.CartHeader;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.order.LogMarker;
import com.wemakeprice.order.cart.creator.CartOptionSaveCreator;
import com.wemakeprice.order.cart.validator.CartValidateAggregator;
import com.wemakeprice.order.product.ProductService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

/**
 * Created by we on 2017- 9- 7.
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class CartSaveService {

    private final CartMapper cartMapper;
    private final CartSelectMapper cartSelectMapper;
    private final CartPathMapper cartPathMapper;
    private final CartSlaveMapper cartSlaveMapper;

    private final CartTypeDecider cartTypeDecider;
    private final CartValidateAggregator cartValidateAggregator;

    private final CartService cartService;
    private final CartSlaveService cartSlaveService;
    private final CartValidationService cartValidationService;
    private final CartOptionValidationService cartOptionValidationService;
    private final PrdService prdService;
    private final ProductService productService;


    /**
     * 장바구니 저장 & 장바구니 제한 수량 초과 상품 삭제 처리 & 장바구니 정보 return
     */
    public CartSaveResponse saveCart(CartSave cartSave) {

        cartValidationService.saveCartValidation(cartSave);

        long cartNo = getSavedCartNo(cartSave.getMid(), cartSave.getSessionId(), cartSave.getCartNo());
        cartSave.setCartNo(cartNo);

        // 장바구니옵션수정 Validation
        if ("Y".equals(cartSave.getOptionSaveYn())) {
            cartOptionValidationService.cartOptionValidation(cartSave);
        }

        // 장바구니 저장
        int rtnValue = saveCartProcessCommon(cartSave);

        // 장바구니 제한 수량 초과 상품 삭제 처리
        cartService.deleteCartProdCountLimitOver(cartSave.getCartNo(), CartType.NORMAL);

        // 장바구니 쿠키 정보 조회 후 return
        return createCartSaveResponseFromCookie(cartSave.getCartNo(), cartSave.getMid(), cartSave.getSessionId(), rtnValue);
    }

    /**
     * 상품상세 장바구니 저장 & 장바구니 제한 수량 초과 상품 삭제 처리 트랜잭션 분리
     */
    public CartSaveResponse saveProdCart(DealCartSave dealCartSave, String agentType) throws Exception {

        /* 상품상세 장바구니저장/구매 상품 관련 validation */
        saveProdCartValidation(dealCartSave);

        long cartNo = getSavedCartNo(dealCartSave.getMid(), dealCartSave.getSessionId(), dealCartSave.getCartNo());
        dealCartSave.setCartNo(cartNo);

        CartSave cartSave = CartSave.create(dealCartSave.getCartNo(), dealCartSave.getSessionId(), dealCartSave.getMid(), dealCartSave.getSelectionYn(), dealCartSave.getDealNo());

        /* 주문서이동 Key값을 구매하기시만 생성 (트랜잭션 분리용도 2018.11.07) */
        CartPathSeed cartPathSeed;
        if ("Y".equals(dealCartSave.getSelectionYn())) {
            cartPathSeed = this.saveCartPathSeed(dealCartSave.getCartNo(), dealCartSave.getMid(), dealCartSave.getSessionId());
            cartSave.setCartPathNo(cartPathSeed.getCartPathNo());
        } else {
            cartPathSeed = new CartPathSeed();
        }

        /* 상품상세 장바구니 저장 */
        // 딜상세에서는 상품이 N건 넘어옴
        int rtnValue = 0;
        for (ProdCartSave prodCartSave : dealCartSave.getProdCartSave()) {
            cartSave.setProdNo(prodCartSave.getProdNo());
            cartSave.setSalePrice(prodCartSave.getSalePrice());
            cartSave.setCartOptionSave(prodCartSave.getCartOptionSave());
            cartSave.setCartLimitYn(prodCartSave.getCartLimitYn());
            cartSave.setBranchId(dealCartSave.getBranchId());
            cartSave.setProdDetailSaveYn("Y");

            rtnValue = saveCartProcessCommon(cartSave);
        }

        CartSaveResponse cartSaveResponse = this.createCartSaveResponse(rtnValue, cartPathSeed.getCartPathNo());
        log.info(LogMarker.CART, "상품상세-장바구니저장 완료 -  selectionYn:{}, cartSaveResponse:{}", dealCartSave.getSelectionYn(), cartSaveResponse);

        /* 장바구니 제한 수량 초과 상품 삭제 처리 */
        cartService.deleteCartProdCountLimitOver(dealCartSave.getCartNo(), AppPlatformUtils.isWStyleAppRequest() ? CartType.WST : cartSave.getCartType());

        /* 장바구니 쿠키 정보 조회 후 return */
        return createCartSaveResponseFromCookie(dealCartSave.getCartNo(), dealCartSave.getMid(), dealCartSave.getSessionId(), cartSaveResponse.getCartSaveCount(), cartSaveResponse.getCartPathNo(), agentType);
    }

    /**
     * 장바구니 저장, 구매하기시 상품관련 제약사항 체크
     */
    public void saveProdCartValidation(DealCartSave dealCartSave) throws Exception {

        // 장바구니 담기위한 정합성 검사 #2
        if (ObjectUtils.isEmpty(dealCartSave.getSessionId()) || dealCartSave.getSessionId().length() > CART_SESSION_ID_LENGTH) {
            throw new CartValidationException(CART_CART_SESSION_NOT_EXIST, CART_CART_SESSION_NOT_EXIST.getMessage());
        }

        cartValidateAggregator.validate(dealCartSave);
    }

    /**
     * 장바구니 삭제
     */
    @Transactional(value = TransactionManagerName.ESCROW, isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public CartSaveResponse deleteCart(CartDelete cartDelete) {

        // 장바구니 검증
        cartValidationService.commonCartValidation(cartDelete.getCartNo(), cartDelete.getSessionId(), cartDelete.getMid());

        if (CollectionUtils.isEmpty(cartDelete.getCartSeq())) {
            throw new CartValidationException(CART_ACTION_SAVE, CART_ACTION_SAVE.getMessage());
        }

        int rtnValue = 0;
        for (long cartSeq : cartDelete.getCartSeq()) {
            rtnValue = this.deleteCartSeq(cartDelete.getCartNo(), cartSeq, cartDelete.getMid());
        }

        return createCartSaveResponseFromCookie(cartDelete.getCartNo(), cartDelete.getMid(), cartDelete.getSessionId(), rtnValue);
    }

    /**
     * 장바구니 구매하기
     */
    @Transactional(value = TransactionManagerName.ESCROW, isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public long updateCartSelectionNew(CartSave cartSave) {

        cartValidationService.updateCartSelection(cartSave);

        // 고객에 장바구니번호가 없음
        if (cartService.selectCartSeed(cartSave.getMid(), cartSave.getSessionId(), cartSave.getCartNo()) == null) {
            log.info("CartSeed 에 고객의 장바구니번호가 없음 - 화면 cartNo:{}", cartSave.getCartNo());
            throw new CartValidationException(CART_COMMON_VALIDATION_50301, CART_COMMON_VALIDATION_50301.getMessage());
        }

        // 장바구니통로 Insert
        CartPathSeed cartPathSeed = this.saveCartPathSeed(cartSave.getCartNo(), cartSave.getMid(), cartSave.getSessionId());
        if (CollectionUtils.isEmpty(cartSave.getCartOptionSave())) {
            throw new CartValidationException(CART_COMMON_VALIDATION_50302, CART_COMMON_VALIDATION_50302.getMessage());
        }

        for (CartOptionSave cartOptionSave : cartSave.getCartOptionSave()) {
            if (cartOptionSave.getQty() <= 0) {
                log.info("cartOptionSave.getQty() < 0 - cartNo:{}, cartOptionSave:{}", cartSave.getCartNo(), cartOptionSave.getQty());
                throw new CartValidationException(CART_COMMON_VALIDATION_50303, CART_COMMON_VALIDATION_50303.getMessage());
            }

            cartMapper.updatePurchaseProd(cartSave, cartOptionSave);

            /* 장바구니에서 상품정보 조회 & 장바구니 통로 정보 insert */
            Cart cartForCartPath = cartSelectMapper.selectCartForCartPath(cartOptionSave.getCartSeq());
            // 이미 구매되거나 삭제 된 상품 구매
            if (cartForCartPath == null) {
                log.info("장바구니 미존재 상품 구매 시도  cartSeq:{}", cartOptionSave.getCartSeq());
                throw new CartValidationException(CART_PURCHASE_VALIDATION_50218, CART_PURCHASE_VALIDATION_50218.getMessage());
            }

            cartForCartPath.setCartPathNo(cartPathSeed.getCartPathNo());
            cartPathMapper.insertCartPathCart(cartForCartPath);
        }

        return cartPathSeed.getCartPathNo();
    }

    /**
     * 장바구니 Merge & 장바구니 제한 수량 초과 상품 삭제 처리
     */
    @Transactional(value = TransactionManagerName.ESCROW, isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public CartSaveResponse saveCartMergeNew(CartSaveMerge cartSaveMerge, String agentType) {
        /*
         * // TODO: 2017- 6- 19
         * 1. 비회원 장바구니 상품 조회
         * 2. 없으면 Skip
         * 3. 회원 장바구니 정보 조회
         * 4. 비회원 장바구니 상품정보 조회
         * 4. 비회원 장바구니 정보를 -> 장바구니 저장 Method에 맞게 설정
         * 5. 회원 장바구니 저장시 동일한 상품에 대한 정보는 수량, 변경일만 update한다
         * 6. 텍스트형 옵션은 무조건 Insert를 한다.
         */
        // 회원 장바구니 번호 조회
        Long memberCartNo = cartSelectMapper.selectMemberCartNo(cartSaveMerge.getMid(), "");
        // 장바구니번호가 없을경우 장바구니를 신규로 생성한다
        if (memberCartNo == null || memberCartNo <= 0) {
            memberCartNo = createCartSeed(cartSaveMerge.getMid(), this.getSessionId());
        }

        // 회원 장바구니정보 조회
        Cart memberCartInfo = cartSelectMapper.selectCartSeed(cartSaveMerge.getMid(), "", memberCartNo);

        // 비회원 장바구니번호 없으면 성공리턴
        Long noMemberCartNo = cartSelectMapper.selectMemberCartNo(0, cartSaveMerge.getSessionId());
        if (noMemberCartNo == null || noMemberCartNo <= 0) {
            return createCartSaveResponseFromCookie(memberCartInfo.getCartNo(), memberCartInfo.getMid(), memberCartInfo.getSessionId(), 1, 0, agentType);
        }

        // 비회원 장바구니정보 조회
        Cart noMemberCartInfo = cartSelectMapper.selectCartSeed(0, cartSaveMerge.getSessionId(), noMemberCartNo);
        // 비회원 장바구니정보 없으면 성공리턴
        if (noMemberCartInfo == null) {
            return createCartSaveResponseFromCookie(memberCartInfo.getCartNo(), memberCartInfo.getMid(), memberCartInfo.getSessionId(), 1, 0, agentType);
        }


        // 구매하기시 장바구니 통로 번호에 담은 상품만 merge
        long rtnCartPathNo = 0;
        ArrayList<Cart> noMemberCartList;

        if ("Y".equals(cartSaveMerge.getSelectionYn())) {
            // 비회원장바구니 통로 번호(cart_path_no) 조회
            rtnCartPathNo = cartSelectMapper.selectCartPathNo(noMemberCartInfo.getCartNo(), noMemberCartInfo.getSessionId());
            // 비회원 장바구니 상품 리스트. cart_path_no 에 담긴 상품만 조회
            if (rtnCartPathNo > 0) {
                noMemberCartInfo.setCartPathNo(rtnCartPathNo);
                noMemberCartList = cartSelectMapper.selectCartListForCartPath(noMemberCartInfo);
            } else {
                noMemberCartList = cartSelectMapper.selectCartList(noMemberCartInfo);
            }
        } else { // 장바구니 담기 시 비회원 카트에 담은 상품 모두 merge
            noMemberCartList = cartSelectMapper.selectCartList(noMemberCartInfo);
        }

        CartPathSeed cartPathSeed = new CartPathSeed();
        if ("Y".equals(cartSaveMerge.getSelectionYn()) && !noMemberCartList.isEmpty()) {

            // 비회원 장바구니 통로 정보를 회원 정보로 Update
            cartPathSeed.setCartNo(memberCartInfo.getCartNo());
            cartPathSeed.setSessionId(memberCartInfo.getSessionId());
            cartPathSeed.setMid(memberCartInfo.getMid());
            cartPathSeed.setCartPathNo(rtnCartPathNo);

            // 비회원 장바구니통로 정보를 회원 정보로 Update
            cartMapper.updateCartPathSeed(cartPathSeed);
            cartMapper.updateCartPath(memberCartNo, rtnCartPathNo);
        }

        int rtnValue = 0;
        for (Cart nonMemberCart : noMemberCartList) {
            CartOptionSave cartOptionSave = new CartOptionSave();
            cartOptionSave.setCartSeq(nonMemberCart.getCartSeq());
            cartOptionSave.setOptNo(nonMemberCart.getOptNo());
            cartOptionSave.setDepth(nonMemberCart.getDepth());
            cartOptionSave.setQty(nonMemberCart.getQty());
            cartOptionSave.setTopt1Title(nonMemberCart.getTopt1Title());
            cartOptionSave.setTopt1Val(nonMemberCart.getTopt1Val());
            cartOptionSave.setTopt2Title(nonMemberCart.getTopt2Title());
            cartOptionSave.setTopt2Val(nonMemberCart.getTopt2Val());

            List<CartOptionSave> cartOptionSaveList = new ArrayList<>();
            cartOptionSaveList.add(cartOptionSave);

            CartSave cartSave = new CartSave();
            cartSave.setCartPathNo(cartPathSeed.getCartPathNo());
            cartSave.setMid(memberCartInfo.getMid());
            cartSave.setSessionId(memberCartInfo.getSessionId());
            cartSave.setCartNo(memberCartInfo.getCartNo());
            if (EscrowStringUtils.NVL(cartSaveMerge.getSelectionYn()).equals("")) {
                cartSave.setSelectionYn("N");
            } else {
                cartSave.setSelectionYn("Y");
            }
            cartSave.setProdDetailSaveYn("M");  // 장바구니 Merge
            cartSave.setProdNo(nonMemberCart.getProdNo());
            cartSave.setSalePrice(nonMemberCart.getSalePrice());
            cartSave.setCartOptionSave(cartOptionSaveList);

            rtnValue = saveCartProcessCommon(cartSave);
        }

        // 장바구니 제한 수량 초과 상품 삭제 처리
        cartService.deleteCartProdCountLimitOver(memberCartInfo.getCartNo(), CartType.NORMAL);

        // 장바구니 쿠키 정보 조회 후 return
        return createCartSaveResponseFromCookie(memberCartInfo.getCartNo(), memberCartInfo.getMid(), memberCartInfo.getSessionId(), rtnValue, cartPathSeed.getCartPathNo(), agentType);
    }

    public CartSaveResponse deleteCartProd(CartDelete cartDelete) {

        // 장바구니 검증
        cartValidationService.commonCartValidation(cartDelete.getCartNo(), cartDelete.getSessionId(), cartDelete.getMid());

        CartType cartType = AppPlatformUtils.decideCartType(cartDelete.getBranchId());
        cartMapper.deleteMartCartProdOption(cartDelete.getCartNo(), cartDelete.getProdNo(), cartDelete.getMid(), cartDelete.getBranchId(), cartType.name());

        return createCartSaveResponseFromCookie(cartDelete.getCartNo(), cartDelete.getMid(), cartDelete.getSessionId(), 1);
    }

    /**
     * 장바구니 리스트 삭제.
     * 선택한 상품 cart_seq 리스트 OR 판매종료된 prod_no 리스트 기준으로 삭제한다.
     */
    @Transactional(value = TransactionManagerName.ESCROW, isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public CartSaveResponse deleteCartSoldOut(CartDelete cartDelete) {

        // 장바구니 검증
        cartValidationService.commonCartValidation(cartDelete.getCartNo(), cartDelete.getSessionId(), cartDelete.getMid());

        if (!CollectionUtils.isEmpty(cartDelete.getCartSeq())) {    // cart_seq 번호로 삭제
            cartMapper.deleteCartList(cartDelete.getMid(), cartDelete.getCartNo(), cartDelete.getCartSeq());
        }

        if (!CollectionUtils.isEmpty(cartDelete.getProdNoList())) {  // prod_no 번호로 삭제
            for (long prodNo : cartDelete.getProdNoList()) {
                cartMapper.deleteCartProdOption(cartDelete.getCartNo(), prodNo, cartDelete.getMid());
            }
        }

        return createCartSaveResponseFromCookie(cartDelete.getCartNo(), cartDelete.getMid(), cartDelete.getSessionId(), 1);
    }

    /**
     * 고객 장바구니 번호를 생성하여 리턴해준다
     * 1. 고객 장바구니 번호 있는지 조회
     * 2. 있으면 장바구니 정보 조회
     * 3. 없으면 장바구니 생성 후 장바구니 정보 리턴
     */
    public CartHeader createCartSeed(long mid, boolean isSelectCartInfo) {
        if (mid <= 0) {
            log.warn(LogMarker.CART, "cartSeed 생성 실패");
            return new CartHeader();
        }

        // 고객 장바구니번호 있는지 조회
        Long cartNo = isSelectCartInfo ? cartSlaveService.getCartNo(mid, "") : null;
        if (cartNo != null && cartNo > 0) {
            return cartSlaveService.getCartCookieInfo(cartNo, 0L, "");
        }

        String sessionId = this.getSessionId();

        Cart cart = Cart.create(0, mid, sessionId, "", null);
        cartMapper.createCartSeed(cart);

        CartHeader cartHeader = new CartHeader();
        cartHeader.setCartNo(cart.getCartNo());
        cartHeader.setSessionId(sessionId);
        cartHeader.setCartQty(0);
        cartHeader.setMartQty(0);
        cartHeader.setWstyleQty(0);

        log.info(LogMarker.CART, "고객 mid 장바구니 조회 결과 없음 -> 생성  cartNo:{}, sessionId:{}", cart.getCartNo(), cart.getSessionId());
        return cartHeader;
    }

    /**
     * 고객 장바구니 번호를 생성하여 리턴해준다
     * 1. 고객 장바구니 번호 있는지 조회
     * 2. 있으면 장바구니 정보 조회
     * 3. 없으면 장바구니 생성 후 장바구니 정보 리턴
     */
    public CartCount getCartCountWithCreateCartSeed(long mid) {
        Cart cart = Cart.create(0, mid, getSessionId(), "", null);
        cartMapper.createCartSeed(cart);

        CartCount cartCount = new CartCount();
        cartCount.setCartNo(cart.getCartNo());
        cartCount.setCartQty(0);
        cartCount.setMartQty(0);

        return cartCount;
    }

    /**
     * 이전 주문내역(주문번호) 정보로 재구매 요청
     */
    public CartSaveResponse getCartPathNoForReBuy(DealCartSave dealCartSave, String agentType, long orderNo) {
        log.info(" 재구매 진입 -  orderNo:{}, agentType:{}", orderNo, agentType);

        try {
            /* 1. 주문번호로 주문했던 상품번호, 옵션정보 조회 */
            Long prodNo = cartSlaveService.getProdNoByOrderNo(dealCartSave.getMid(), orderNo);
            if (prodNo == null) {
                log.info(" 재구매 불가 - 상품번호 isEmpty ... orderNo:{}", orderNo);
                throw new CartValidationException(REBUY_VALIDATION_59999, REBUY_VALIDATION_59999.getMessage());
            }
            List<OrderOpt> orderOptList = cartSlaveService.getOrderOptByOrderNo(orderNo);

            // 마트 상품일 경우 branchId 전달
            dealCartSave.setBranchId(cartSlaveMapper.selectBranchIdByOrderNo(orderNo));

            /* 2. 구매하기 객체에 담을 옵션정보 변수 선언 및 세팅 */
            List<CartOptionSave> cartOptionSaveList = orderOptList.stream()
                .map(orderOpt -> {
                    CartOptionSave cartOptionSave = new CartOptionSave();
                    cartOptionSave.setOptNo(orderOpt.getOptNo());
                    cartOptionSave.setTopt1Title(orderOpt.getTopt1Title());
                    cartOptionSave.setTopt2Title(orderOpt.getTopt2Title());
                    cartOptionSave.setTopt1Val(orderOpt.getTopt1Val());
                    cartOptionSave.setTopt2Val(orderOpt.getTopt2Val());
                    cartOptionSave.setQty(orderOpt.getOptQty());

                    return cartOptionSave;
                })
                .collect(Collectors.toList());

            /* 3. 구매하기 객체에 담을 상품정보 변수 선언 및 세팅 */
            ProdCartSave prodCartSave = new ProdCartSave();
            prodCartSave.setProdNo(prodNo);
            prodCartSave.setCartOptionSave(cartOptionSaveList);

            List<ProdCartSave> prodCartSaveList = new ArrayList<>();
            prodCartSaveList.add(prodCartSave);

            /* 4. 구매하기 객체에 담을 모든 정보 담기 */
            dealCartSave.setProdCartSave(prodCartSaveList);
            dealCartSave.setSelectionYn("Y"); // 구매하기 Action
            dealCartSave.setDealYn("N"); // 딜에서 접근안함

            /* 6. cart_path, cart_path_seed 테이블에 정보 저장 */
            return saveProdCart(dealCartSave, agentType);

        } catch (CartValidationException ce) {
            // CartValidationException 에러는 메세지 치환하여 전달
            log.info(LogMarker.VALIDATION_FAIL, "[REBUY_VALIDATION_59999] 재구매 불가 - orderNo:{}, errorCd:{}", orderNo, ce.getEscrowApiResult());
            throw new CartValidationException(REBUY_VALIDATION_59999, REBUY_VALIDATION_59999.getMessage());
        } catch (Exception e) {
            // 그 외 Exception 에러는 재구매 에러 코드로 전달
            log.error("[REBUY_VALIDATION_59999] 재구매 불가 - orderNo:{}", orderNo, e);
            throw new CartValidationException(REBUY_VALIDATION_59999, REBUY_VALIDATION_59999.getMessage());
        }
    }

    /**
     * 장바구니 저장 & 장바구니 제한 수량 초과 상품 삭제 처리 & 장바구니 정보 return
     */
    public CartSaveResponse setCartStockCount(long cartNo, CartOptionSave cartOptionSave) {

        // 장바구니 검증
        cartValidationService.commonCartValidation(cartNo, cartOptionSave.getSessionId(), cartOptionSave.getMid());

        // 회원/비회원 장바구니 번호 조회
        Long rtnCartNo = cartSlaveService.getCartNo(cartOptionSave.getMid(), cartOptionSave.getSessionId());
        // 저장된 장바구니번호와 조회한 장바구니 번호가 동일한지 체크
        if (rtnCartNo == null || rtnCartNo != cartNo) {
            log.info(LogMarker.CART, "DB 장바구니번호 : {}, 쿠키 장바구니번호 : {}, 쿠키 m_id : {}", rtnCartNo, cartNo, cartOptionSave.getMid());
            throw new CartValidationException(CART_NO_DIFFERENT, CART_NO_DIFFERENT.getMessage());
        }

        CartSave cartSave = new CartSave();
        cartSave.setCartNo(cartNo);
        int successCount = cartMapper.updatePurchaseProd(cartSave, cartOptionSave);

        cartService.deleteCartProdCountLimitOver(cartNo, CartType.NORMAL);

        CartSaveResponse cartSaveResponse = new CartSaveResponse();
        cartSaveResponse.setCartSaveCount(successCount);
        return cartSaveResponse;
    }

    /**
     * 장바구니 저장 By 주문번호
     */
    public CartSaveResponse saveByOrderNo(long mid, CartHeader cartHeader, CartSaveByOrderNoRequest request) {
        try {
            /* 요청 파라미터 validation */
            if (request.isValidation()) {
                throw new CartValidationException(EscrowApiResult.PROD_VALIDATION_50059);
            }

            /* 주문번호, 옵션번호로 주문했던 옵션정보 조회 */
            Map<Long, Integer> requestOptMap = request.toOptMap();
            List<OrderOpt> orderOpts = cartSlaveService.getOrderOptByOrderNoAndOptNos(request.getOrderNo(), requestOptMap.keySet());

            if (CollectionUtils.isEmpty(orderOpts)) {
                throw new CartValidationException(EscrowApiResult.PROD_VALIDATION_50059);
            }

            /* 옵션수량 변경 */
            for (OrderOpt orderOpt : orderOpts) {
                orderOpt.setOptQty(requestOptMap.get(orderOpt.getOptNo()));
            }

            /* 장바구니 저장 */
            int cartSaveCount = this.savePreOrderProdCart(mid, cartHeader, request.getOrderNo(), orderOpts);
            log.info(LogMarker.CART, "장바구니 저장 By 주문번호 완료 - mid : {}, request : {}, cartSaveCount : {}", mid, request, cartSaveCount);

            /* 장바구니 쿠키 정보 조회, 응답 객체 생성 후 return */
            return this.createCartSaveResponseFromCookie(cartHeader.getCartNo(), mid, cartHeader.getSessionId(), cartSaveCount);
        } catch (CartValidationException e) {
            log.info(LogMarker.VALIDATION_FAIL, "장바구니 저장 By 주문번호 실패 - mid : {}, request : {}, error : {}", mid, request, e.getEscrowApiResult());
            throw new CartValidationException(EscrowApiResult.PROD_VALIDATION_50059);
        } catch (Exception e) {
            log.error("장바구니 저장 By 주문번호 실패 - mid : {}, request : {}, error : {}", mid, request, e);
            throw new CartValidationException(EscrowApiResult.PROD_VALIDATION_50059);
        }
    }

    /**
     * 장바구니 저장 By 구매번호
     */
    public CartSaveResponse saveByPurchaseNo(long mid, CartHeader cartHeader, CartSaveByPurchaseNoRequest request) {
        try {
            /* 요청 파라미터 validation */
            if (request.isValidation()) {
                throw new CartValidationException(EscrowApiResult.PROD_VALIDATION_50059);
            }

            /* 구매번호로 주문했던 주문번호 조회 */
            List<Long> orderNos = cartSlaveService.getOrderNosByPurchaseNo(request.getPurchaseNo());

            /* 장바구니 저장 */
            int cartSaveCount = 0;

            for (long orderNo : orderNos) {
                /* 주문번호로 주문했던 옵션정보 조회 */
                List<OrderOpt> orderOpts = cartSlaveService.getOrderOptByOrderNo(orderNo);

                if (CollectionUtils.isEmpty(orderOpts)) {
                    throw new CartValidationException(EscrowApiResult.PROD_VALIDATION_50059);
                }

                cartSaveCount += this.savePreOrderProdCart(mid, cartHeader, orderNo, orderOpts);
            }

            log.info(LogMarker.CART, "장바구니 저장 By 구매번호 완료 - mid : {}, request : {}, cartSaveCount : {}", mid, request, cartSaveCount);

            /* 장바구니 쿠키 정보 조회, 응답 객체 생성 후 return */
            return this.createCartSaveResponseFromCookie(cartHeader.getCartNo(), mid, cartHeader.getSessionId(), cartSaveCount);
        } catch (CartValidationException e) {
            log.info(LogMarker.VALIDATION_FAIL, "장바구니 저장 By 구매번호 실패 - mid : {}, request : {}, error : {}", mid, request, e.getEscrowApiResult());
            throw new CartValidationException(EscrowApiResult.PROD_VALIDATION_50059);
        } catch (Exception e) {
            log.error("장바구니 저장 By 구매번호 실패 - mid : {}, request : {}, error : {}", mid, request, e);
            throw new CartValidationException(EscrowApiResult.PROD_VALIDATION_50059);
        }
    }

    /**
     * 고객의 장바구니를 신규로 생성한다
     */
    private long createCartSeed(long mid, String sessionId) {
        Cart cart = Cart.create(0, mid, sessionId, "", null);
        cartMapper.createCartSeed(cart);
        return cart.getCartNo();
    }

    /**
     * 장바구니 Merge시
     * 회원 장바구니가 없을경우는 sessionId를 신규로 생성한다.
     * // TODO: 2017- 9- 18 UUID 개선방안 검토
     * 1. UUID에 Random함수를 추가로 붙이는 방안
     * 2. Base62를 사용하는 방안
     */
    private String getSessionId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 단일건 장바구니 삭제
     */
    private int deleteCartSeq(long cartNo, long cartSeq, long mid) {
        Cart cart = new Cart(cartNo, cartSeq);
        cart.setMid(mid);

        return cartMapper.deleteCartSeq(cart);
    }

    /**
     * 장바구니번호를 조회
     * 장바구니 정보가 없을 경우 생성
     */
    private long getSavedCartNo(long mid, String sessionId, long cartNo) {
        // 회원/비회원경우에 따라 장바구니 기본정보 조회
        Cart rtnCart = cartService.selectCartSeed(mid, sessionId, cartNo);

        // 장바구니번호가 없을경우 장바구니를 신규로 생성한다
        if (rtnCart == null || rtnCart.getCartNo() <= 0) {
            return createCartSeed(mid, sessionId);
        } else {
            return rtnCart.getCartNo();
        }
    }

    /**
     * 장바구니 저장 공통
     */
    private int saveCartProcessCommon(CartSave cartSave) {

        boolean isWStyleAppRequest = AppPlatformUtils.isWStyleAppRequest();
        List<Prod> prodList = findProdListForCart(cartSave, isWStyleAppRequest);

        // 장바구니 저장시 상품에 대한 정합성 검사
        cartValidationService.saveCartProdValidation(cartSave, prodList);

        CartType cartType = cartTypeDecider.decideCartType(prodList, isWStyleAppRequest);
        cartSave.setCartType(cartType);

        switch (cartSave.getProdDetailSaveYn()) {
            case "Y":       // 딜(상품)상세 저장일경우
                return prodSaveCommon(cartSave);

            case "M":       // 비회원 회원 merge 일 경우
                return prodSaveMerge(cartSave);

            default:        // 장바구니에서 옵션 변경
                if ("N".equals(cartSave.getCartLimitYn())) {
                    return cartSaveCommon(cartSave);
                }
        }

        return 0;
    }

    /**
     * 상품상세 장바구니 DB저장
     */
    private int prodSaveCommon(CartSave cartSave) {
        // TODO: 2017- 5- 24 저장 대상 상품이 존재하는지 조회

        int rtnValue = 0;
        for (CartOptionSave option : cartSave.getCartOptionSave()) {
            cartValidationService.saveCartOptionValidation(option);

            // 저장상품 존재유무 확인
            ArrayList<Cart> cartList = findDuplicationProd(cartSave, option);
            if (cartList.isEmpty()) {
                // 장바구니 제한이 아닐경우에만 생성됨 2018.11.14
                if ("N".equals(cartSave.getCartLimitYn())) {
                    rtnValue = cartMapper.insertCartProdDetail(cartSave, option, 0); // 장바구니 정보 Insert
                }

                // 구매하기 이동일경우
                if ("Y".equals(cartSave.getSelectionYn())) {
                    cartPathMapper.insertCartPathProd(cartSave, option);
                }

                continue;
            }

            // 장바구니 정보 Update
            // 장바구니통로 저장 여부. 중복저장여부 체크 위해 추가
            boolean insertCartPathYn = false;

            // 존재하는 장바구니 상품 수정
            for (Cart cart : cartList) {
                option.setCartSeq(cart.getCartSeq());
                /*
                 * 상품상세 구매하기시에는 장바구니 정보 Update를 미수행하도록 변경 (2018.11.07)
                 * 장바구니 제한이 아닐경우에만 수정 2018.11.14
                 */
                if (!"Y".equals(cartSave.getSelectionYn()) && "N".equals(cartSave.getCartLimitYn())) {
                    cartMapper.updateCartProd(cartSave, option); // 장바구니 정보 업데이트
                }

                // 구매하기 이동일경우
                if ("Y".equals(cartSave.getSelectionYn()) && !insertCartPathYn) {
                    // 장바구니에서 상품정보 조회 & 장바구니 통로 정보 insert
                    Cart cartForCartPath = cartSelectMapper.selectCartForCartPath(cart.getCartSeq());
                    cartSave.setDealNo(cartForCartPath.getDealNo());
                    option.setCartSeq(cartForCartPath.getCartSeq());
                    option.setDepth(cartForCartPath.getDepth());
                    cartPathMapper.insertCartPathProd(cartSave, option);
                    insertCartPathYn = true;
                }
            }
        }
        return rtnValue;
    }

    /**
     * 비회원 회원 장바구니 Merge DB 저장
     */
    private int prodSaveMerge(CartSave cartSave) {

        for (CartOptionSave option : cartSave.getCartOptionSave()) {
            cartValidationService.saveCartOptionValidation(option);

            // 저장상품 존재유무 확인
            ArrayList<Cart> cartList = findDuplicationProd(cartSave, option);
            if (cartList.isEmpty()) {
                // 장바구니 제한이 아닐경우에만 수정 2018.11.14
                if ("N".equals(cartSave.getCartLimitYn())) {
                    cartMapper.updateNoMemberCartProd(cartSave, option); //cart 정보 업데이트. cart 테이블의 비회원 cart_no 를 회원정보로 업데이트 함
                }

                continue;
            }

            // 장바구니 정보 Update
            // 장바구니통로 저장 여부. 중복저장여부 체크 위해 추가
            boolean insertCartPathYn = false;

            // 존재하는 장바구니 상품 수정
            for (Cart cart : cartList) {
                option.setCartSeq(cart.getCartSeq());
                /*
                 * 상품상세 구매하기시에는 장바구니 정보 Update를 미수행하도록 변경 (2018.11.07)
                 * 장바구니 제한이 아닐경우에만 수정 2018.11.14
                 */
                if (!"Y".equals(cartSave.getSelectionYn()) && "N".equals(cartSave.getCartLimitYn())) {
                    cartMapper.updateCartProd(cartSave, option); //cart 정보 업데이트. 기존 회원일때 장바구니 상품정보를 업데이트 함
                }
                // 구매하기 이동일경우
                if ("Y".equals(cartSave.getSelectionYn()) && !insertCartPathYn) {
                    // 장바구니통로정보 업데이트. cart_path 업데이트. 회원 cart_seq 로 없데이트 함
                    cartMapper.updateCartPathSeq(cartSave, option);
                    insertCartPathYn = true;
                }
            }
        }
        return 0;
    }

    /**
     * 장바구니 DB저장
     * 대상 상품을 장바구니에서 비운 뒤 저장
     */
    private int cartSaveCommon(CartSave cartSave) {

        for (CartOptionSave option : cartSave.getCartOptionSave()) {
            cartValidationService.saveCartOptionValidation(option);
        }

        // 장바구니 해당상품 일괄삭제
        CartType cartType = AppPlatformUtils.decideCartType(cartSave.getBranchId());
        cartMapper.deleteMartCartProdOption(cartSave.getCartNo(), cartSave.getProdNo(), cartSave.getMid(), cartSave.getBranchId(), cartType.name());

        // 옵션종류만큼 저장한다.
        int rtnValue = cartMapper.saveCartProd(cartSave);
        if (rtnValue <= 0) {
            throw new InvalidRequestParameterException(CART_ACTION_SAVE, Constants.CART_SAVE);
        }
        return rtnValue;
    }

    private List<Prod> findProdListForCart(CartSave cartSave, boolean isWStyleAppRequest){
        if ("M".equals(cartSave.getProdDetailSaveYn()) || isWStyleAppRequest) {
            return prdService.optionSelectV2(PrdServiceHelper.createProdOptionsFrom(cartSave), PrdServiceHelper.DBType.SLAVE, cartSave.getMid());
        }
        return Collections.emptyList();
    }

    private ArrayList<Cart> findDuplicationProd(CartSave cartSave, CartOptionSave option) {
        CartType cartType = AppPlatformUtils.decideCartType(cartSave.getBranchId());
        return cartSelectMapper.selectCartProdDetail(
            cartSave.getCartNo(), cartSave.getProdNo(), option.getOptNo(), option.getTopt1Val(),
            option.getTopt2Val(), cartSave.getMid(), cartSave.getBranchId(), cartType.name());
    }

    /**
     * 장바구니 주문정보를 생성한다.
     */
    private CartPathSeed saveCartPathSeed(long cartNo, long mid, String sessionId) {
        CartPathSeed cartPathSeed = new CartPathSeed();
        cartPathSeed.setCartNo(cartNo);
        cartPathSeed.setMid(mid);
        cartPathSeed.setSessionId(sessionId);
        cartPathMapper.createCartPathSeed(cartPathSeed);
        return cartPathSeed;
    }

    /**
     * CartSaveResponse 객체 생성
     */
    private CartSaveResponse createCartSaveResponse(int cartSaveCount, long cartPathNo) {
        CartSaveResponse cartSaveResponse = new CartSaveResponse();
        cartSaveResponse.setCartSaveCount(cartSaveCount);
        cartSaveResponse.setCartPathNo(cartPathNo);

        return cartSaveResponse;
    }

    /**
     * 저장/삭제/수정 등에 작업이후 장바구니 쿠키정보를 조회해서 리턴해준다.
     */
    private CartSaveResponse createCartSaveResponseFromCookie(long cartNo, long mid, String sessionId, int successCount) {
        CartHeader cartHeader = cartSelectMapper.selectCartCookieInfo(cartNo, mid, sessionId);

        CartSaveResponse cartSaveResponse = new CartSaveResponse();
        cartSaveResponse.setCartHeader(cartHeader);
        cartSaveResponse.setCartSaveCount(successCount);

        return cartSaveResponse;
    }

    /**
     * 구매하기 시 장바구니통로번호를 추가로 리턴해준다.
     * 저장/삭제/수정 등에 작업이후 장바구니 쿠키정보를 조회해서 리턴해준다.
     */
    private CartSaveResponse createCartSaveResponseFromCookie(long cartNo, long mid, String sessionId, int successCount, long cartPathNo, String userAgentType) {
        CartHeader cartHeader = cartSlaveService.getCartCookieInfo(cartNo, mid, sessionId);
        // 비회원 && (플랫폼 APP or MWEB) cartQty 0으로 보냄.
        if (mid == 0 && (UserAgentType.APP.name().equals(userAgentType) || UserAgentType.MWEB.name().equals(userAgentType))) {
            cartHeader.setCartQty(0);
            cartHeader.setMartQty(0);
            cartHeader.setWstyleQty(0);
        }

        CartSaveResponse cartSaveResponse = new CartSaveResponse();
        cartSaveResponse.setCartHeader(cartHeader);
        cartSaveResponse.setCartSaveCount(successCount);
        cartSaveResponse.setCartPathNo(cartPathNo);

        return cartSaveResponse;
    }

    @VisibleForTesting
    Set<Long> extractProdNo(CartDelete cartDelete) {
        try {
            Cart cart = new Cart();
            cart.setMid(cartDelete.getMid());
            cart.setCartNo(cartDelete.getCartNo());

            List<Cart> carts = cartSelectMapper.selectCartList(cart);
            if (CollectionUtils.isEmpty(carts)) {
                return Collections.emptySet();
            }

            return carts.stream()
                .map(Cart::getProdNo)
                .collect(Collectors.toSet());

        } catch (Exception e) {
            log.error("CartDelete : {}", cartDelete, e);
            return Collections.emptySet();
        }
    }

    /**
     *  기주문상품 장바구니 저장
     */
    private int savePreOrderProdCart(long mid, CartHeader cartHeader, long orderNo, List<OrderOpt> orderOpts) throws Exception {
        /* 주문번호로 주문했던 주문상품 조회 */
        OrderProd orderProd = Optional.ofNullable(cartSlaveService.getOrderProdByOrderNo(orderNo))
            .orElseThrow(() -> new CartValidationException(EscrowApiResult.PROD_VALIDATION_50059));

        List<CartOptionSave> cartOptionSaves = CartOptionSaveCreator.from(orderOpts);
        ProdCartSave prodCartSave = ProdCartSave.create(orderProd.getProdNo(), cartOptionSaves);

        DealCartSave dealCartSave = DealCartSave.builder()
            .cartNo(cartHeader.getCartNo())
            .mid(mid)
            .sessionId(cartHeader.getSessionId())
            .selectionYn("N")
            .dealYn("N")
            .branchId(orderProd.getBranchId())
            .prodCartSave(Collections.singletonList(prodCartSave))
            .build();

        /* 상품상세 장바구니저장/구매 상품 관련 validation */
        this.saveProdCartValidation(dealCartSave);

        /* 상품상세 장바구니저장/구매 상품 관련 validation 이후 위 prodCartSave 와 값이 달라질 수 있어서 새로 생성 */
        ProdCartSave finalProdCartSave = dealCartSave.getProdCartSave().get(0);

        /* 장바구니 제한이 아닐경우에만 진행 */
        if (!"N".equals(finalProdCartSave.getCartLimitYn())) {
            return 0;
        }

        /* 장바구니번호 조회 */
        long cartNo = this.getSavedCartNo(mid, cartHeader.getSessionId(), cartHeader.getCartNo());
        dealCartSave.setCartNo(cartNo); // 최신화

        /* 상품가격 조회 */
        List<Prod> prods = productService.getProducts(dealCartSave);
        long salePrice = prods.stream()
            .filter(p -> p.getProdNo() == finalProdCartSave.getProdNo())
            .findFirst()
            .map(Prod::getSale)
            .map(Sale::getSalePrice)
            .orElseThrow(() -> new CartValidationException(EscrowApiResult.PROD_VALIDATION_50059));

        CartSave cartSave = CartSave.builder()
            .cartNo(cartNo)
            .mid(dealCartSave.getMid())
            .sessionId(dealCartSave.getSessionId())
            .prodNo(finalProdCartSave.getProdNo())
            .salePrice(salePrice)
            .selectionYn("N")
            .cartLimitYn(finalProdCartSave.getCartLimitYn())
            .cartOptionSave(finalProdCartSave.getCartOptionSave())
            .branchId(dealCartSave.getBranchId())
            .build();

        /* 장바구니 저장시 상품에 대한 정합성 검사 */
        cartValidationService.saveCartProdValidation(cartSave, prods);

        /* WStyle 이면 cartType 변경 */
        boolean isWStyleAppRequest = AppPlatformUtils.isWStyleAppRequest();
        CartType cartType = cartTypeDecider.decideCartType(prods, isWStyleAppRequest);
        cartSave.setCartType(cartType);

        /* 장바구니 저장 */
        int cartSaveCount = this.getSavePreOrderProdCartCount(cartSave);

        /* 장바구니 제한 수량 초과 상품 삭제 처리 */
        cartService.deleteCartProdCountLimitOver(cartNo, isWStyleAppRequest ? CartType.WST : cartSave.getCartType());

        return cartSaveCount;
    }

    /**
     * 기주문 상품 장바구니 저장 카운트 조회
     */
    private int getSavePreOrderProdCartCount(CartSave cartSave) {
        int cartSaveCount = 0;

        /* 장바구니 저장 */
        for (CartOptionSave cartOptionSave : cartSave.getCartOptionSave()) {
            /* 옵션저장 검증 */
            cartValidationService.saveCartOptionValidation(cartOptionSave);

            /* 저장상품 존재유무 확인 */
            List<Cart> cartList = this.findDuplicationProd(cartSave, cartOptionSave);

            /* 존재하지않는 장바구니 상품 생성 */
            if (CollectionUtils.isEmpty(cartList)) {
                cartSaveCount += cartMapper.insertCartProdDetail(cartSave, cartOptionSave, 0);
                continue;
            }

            /* 존재하는 장바구니 상품 수정 */
            for (Cart cart : cartList) {
                cartOptionSave.setCartSeq(cart.getCartSeq());
                cartOptionSave.setQty(cartOptionSave.getQty() + cart.getQty()); // 요청한 수량 + 기존 장바구니 수량
                cartSaveCount += cartMapper.updateCartProd(cartSave, cartOptionSave);
            }
        }

        return cartSaveCount;
    }
}
