package com.wemakeprice.escrow.api.mapper.order;

import static org.assertj.core.api.Assertions.assertThat;

import com.wemakeprice.escrow.AbstractRepositoryTest;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartCount;
import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.cart.CartSave;
import java.util.List;
import java.util.UUID;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;


public class CartSelectMapperTest extends AbstractRepositoryTest {

    @Autowired
    private CartSelectMapper cartSelectMapper;

    @Autowired
    private CartMapper cartMapper;

    @Test
    public void selectCartCountMemberTest() {
        long mid = 10L;
        String sessionId = "acf741f7197e4058b4231e4255595b66";

        Cart cart = new Cart();
        cart.setMid(mid);
        cart.setSessionId(sessionId);

        CartOptionSave cartOptionSave = new CartOptionSave();
        cartOptionSave.setQty(2);
        cartOptionSave.setOptNo(3761062);

        List<CartOptionSave> cartOptionSaves = Lists.newArrayList();
        cartOptionSaves.add(cartOptionSave);

        CartSave cartSave = new CartSave();
        cartSave.setCartNo(cartMapper.createCartSeed(cart));
        cartSave.setProdNo(100113093);
        cartSave.setDealNo(0);
        cartSave.setCartLimitYn("N");
        cartSave.setSalePrice(5500);
        cartSave.setCartOptionSave(cartOptionSaves);

        cartMapper.insertCartProdDetail(cartSave, cartSave.getCartOptionSave().get(0), 0);

        CartCount result = cartSelectMapper.selectCartCount(mid, sessionId);
        assertThat(result).isNotNull();
    }

    @Test
    public void selectCartCountMemberAnotherSessionIdTest() {
        long mid = 10L;
        String sessionId = "acf741f7197e4058b4231e4255595b66";
        String anotherSessionId = UUID.randomUUID().toString().replace("-", "");

        Cart cart = new Cart();
        cart.setMid(mid);
        cart.setSessionId(sessionId);

        CartOptionSave cartOptionSave = new CartOptionSave();
        cartOptionSave.setQty(2);
        cartOptionSave.setOptNo(3761062);

        List<CartOptionSave> cartOptionSaves = Lists.newArrayList();
        cartOptionSaves.add(cartOptionSave);

        CartSave cartSave = new CartSave();
        cartSave.setCartNo(cartMapper.createCartSeed(cart));
        cartSave.setProdNo(100113093);
        cartSave.setDealNo(0);
        cartSave.setCartLimitYn("N");
        cartSave.setSalePrice(5500);
        cartSave.setCartOptionSave(cartOptionSaves);

        cartMapper.insertCartProdDetail(cartSave, cartSave.getCartOptionSave().get(0), 0);

        CartCount result = cartSelectMapper.selectCartCount(mid, anotherSessionId);
        assertThat(result).isNotNull();
    }

    @Test
    public void selectCartCountMemberNotMappingMidTest() {
        long mid = 10L;
        String sessionId = "acf741f7197e4058b4231e4255595b66";
        long anotherMid = 11121231311113L;

        Cart cart = new Cart();
        cart.setMid(mid);
        cart.setSessionId(sessionId);

        CartOptionSave cartOptionSave = new CartOptionSave();
        cartOptionSave.setQty(2);
        cartOptionSave.setOptNo(3761062);

        List<CartOptionSave> cartOptionSaves = Lists.newArrayList();
        cartOptionSaves.add(cartOptionSave);

        CartSave cartSave = new CartSave();
        cartSave.setCartNo(cartMapper.createCartSeed(cart));
        cartSave.setProdNo(100113093);
        cartSave.setDealNo(0);
        cartSave.setCartLimitYn("N");
        cartSave.setSalePrice(5500);
        cartSave.setCartOptionSave(cartOptionSaves);

        cartMapper.insertCartProdDetail(cartSave, cartSave.getCartOptionSave().get(0), 0);

        CartCount result = cartSelectMapper.selectCartCount(anotherMid, sessionId);
        assertThat(result.getCartNo()).isEqualTo(0);
        assertThat(result.getCartQty()).isEqualTo(0);
        assertThat(result.getMartQty()).isEqualTo(0);
    }

    @Test
    public void selectCartCountNoMemberTest() {
        long mid = 0;
        String sessionId = UUID.randomUUID().toString().replace("-", "");

        Cart cart = new Cart();
        cart.setMid(mid);
        cart.setSessionId(sessionId);

        CartOptionSave cartOptionSave = new CartOptionSave();
        cartOptionSave.setQty(2);
        cartOptionSave.setOptNo(3761062);

        List<CartOptionSave> cartOptionSaves = Lists.newArrayList();
        cartOptionSaves.add(cartOptionSave);

        CartSave cartSave = new CartSave();
        cartSave.setCartNo(cartMapper.createCartSeed(cart));
        cartSave.setProdNo(100113093);
        cartSave.setDealNo(0);
        cartSave.setCartLimitYn("N");
        cartSave.setSalePrice(5500);
        cartSave.setCartOptionSave(cartOptionSaves);

        cartMapper.insertCartProdDetail(cartSave, cartSave.getCartOptionSave().get(0), 0);

        CartCount result = cartSelectMapper.selectCartCount(mid, sessionId);
        assertThat(result).isNotNull();
    }

    @Test
    public void selectCartCountNoMemberNotMappingTest() {
        long mid = 0;
        String sessionId = UUID.randomUUID().toString().replace("-", "");
        String anotherSessionId = UUID.randomUUID().toString().replace("-", "");

        Cart cart = new Cart();
        cart.setMid(mid);
        cart.setSessionId(sessionId);

        CartOptionSave cartOptionSave = new CartOptionSave();
        cartOptionSave.setQty(2);
        cartOptionSave.setOptNo(3761062);

        List<CartOptionSave> cartOptionSaves = Lists.newArrayList();
        cartOptionSaves.add(cartOptionSave);

        CartSave cartSave = new CartSave();
        cartSave.setCartNo(cartMapper.createCartSeed(cart));
        cartSave.setProdNo(100113093);
        cartSave.setDealNo(0);
        cartSave.setCartLimitYn("N");
        cartSave.setSalePrice(5500);
        cartSave.setCartOptionSave(cartOptionSaves);

        cartMapper.insertCartProdDetail(cartSave, cartSave.getCartOptionSave().get(0), 0);

        CartCount result = cartSelectMapper.selectCartCount(mid, anotherSessionId);
        assertThat(result.getCartNo()).isEqualTo(0);
        assertThat(result.getCartQty()).isEqualTo(0);
        assertThat(result.getMartQty()).isEqualTo(0);
    }

}