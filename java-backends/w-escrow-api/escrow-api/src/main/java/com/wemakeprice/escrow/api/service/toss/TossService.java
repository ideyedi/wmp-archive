package com.wemakeprice.escrow.api.service.toss;

import com.wemakeprice.escrow.api.config.db.construct.TransactionManagerName;
import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.core.exception.TossOrderRequestRuntimeException;
import com.wemakeprice.escrow.api.mapper.order.CartMapper;
import com.wemakeprice.escrow.api.mapper.order.CartPathMapper;
import com.wemakeprice.escrow.api.mapper.order.CartSelectMapper;
import com.wemakeprice.escrow.api.service.cart.CartService;
import com.wemakeprice.escrow.api.service.cart.CartValidationService;
import com.wemakeprice.escrow.api.service.cart.PrdService;
import com.wemakeprice.escrow.api.service.cart.PrdServiceHelper;
import com.wemakeprice.escrow.api.service.slave.cart.CartSlaveService;
import com.wemakeprice.escrow.api.service.user.UserInfoService;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.Cart.CartType;
import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.cart.CartPathSeed;
import com.wemakeprice.escrow.common.dto.cart.CartRequest;
import com.wemakeprice.escrow.common.dto.cart.CartSave;
import com.wemakeprice.escrow.common.dto.cart.CartShipPolicyNo;
import com.wemakeprice.escrow.common.dto.cart.DealCartSave;
import com.wemakeprice.escrow.common.dto.cart.ProdCartSave;
import com.wemakeprice.escrow.common.dto.cart.SearchType;
import com.wemakeprice.escrow.common.dto.prod.OptionProd;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.dto.toss.cart.TossCartProduct;
import com.wemakeprice.escrow.common.dto.toss.order.TossOrderProduct;
import com.wemakeprice.escrow.common.dto.toss.order.TossOrderProductOption;
import com.wemakeprice.escrow.common.dto.toss.request.TossGetCartsRequest;
import com.wemakeprice.escrow.common.dto.toss.request.TossOrderRequest;
import com.wemakeprice.escrow.common.dto.toss.response.TossGetCartsResponse;
import com.wemakeprice.escrow.common.dto.toss.response.TossOrderResponse;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.order.cart.bundle.CartShipPolicyNoService;
import com.wemakeprice.order.cart.creator.CartOptionSaveCreator;
import com.wemakeprice.order.cart.creator.CartPathSeedCreator;
import com.wemakeprice.order.cart.creator.CartRequestCreator;
import com.wemakeprice.order.cart.creator.CartSaveCreator;
import com.wemakeprice.order.cart.creator.DealCartSaveCreator;
import com.wemakeprice.order.cart.creator.ProdCartSaveCreator;
import com.wemakeprice.order.cart.validator.CartValidateAggregator;
import com.wemakeprice.order.product.OptionProdCreator;
import com.wemakeprice.order.product.Products;
import com.wemakeprice.order.stock.crawling.CartStockCrawlingFaker;
import com.wemakeprice.order.toss.creator.TossCartProductCreator;
import com.wemakeprice.order.toss.creator.TossGetCartsResponseCreator;
import com.wemakeprice.order.toss.creator.TossOrderResponseCreator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
@Service
public class TossService {

    private final CartService cartService;
    private final CartShipPolicyNoService cartShipPolicyNoService;
    private final CartSlaveService cartSlaveService;
    private final CartValidationService cartValidationService;
    private final PrdService prdService;
    private final UserInfoService userInfoService;
    private final CartStockCrawlingFaker cartStockCrawlingFaker;
    private final CartValidateAggregator cartValidateAggregator;
    private final TossCartProductCreator tossCartProductCreator;
    private final CartMapper cartMapper;
    private final CartPathMapper cartPathMapper;
    private final CartSelectMapper cartSelectMapper;

    @Transactional(value = TransactionManagerName.ESCROW, isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public TossGetCartsResponse getCarts(String wmpUserAgent, TossGetCartsRequest request) {
        long mid = Long.parseLong(request.getCustomerId());
        long memberCartNo = this.getCartNo(mid);
        Cart cartSeed = this.getCartSeed(mid, memberCartNo);
        CartRequest cartRequest = CartRequestCreator.of(cartSeed, "N", "APP", wmpUserAgent, CartType.NORMAL, SearchType.CART); // 토스는 앱만 있어서 agentType 고정값 적용
        User user = userInfoService.userInfo(mid);
        Cart cart = cartRequest.getCart();

        // 장바구니조회 Validation
        cartValidationService.selectCartValidation(cart.getMid(), cart.getSessionId(), cart.getCartNo(), user.getUserStatus());

        /*
         * 장바구니 상품정렬
         * 1. 상품별 옵션모음
         * 2. 상품 API 에서 상품정보 Setting
         * 3. 배송정책별 묶음배송 모음
         */
        List<CartShipPolicyNo> cartShipPolicyNos = cartShipPolicyNoService.getCartShipPolicyNos(cartRequest, user);

        // 장바구니 제한 수량 초과 상품 삭제 처리
        cartService.deleteCartProdCountLimitOver(cartSeed.getCartNo(), cartRequest.getCartType());

        // 장바구니 재고를 크롤링하는 비회원 유저에게 가짜 재고값을 준다
        cartStockCrawlingFaker.fakeProductStockIfCrawling(user.isMember(), cartShipPolicyNos);

        // 응답 매핑
        List<TossCartProduct> cartProducts = tossCartProductCreator.of(cartShipPolicyNos, request);
        return TossGetCartsResponseCreator.success(cartProducts);
    }

    @Transactional(value = TransactionManagerName.ESCROW, isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public TossOrderResponse orderRequest(String xRequestId, TossOrderRequest request) {
        long mid = Long.parseLong(request.getCustomerId());
        long memberCartNo = this.getCartNo(mid);
        Cart cartSeed = this.getCartSeed(mid, memberCartNo);
        CartSave cartSave = CartSaveCreator.from(cartSeed);

        // 장바구니 구매하기 필수 조건 체크
        cartValidationService.updateCartSelection(cartSave);

        User user = userInfoService.userInfo(mid);
        List<OptionProd> optionProds = OptionProdCreator.from(request.getProducts());
        List<Prod> prods = prdService.optionSelectV2(optionProds, PrdServiceHelper.DBType.SLAVE, mid);
        Products products = Products.create(prods);

        // 장바구니통로 등록
        CartPathSeed cartPathSeed = CartPathSeedCreator.from(cartSave);
        cartPathMapper.createCartPathSeed(cartPathSeed);

        for (TossOrderProduct orderProduct : request.getProducts()) {
            try {
                long prodNo = Long.parseLong(orderProduct.getProductId());
                Prod prod = products.getOptional(prodNo).orElseThrow(() -> new CartValidationException(EscrowApiResult.CART_PURCHASE_VALIDATION_50201));

                for (TossOrderProductOption selectedOption : orderProduct.getSelectedOptions()) {
                    long cartSeq = selectedOption.getCartSeq();

                    // 장바구니에서 상품정보 조회
                    Cart cartForCartPath = this.getCartForCartPath(cartSeq);
                    cartForCartPath.setCartPathNo(cartPathSeed.getCartPathNo());
                    cartForCartPath.setQty(selectedOption.getQuantity());

                    CartOptionSave cartOptionSave = CartOptionSaveCreator.from(cartForCartPath);
                    ProdCartSave prodCartSave = ProdCartSaveCreator.of(prodNo, cartOptionSave);
                    DealCartSave dealCartSave = DealCartSaveCreator.of(cartForCartPath, "N", prodCartSave);

                    // 상품상세 장바구니저장/구매 상품 관련 유효성 체크
                    cartValidateAggregator.validate(dealCartSave, user, prod);

                    // 구매하기 이동시 대상 상품에 수량을 변경
                    cartMapper.updatePurchaseProd(cartSave, cartOptionSave);

                    // 장바구니 통로 정보 등록
                    cartPathMapper.insertCartPathCart(cartForCartPath);
                }
            } catch (CartValidationException e) {
                log.info("[TOSS][orderRequest][X-Request-Id={}] CartValidationException", xRequestId, e);
                TossOrderResponse response = TossOrderResponseCreator.fail(e.getMessage(), orderProduct.getProductId());
                throw new TossOrderRequestRuntimeException(response);
            }
        }

        // 응답 매핑
        return TossOrderResponseCreator.success(cartPathSeed.getCartPathNo());
    }

    private long getCartNo(long mid) {
        Long cartNo = cartSlaveService.getCartNo(mid, "");

        if (cartNo == null || cartNo <= 0L) {
            throw new CartValidationException(EscrowApiResult.CART_NO_DIFFERENT);
        }

        return cartNo;
    }

    private Cart getCartSeed(long mid, long memberCartNo) {
        Cart cartSeed = cartSlaveService.getCartSeedInfo(mid, null, memberCartNo);

        if (cartSeed == null) {
            throw new CartValidationException(EscrowApiResult.CART_COOKIE_INFO_STATUS);
        }

        if (cartSeed.getCartNo() != memberCartNo) {
            throw new CartValidationException(EscrowApiResult.CART_NO_DIFFERENT);
        }

        return cartSeed;
    }

    private Cart getCartForCartPath(long cartSeq) {
        Cart cartForCartPath = cartSelectMapper.selectCartForCartPath(cartSeq);

        if (cartForCartPath == null) {
            throw new CartValidationException(EscrowApiResult.CART_PURCHASE_VALIDATION_50218);
        }

        return cartForCartPath;
    }
}
