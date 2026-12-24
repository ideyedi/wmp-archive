package com.wemakeprice.escrow.api.service.cart;

import com.wemakeprice.HttpRequestHelper;
import com.wemakeprice.escrow.CartDtoBuilder;
import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.mapper.order.CartMapper;
import com.wemakeprice.escrow.api.mapper.order.CartPathMapper;
import com.wemakeprice.escrow.api.mapper.order.CartSelectMapper;
import com.wemakeprice.escrow.api.service.slave.cart.CartSlaveService;
import com.wemakeprice.escrow.api.service.user.UserInfoService;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartDelete;
import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.cart.CartPathSeed;
import com.wemakeprice.escrow.common.dto.cart.CartSave;
import com.wemakeprice.escrow.common.dto.cart.CartSaveResponse;
import com.wemakeprice.escrow.common.dto.cart.DealCartSave;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.order.cart.validator.CartValidateAggregator;
import java.util.UUID;
import org.assertj.core.util.Lists;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_CART_SESSION_NOT_EXIST;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class CartSaveServiceTest {

    @Mock
    private CartMapper cartMapper;
    @Mock
    private CartSelectMapper cartSelectMapper;
    @Mock
    private CartPathMapper cartPathMapper;
    @Mock
    private CartValidationService cartValidationService;
    @Mock
    private CartValidateAggregator cartValidateAggregator;
    @Mock
    private CartOptionValidationService cartOptionValidationService;
    @Mock
    private CartService cartService;
    @Mock
    private CartSlaveService cartSlaveService;
    @Mock
    private UserInfoService userInfoService;
    @Mock
    private CartTypeDecider cartTypeDecider;
    @InjectMocks
    private CartSaveService cartSaveService;

    @Rule
    public ExpectedException expectedException = ExpectedException.none();

    @Before
    public void init(){
        HttpRequestHelper.createWeMakePriceAppRequest();
    }

    @Test
    public void 장바구니_신규저장_옵션유효성_검사_제외() throws Exception {
        //given
        long prodNo = 1;
        long mid = 2;
        long cartNo = 3;
        CartSave cartSave = CartDtoBuilder.createCartSave(prodNo, mid, cartNo);
        String sessionId = cartSave.getSessionId();
        cartSave.setOptionSaveYn("N");
        cartSave.setSessionId(sessionId);

        given(cartMapper.saveCartProd(any(CartSave.class))).willReturn(1);

        //when
        CartSaveResponse response = cartSaveService.saveCart(cartSave);

        //then
        assertThat(response).isNotNull();

        verify(cartOptionValidationService, never()).cartOptionValidation(any(CartSave.class));
    }

    @Test
    public void 장바구니_신규저장_옵션유효성_검사() throws Exception {
        //given
        long prodNo = 1;
        long mid = 2;
        long cartNo = 3;
        CartSave cartSave = CartDtoBuilder.createCartSave(prodNo, mid, cartNo);
        String sessionId = cartSave.getSessionId();
        cartSave.setOptionSaveYn("Y");
        cartSave.setSessionId(sessionId);

        given(cartMapper.saveCartProd(any(CartSave.class))).willReturn(1);

        //when
        CartSaveResponse response = cartSaveService.saveCart(cartSave);

        //then
        assertThat(response).isNotNull();

        verify(cartOptionValidationService).cartOptionValidation(any(CartSave.class));
    }

    @Test
    public void 상품상세_장바구니_저장_And_장바구니_제한_수량_초과_상품_삭제() throws Exception {
        //given
        int prodCount = 2;
        DealCartSave dealCartSave = CartDtoBuilder.createDealCartSave(prodCount, 4);
        String sessionId = dealCartSave.getSessionId();
        dealCartSave.setSessionId(sessionId);
        long cartNo = dealCartSave.getCartNo();
        long mid = dealCartSave.getMid();
        dealCartSave.setSelectionYn("N");
        UserAgentType userAgentType = UserAgentType.APP;
        CartPathSeed cartPathSeed = CartDtoBuilder.createCartPathSeed(cartNo, sessionId, mid);

        //when
        CartSaveResponse result = cartSaveService.saveProdCart(dealCartSave, userAgentType.name());

        //then
        assertThat(result).isNotNull();
        verify(cartValidateAggregator).validate(any(DealCartSave.class));
        verify(cartPathMapper, never()).createCartPathSeed(cartPathSeed);
        verify(cartService).deleteCartProdCountLimitOver(dealCartSave.getCartNo(), Cart.CartType.NORMAL);
    }

    @Test
    public void 상품상세_장바구니_저장_And_장바구니_Seed_셍성_And_장바구니_제한_수량_초과_상품_삭제() throws Exception {
        //given
        int prodCount = 2;
        DealCartSave dealCartSave = CartDtoBuilder.createDealCartSave(prodCount, 4);
        long mid = dealCartSave.getMid();
        dealCartSave.setSelectionYn("Y");
        UserAgentType userAgentType = UserAgentType.APP;

        //when
        CartSaveResponse result = cartSaveService.saveProdCart(dealCartSave, userAgentType.name());

        //then
        assertThat(result).isNotNull();
        verify(cartValidateAggregator).validate(any(DealCartSave.class));
        verify(cartPathMapper).createCartPathSeed(any(CartPathSeed.class));
        verify(cartService).deleteCartProdCountLimitOver(dealCartSave.getCartNo(), Cart.CartType.NORMAL);
    }

    @Test
    public void 장바구니_옵션_수량_변경() throws Exception {
        //given
        long cartNo = 100;
        CartSave cartSave = new CartSave();
        cartSave.setCartNo(cartNo);
        List<CartOptionSave> optionList = CartDtoBuilder.createOptionList(1);
        CartOptionSave option = optionList.get(0);
        option.setSessionId(UUID.randomUUID().toString());
        option.setMid(4L);
        int successCount = 1;
        given(cartMapper.updatePurchaseProd(cartSave, option)).willReturn(successCount);
        given(cartSlaveService.getCartNo(option.getMid(), option.getSessionId())).willReturn(cartNo);

        //when
        CartSaveResponse result = cartSaveService.setCartStockCount(cartNo, option);

        //then
        assertThat(result).isNotNull();
        assertThat(result.getCartSaveCount()).isEqualTo(successCount);
    }

    @Test
    public void 장바구니_삭제() throws Exception {
        //given
        CartDelete cartDelete = CartDtoBuilder.createCartDelete();

        Cart cart = new Cart();
        cart.setMid(cartDelete.getMid());
        cart.setCartNo(cartDelete.getCartNo());

        given(cartMapper.deleteCartSeq(any(Cart.class))).willReturn(1);

        //when
        CartSaveResponse response = cartSaveService.deleteCart(cartDelete);

        //then
        assertThat(response).isNotNull();

        verify(cartValidationService).commonCartValidation(cartDelete.getCartNo(), cartDelete.getSessionId(), cartDelete.getMid());
        verify(cartMapper, times(2)).deleteCartSeq(any(Cart.class));
    }

    @Test
    public void testExtractProdNo() {
        //given
        CartDelete cartDelete = CartDtoBuilder.createCartDelete();

        Cart cart = new Cart();
        cart.setMid(cartDelete.getMid());
        cart.setCartNo(cartDelete.getCartNo());

        List<Long> prodNoList = Lists.newArrayList(1L, 2L, 3L);
        int prodCount = prodNoList.size();
        ArrayList<Cart> carts = new ArrayList<>();
        List<Cart> carts1 = CartDtoBuilder.createCartListWithProductId(prodCount);
        List<Cart> carts2 = CartDtoBuilder.createCartListWithProductId(prodCount);
        carts.addAll(carts1);
        carts.addAll(carts2);

        given(cartSelectMapper.selectCartList(cart)).willReturn(carts);

        //when
        Set<Long> result = cartSaveService.extractProdNo(cartDelete);

        //then
        assertThat(result).isNotEmpty();
        assertThat(result.size()).isEqualTo(prodCount);
        assertThat(result).containsExactlyInAnyOrder(1L, 2L, 3L);

        verify(cartSelectMapper).selectCartList(cart);
    }

    @Test
    public void testExtractProdNoWhenThrowException() {
        //given
        CartDelete cartDelete = CartDtoBuilder.createCartDelete();

        Cart cart = new Cart();
        cart.setMid(cartDelete.getMid());
        cart.setCartNo(cartDelete.getCartNo());

        given(cartSelectMapper.selectCartList(cart)).willThrow(new RuntimeException("test"));

        //when
        Set<Long> result = cartSaveService.extractProdNo(cartDelete);

        //then
        assertThat(result).isEmpty();
        verify(cartSelectMapper).selectCartList(cart);
    }



    @Test
    public void 장바구니_리스트에서_선택한_상품_삭제() throws Exception {
        //given
        CartDelete cartDelete = CartDtoBuilder.createCartDelete();

        //when
        CartSaveResponse response = cartSaveService.deleteCartProd(cartDelete);

        //then
        assertThat(response).isNotNull();

        verify(cartValidationService).commonCartValidation(cartDelete.getCartNo(), cartDelete.getSessionId(), cartDelete.getMid());
        verify(cartMapper).deleteMartCartProdOption(anyLong(), anyLong(), anyLong(), anyString(), anyString());
    }

    @Test
    public void 장바구니_번호로_장바구니_리스트_삭제_MQ발행함() throws Exception {
        //given
        CartDelete cartDelete = CartDtoBuilder.createCartDelete();
        cartDelete.setProdNoList(null);

        //when
        CartSaveResponse response = cartSaveService.deleteCartSoldOut(cartDelete);

        //then
        verify(cartValidationService).commonCartValidation(cartDelete.getCartNo(), cartDelete.getSessionId(), cartDelete.getMid());
        verify(cartMapper, never()).deleteCartProdOption(anyLong(), anyLong(), anyLong());
    }

    @Test
    public void 상품번호로_장바구니_리스트_삭제_MQ발행함() throws Exception {
        //given
        CartDelete cartDelete = CartDtoBuilder.createCartDelete();
        cartDelete.setCartSeq(null);

        //when
        CartSaveResponse response = cartSaveService.deleteCartSoldOut(cartDelete);

        //then
        verify(cartValidationService).commonCartValidation(cartDelete.getCartNo(), cartDelete.getSessionId(), cartDelete.getMid());
        verify(cartMapper, never()).deleteCartList(anyLong(), anyLong(), anyList());
        verify(cartMapper, times(2)).deleteCartProdOption(anyLong(), anyLong(), anyLong());
    }

    @Test
    public void testGetCartTypeValues() {
        CartSave cartSave = new CartSave();
        cartSave.setCartType(Cart.CartType.MART);
        assertThat(cartSave.getCartType()).isEqualTo(Cart.CartType.MART);

        cartSave.setCartType(null);
        assertThat(cartSave.getCartType()).isEqualTo(Cart.CartType.NORMAL);

        cartSave.setBranchId("GS001");
        assertThat(cartSave.getCartType()).isEqualTo(Cart.CartType.MART);
    }

    @Test
    public void testSessionIdIsNull() throws Exception {

        DealCartSave dealCartSave = new DealCartSave();
        dealCartSave.setSessionId("");

        expectedException.expect(CartValidationException.class);
        expectedException.expectMessage(CART_CART_SESSION_NOT_EXIST.getMessage());

        cartSaveService.saveProdCartValidation(dealCartSave);
    }

    @Test
    public void testSessionIdMaxLength() throws Exception {

        DealCartSave dealCartSave = new DealCartSave();
        dealCartSave.setSessionId("123456789012345678901234567890123");

        expectedException.expect(CartValidationException.class);
        expectedException.expectMessage(CART_CART_SESSION_NOT_EXIST.getMessage());

        cartSaveService.saveProdCartValidation(dealCartSave);
    }
}
