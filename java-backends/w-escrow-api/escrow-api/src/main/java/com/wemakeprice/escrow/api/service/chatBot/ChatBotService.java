package com.wemakeprice.escrow.api.service.chatBot;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CHATBOT_ERROR;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.core.exception.ChatBotValidationException;
import com.wemakeprice.escrow.api.mapper.order.CartSelectMapper;
import com.wemakeprice.escrow.api.service.cart.CartProductSortCollection;
import com.wemakeprice.escrow.api.service.cart.CartService;
import com.wemakeprice.escrow.api.service.cart.CartSortService;
import com.wemakeprice.escrow.api.service.cart.CartValidationService;
import com.wemakeprice.escrow.api.service.user.UserInfoService;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartRequest;
import com.wemakeprice.escrow.common.dto.cart.CartShipPolicyNo;
import com.wemakeprice.escrow.common.dto.cart.SearchType;
import com.wemakeprice.escrow.common.dto.chatBot.ChatBotCart;
import com.wemakeprice.escrow.common.dto.chatBot.ChatBotCartOption;
import com.wemakeprice.escrow.common.dto.chatBot.ChatBotCartResponse;
import com.wemakeprice.escrow.common.dto.chatBot.ChatBotCartShipPolicyNo;
import com.wemakeprice.escrow.common.dto.chatBot.ChatBotShip;
import com.wemakeprice.escrow.common.dto.prod.Ship;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.green.web.client.ResourceClientException;
import com.wemakeprice.green.web.client.header.CartHeader;
import com.wemakeprice.green.web.client.util.ResourceExceptionUtils;
import com.wemakeprice.order.cart.bundle.BundleResult;
import com.wemakeprice.order.cart.bundle.CartBundleService;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Created by 주문개발팀 on 2019- 1- 18.
 * 위메프 ChatBot 장바구니 관련 정보 제공
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class ChatBotService {

    private final CartSelectMapper cartSelectMapper;
    private final CartService cartService;
    private final UserInfoService userInfoService;
    private final CartValidationService cartValidationService;
    private final CartSortService cartSortService;
    private final CartBundleService cartBundleService;

    private static final String UNDEFINED_ERROR = "알 수 없는 에러가 발생했습니다.";

    /**
     * ChatBot에서 요청한 고객의 장바구니 조회 정보를 제공한다.
     */
    public ChatBotCartResponse chatBotCartList(Long mid, CartHeader cartHeader) {

        /*
         * ChatBot 장바구니 조회에 필요한 값 세팅
         * 1. agentType : PC 고정
         * 2. cart 객체 값 생성
         * 3. 제휴채널 없음 고정 : null
         */
        try {
            // ChatBot AgentType은 항상 PC로만 설정
            String agentType = "PC";
            Cart cart = Cart.create(cartHeader.getCartNo(), mid, cartHeader.getSessionId(), "N", null);
            // 비회원이면서 장바구니 번호가 없을경우
            if (cart.getMid() <= 0 && cart.getCartNo() <= 0) {
                return new ChatBotCartResponse();
            }

            // 장바구니 기본정보를 조회
            Cart cartInfo = cartService.selectCartSeed(cart.getMid(), cart.getSessionId(), cart.getCartNo());
            // 고객에 장바구니번호가 없음
            if (cartInfo == null) {
                return new ChatBotCartResponse();
            }

            // 회원정보 조회
            User user = userInfoService.userInfo(cart.getMid());

            // 장바구니조회 Validation
            cartValidationService.selectCartValidation(cart.getMid(), cart.getSessionId(), cart.getCartNo(), user.getUserStatus());

            /*
             * 장바구니 상품정렬
             * 1. 상품별 옵션모음
             * 2. 상품API에서 상품정보 Setting
             * 3. 배송정책별 묶음배송 모음
             */
            CartRequest request = CartRequest.create(cartInfo.getMid(), cart.getAffiliateCd(), agentType, cart.getSelectionYn(), SearchType.CHATBOT);
            ArrayList<Cart> cartList = cartSelectMapper.selectCartListForAll(cart);

            CartProductSortCollection cartProductSortCollection = cartSortService.getCartProductSortCollection(request, cartList, user.getIsAdult());
            List<Cart> prodOptionList = cartProductSortCollection.getCarts();

            // 3 : 묶음배송 Json 형식 생성
            BundleResult bundle = cartBundleService.toBundle(prodOptionList);
            List<CartShipPolicyNo> bundleCartList = bundle.getBundles();

            List<ChatBotCartShipPolicyNo> chatBotCartShipPolicyNoList = this.makeChatBotCartShipPolicyNoList(bundleCartList);

            ChatBotCartResponse chatBotCartResponse = new ChatBotCartResponse();
            chatBotCartResponse.setCartNo(cartInfo.getCartNo());
            chatBotCartResponse.setMid(cartInfo.getMid());
            chatBotCartResponse.setChatBotCartShipPolicyNoList(chatBotCartShipPolicyNoList);

            return chatBotCartResponse;

        } catch (CartValidationException ce) {
            throw new ChatBotValidationException(CHATBOT_ERROR, ce.getMessage());
        } catch (ResourceClientException re) {
            // HttpStatus 가 422 일 경우에만 ChatBotValidationException 로 정의
            if (re.getHttpStatus() == 422) {
                String errorMessage;
                try {
                    errorMessage = ResourceExceptionUtils.getResponseError(re).getDetail();
                } catch (Exception ee) {
                    // 만약 넘어온 데이터가 규격에 맞지 않는다는 등, 오류가 발생하면 알 수 없는 오류라고 정의
                    throw new ChatBotValidationException(CHATBOT_ERROR, UNDEFINED_ERROR);
                }
                throw new ChatBotValidationException(CHATBOT_ERROR, errorMessage);
            } else {
                throw new ResourceClientException(CHATBOT_ERROR.getMessage(), re);
            }

        } catch (Exception e) {
            log.info("CHATBOT_ERROR - cartHeader: {}", cartHeader);
            throw new ChatBotValidationException(CHATBOT_ERROR, e.getMessage());
        }
    }

    /**
     * 묶음배송 / 일반배송 유형별 배송정보 저장
     */
    private List<ChatBotCartShipPolicyNo> makeChatBotCartShipPolicyNoList(List<CartShipPolicyNo> cartShipPolicyNoList) {

        return cartShipPolicyNoList.stream()
            .map(cartShipPolicyNo -> {
                List<ChatBotCart> chatBotCartList = this.makeChatBotCartList(cartShipPolicyNo);

                ChatBotCartShipPolicyNo chatBotCartShipPolicyNo = new ChatBotCartShipPolicyNo();
                chatBotCartShipPolicyNo.setShipPolicyNo(cartShipPolicyNo.getShipPolicyNo());
                chatBotCartShipPolicyNo.setShipSalePrice(cartShipPolicyNo.getShipSalePrice());
                chatBotCartShipPolicyNo.setFreeCondition(cartShipPolicyNo.getFreeCondition());
                chatBotCartShipPolicyNo.setShipProdNo(cartShipPolicyNo.getShipProdNo());
                chatBotCartShipPolicyNo.setPrepaymentYn(cartShipPolicyNo.getPrepaymentYn());
                chatBotCartShipPolicyNo.setChatBotCartList(chatBotCartList);

                return chatBotCartShipPolicyNo;
            })
            .collect(Collectors.toList());
    }

    /**
     * 상품정보 저장
     */
    private List<ChatBotCart> makeChatBotCartList(CartShipPolicyNo cartShipPolicyNo) {

        return cartShipPolicyNo.getCartList().stream()
            .map(cart -> {
                ChatBotShip chatBotShip = this.makeChatBotShip(cart.getShip());
                List<ChatBotCartOption> chatBotCartOptionList = this.makeChatBotCartOptionList(cart);

                ChatBotCart chatBotCart = new ChatBotCart();
                chatBotCart.setProdNo(cart.getProdNo());
                chatBotCart.setOptNo(cart.getOptNo());
                chatBotCart.setProdTopt1Title(cart.getProdTopt1Title());
                chatBotCart.setProdTopt2Title(cart.getProdTopt2Title());
                chatBotCart.setTopt1Title(cart.getTopt1Title());
                chatBotCart.setTopt2Title(cart.getTopt2Title());
                chatBotCart.setTopt1Val(cart.getTopt1Val());
                chatBotCart.setTopt2Val(cart.getTopt2Val());
                chatBotCart.setQty(cart.getQty());
                chatBotCart.setShipPolicyNo(cart.getShipPolicyNo());
                chatBotCart.setSaleStatus(cart.getSaleStatus());
                chatBotCart.setOptYn(cart.getOptYn());
                chatBotCart.setTxtOptYn(cart.getTxtOptYn());
                chatBotCart.setProdNm(cart.getProdNm());
                chatBotCart.setMallNm(cart.getPartner().getMallNm());
                chatBotCart.setBusinessNm(cart.getPartner().getBusinessNm());
                chatBotCart.setPartnerId(cart.getPartnerId());
                chatBotCart.setProdSalePrice(cart.getProdSalePrice());
                chatBotCart.setProdType(cart.getProdType());
                chatBotCart.setSalePriceQty(cart.getSalePriceQty());
                chatBotCart.setImgUrl(cart.getImgUrl());
                chatBotCart.setAdultLimitYn(cart.getAdultLimitYn());
                chatBotCart.setChatBotShip(chatBotShip);
                chatBotCart.setChatBotCartOptionList(chatBotCartOptionList);

                return chatBotCart;
            })
            .collect(Collectors.toList());
    }

    /**
     * 상품별 배송정보
     */
    private ChatBotShip makeChatBotShip(Ship ship) {
        ChatBotShip chatBotShip = new ChatBotShip();
        chatBotShip.setShipPolicyNo(ship.getShipPolicyNo());
        chatBotShip.setBundleKind(ship.getBundleKind());
        chatBotShip.setShipType(ship.getShipType());
        chatBotShip.setFreeCondition(ship.getFreeCondition());
        chatBotShip.setShipFee(ship.getShipFee());
        chatBotShip.setOriginShipType(ship.getOriginShipType());
        chatBotShip.setOriginFreeCondition(ship.getOriginFreeCondition());
        chatBotShip.setOriginShipFee(ship.getOriginShipFee());
        chatBotShip.setDiffYn(ship.getDiffYn());
        chatBotShip.setDiffCount(ship.getDiffCount());
        chatBotShip.setPrepaymentYn(ship.getPrepaymentYn());

        return chatBotShip;
    }

    /**
     * 상품 옵션정보
     */
    private List<ChatBotCartOption> makeChatBotCartOptionList(Cart cart) {

        return cart.getCartOption().stream()
            .map(cartOption -> {
                ChatBotCartOption chatBotCartOption = new ChatBotCartOption();
                chatBotCartOption.setOptNo(cartOption.getOptNo());
                chatBotCartOption.setProdTopt1Title(cartOption.getProdTopt1Title());
                chatBotCartOption.setProdTopt2Title(cartOption.getProdTopt2Title());
                chatBotCartOption.setTopt1Title(cartOption.getTopt1Title());
                chatBotCartOption.setTopt2Title(cartOption.getTopt2Title());
                chatBotCartOption.setTopt1Val(cartOption.getTopt1Val());
                chatBotCartOption.setTopt2Val(cartOption.getTopt2Val());
                chatBotCartOption.setQty(cartOption.getQty());
                chatBotCartOption.setSelectedOptions(cartOption.getSelectedOptions());

                return chatBotCartOption;
            })
            .collect(Collectors.toList());
    }
}
