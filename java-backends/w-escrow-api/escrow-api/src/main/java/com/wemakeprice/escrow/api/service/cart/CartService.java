package com.wemakeprice.escrow.api.service.cart;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_COMMON_VALIDATION_50302;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_NO_DIFFERENT;

import com.wemakeprice.escrow.api.config.db.construct.TransactionManagerName;
import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.mapper.order.CartMapper;
import com.wemakeprice.escrow.api.mapper.order.CartSelectMapper;
import com.wemakeprice.escrow.api.service.slave.cart.CartSlaveService;
import com.wemakeprice.escrow.api.service.user.UserInfoService;
import com.wemakeprice.escrow.api.util.AppPlatformUtils;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.Cart.CartType;
import com.wemakeprice.escrow.common.dto.cart.CartOptionParam;
import com.wemakeprice.escrow.common.dto.cart.CartOptionResponse;
import com.wemakeprice.escrow.common.dto.cart.CartRequest;
import com.wemakeprice.escrow.common.dto.cart.CartResponse;
import com.wemakeprice.escrow.common.dto.cart.CartShipPolicyNo;
import com.wemakeprice.escrow.common.dto.cart.JsonOptionResponse;
import com.wemakeprice.escrow.common.dto.cart.SearchType;
import com.wemakeprice.escrow.common.dto.prod.Etc;
import com.wemakeprice.escrow.common.dto.prod.OptionSel;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.green.web.client.header.UserDeviceOsType;
import com.wemakeprice.order.LogMarker;
import com.wemakeprice.order.cart.bundle.CartShipPolicyNoService;
import com.wemakeprice.order.cart.bundle.MartBranchGroupService;
import com.wemakeprice.order.stock.crawling.CartStockCrawlingFaker;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

/**
 * Created by we on 2017- 2- 14.
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class CartService {

    private static final int CART_MAX_COUNT = 100;

    private final CartMapper cartMapper;
    private final CartSelectMapper cartSelectMapper;

    private final PrdService prdService;
    private final UserInfoService userInfoService;
    private final CartSortService cartSortService;
    private final CartSlaveService cartSlaveService;

    private final CartValidationService cartValidationService;
    private final CartShipPolicyNoService cartShipPolicyNoService;
    private final CartStockCrawlingFaker cartStockCrawlingFaker;
    private final MartBranchGroupService martBranchGroupService;

    /**
     * 회원 / 비회원 장바구니 기본정보 조회
     * 장바구니 번호가 없거나, 장바구니번호(쿠키:DB)가 상이할경우 Exception 혹은 NULL 리턴
     */
    public Cart selectCartSeed(long mid, String sessionId, long cartNo) {

        // 회원/비회원에 따라 장바구니번호를 다르게 조회함.
        Long rtnCartNo = cartSlaveService.getCartNo(mid, sessionId);
        // 조회한 결과가 없을경우는 빈객체 리턴
        if (rtnCartNo == null || rtnCartNo <= 0) {
            return null;
        }

        // 저장된 장바구니번호와 조회한 장바구니 번호가 동일한지 체크
        // 2개의 정보가 다를경우는 Exception 발생 (타인정보 노출 방지용)
        if (cartNo >= 0 && rtnCartNo != cartNo) {
            log.info(LogMarker.CART, "DB 장바구니번호 : {}, 쿠키 장바구니번호 : {}, 쿠키 m_id : {}", rtnCartNo, cartNo, mid);
            throw new CartValidationException(CART_NO_DIFFERENT, CART_NO_DIFFERENT.getMessage());
        }

        // 장바구니 기본정보 조회
        return cartSlaveService.getCartSeedInfo(mid, sessionId, cartNo);
    }

    /**
     * 고객의 장바구니를 조회한다
     */
    @Transactional(value = TransactionManagerName.ESCROW, isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public CartResponse selectCart(CartRequest cartRequest) {
        // 장바구니 기본정보를 조회
        Cart cartSeedInfo = cartSlaveService.getCartSeedInfo(cartRequest.getMid(), cartRequest.getSessionId(), cartRequest.getCartNo());
        if (cartSeedInfo == null) { // 고객에 장바구니 정보가 없을 경우 빈 객체 응답.
            return new CartResponse();
        }
        if (cartSeedInfo.getCartNo() != cartRequest.getCartNo()) {
            throw new CartValidationException(CART_NO_DIFFERENT, CART_NO_DIFFERENT.getMessage());
        }

        // 회원정보조회
        User user = userInfoService.userInfo(cartRequest.getMid());

        Cart cart = cartRequest.getCart();
        cartValidationService.selectCartValidation(cart.getMid(), cart.getSessionId(), cart.getCartNo(), user.getUserStatus());

        /*
         * 장바구니 상품정렬
         * 1. 상품별 옵션모음
         * 2. 상품 API에서 상품정보 Setting
         * 3. 배송정책별 묶음배송 모음
         */
        List<CartShipPolicyNo> rtnCartList = cartShipPolicyNoService.getCartShipPolicyNos(cartRequest, user);

        // 장바구니 제한 수량 초과 상품 삭제 처리
        this.deleteCartProdCountLimitOver(cartSeedInfo.getCartNo(), cartRequest.getCartType());

        cartStockCrawlingFaker.fakeProductStockIfCrawling(user.isMember(), rtnCartList);

        // CartNo,mid,sessionId정보 Return 객체에 저장
        CartResponse cartResponse = new CartResponse();
        cartResponse.setCartNo(cartSeedInfo.getCartNo());
        cartResponse.setMid(cartSeedInfo.getMid());
        cartResponse.setSessionId(cartSeedInfo.getSessionId());
        cartResponse.setCartShipPolicyNoList(rtnCartList);
        cartResponse.setMartBranchGroupList(martBranchGroupService.createGroup(cartRequest, rtnCartList));
        cartResponse.setUser(user);
        cartResponse.setCartListLength(this.getCartProdListCount(rtnCartList));
        cartResponse.setPlatForm(EscrowStringUtils.NVL(cartRequest.getAgentType()));
        cartResponse.setOsType((cartRequest.getUserDeviceInfo().getUserDeviceOsType() == UserDeviceOsType.IOS) ? UserDeviceOsType.IOS.toString() : "");

        return cartResponse;
    }

    /**
     * 장바구니옵션수정-조회
     */
    public CartOptionResponse selectOption(CartOptionParam optParam, String agentType) {

        // 상품정보 조회
        List<Prod> prodList = prdService.optionAllV2(PrdServiceHelper.createProdOption(optParam), PrdServiceHelper.DBType.SLAVE, optParam.getMid());
        if (CollectionUtils.isEmpty(prodList)) {
            throw new CartValidationException(CART_COMMON_VALIDATION_50302, CART_COMMON_VALIDATION_50302.getMessage());
        }

        User user = userInfoService.userInfo(optParam.getMid());
        Prod prod = prodList.get(0);
        Etc etc = prod.getEtc();

        // 성인 상품은 성인인증여부에 이미지 처리
        boolean isAdult = true;
        String adultImgUrl = null;
        if ("Y".equals(etc.getAdultLimitYn()) && !Boolean.TRUE.equals(user.getIsAdult())) {
            if (UserAgentType.APP.name().equals(agentType) || UserAgentType.MWEB.name().equals(agentType)) {
                adultImgUrl = Constants.PROD_ADULT_IMAGE_MOBILE;
            } else {
                adultImgUrl = Constants.PROD_ADULT_IMAGE_PC;
            }
            isAdult = false;
        }

        // 장바구니 상품정보 조회
        List<Cart> rtnCartList = this.selectCartProdOptionList(optParam, agentType, user);

        CartOptionResponse cartOptionResponse = new CartOptionResponse();
        cartOptionResponse.setCartNo(optParam.getCartNo());
        cartOptionResponse.setMid(optParam.getMid());
        cartOptionResponse.setSessionId(optParam.getSessionId());
        cartOptionResponse.setProdNo(optParam.getProdNo());
        cartOptionResponse.setProd(prod);
        cartOptionResponse.setOptTitles(prod.getOption().getSel().getOptTitles());
        cartOptionResponse.setAdult(isAdult);
        cartOptionResponse.setAdultImgUrl(adultImgUrl);
        cartOptionResponse.setCartList(rtnCartList);
        return cartOptionResponse;
    }

    /**
     * Front
     * 장바구니 옵션수정에서 사용할 Json Data 조회
     */
    public JsonOptionResponse selectJsonOption(CartOptionParam optParam, String agentType) {
        //상품정보 조회
        List<Prod> prodList = prdService.optionAllV2(PrdServiceHelper.createProdOption(optParam), PrdServiceHelper.DBType.SLAVE, optParam.getMid());
        if (CollectionUtils.isEmpty(prodList)) {
            throw new CartValidationException(CART_COMMON_VALIDATION_50302, CART_COMMON_VALIDATION_50302.getMessage());
        }

        Prod prod = prodList.get(0);
        OptionSel optionSel = prod.getOption().getSel();

        JsonOptionResponse jsonOptionResponse = new JsonOptionResponse();
        jsonOptionResponse.setDepth(optionSel.getOptDepth());
        jsonOptionResponse.setOptTitles(optionSel.getOptTitles());
        jsonOptionResponse.setCartList(this.selectCartProdOptionList(optParam, agentType, null));
        jsonOptionResponse.setOptionSel(optionSel);
        return jsonOptionResponse;
    }

    /**
     * 장바구니 제한 수량을 초과하는 상품을 삭제한다
     * CART_MAX_COUNT : 100개 고정
     */
    @Transactional(value = TransactionManagerName.ESCROW, isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public void deleteCartProdCountLimitOver(long cartNo, CartType cartType) {
        // slave 조회로 변경
        int prodCount = cartSlaveService.selectSlaveCartProdLimitCount(cartNo, cartType);
        int cartMaxOverCount = prodCount - CART_MAX_COUNT;
        if (cartMaxOverCount <= 0) {
            return;
        }

        // slave 조회로 변경
        List<String> deleteProdList = cartSlaveService.selectSlaveCartProdLimitList(cartNo, cartMaxOverCount, cartType);
        if (CollectionUtils.isEmpty(deleteProdList)) {
            return;
        }

        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("cartNo", cartNo);
        paramMap.put("deleteProdList", deleteProdList);
        paramMap.put("cartType", cartType);
        cartMapper.deleteCartProdLimitList(paramMap);
    }

    /**
     * 장바구니 상품 갯수 조회.
     */
    private int getCartProdListCount(List<CartShipPolicyNo> cartShipPolicyNoList) {
        return cartShipPolicyNoList.stream()
            .mapToInt(cartShipPolicyNo -> cartShipPolicyNo.getCartList().size())
            .sum();
    }

    /**
     * 장바구니에 저장되어 있는 상품정보를 조회
     */
    private List<Cart> selectCartProdOptionList(CartOptionParam optParam, String agentType, User user) {
        optParam.setCartType(AppPlatformUtils.decideCartType(optParam.getBranchId()).name());

        List<Cart> cartList = cartSelectMapper.selectOptionList(optParam);
        CartRequest cartRequest = CartRequest.create(optParam.getMid(), null, agentType, "N", SearchType.OPTION);
        Boolean isAdult = user == null ? null : user.getIsAdult();

        CartProductSortCollection cartProductSortCollection = cartSortService.getCartProductSortCollection(cartRequest, cartList, isAdult);
        return cartProductSortCollection.getCarts();
    }
}
