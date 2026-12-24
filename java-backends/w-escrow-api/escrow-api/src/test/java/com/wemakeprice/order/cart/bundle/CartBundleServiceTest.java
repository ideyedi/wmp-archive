package com.wemakeprice.order.cart.bundle;

import com.wemakeprice.escrow.api.service.cart.CartSortService;
import com.wemakeprice.escrow.api.service.cart.CartProductSortCollection;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartRequest;
import com.wemakeprice.escrow.common.dto.cart.CartShipPolicyNo;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.order.product.BundleKindType;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

import static com.wemakeprice.order.cart.builder.CartBuilder.aCart;
import static com.wemakeprice.order.cart.builder.ShipBuilder.aShip;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class CartBundleServiceTest {
    @InjectMocks
    private CartBundleService service;

    @Mock
    private CartSortService cartSortService;

    private User user = new User();

    @Test
    public void testToBundle_단일아이템_상품() {
        String shipPolicyNo = "1";
        List<Cart> param = Lists.newArrayList(aCart()
                .ship(
                        aShip().bundleKind(BundleKindType.PRODUCT).shipPolicyNo(shipPolicyNo)
                )
                .build());

        BundleResult result = service.toBundle(param);
        assertThat(result.getBundles().size()).isEqualTo(1);

        CartShipPolicyNo bundle = result.getBundles().get(0);
        assertThat(bundle.getCartList()).isEqualTo(param);

        assertThat(bundle.getShipPolicyNo()).isEqualTo(shipPolicyNo);
    }

    @Test
    public void testToBundle_복수아이템_번들유형_번들() {
        String shipPolicyNo = "1";

        Cart cart1 = aCart().productNo(1L).prodSalePrice(1000).salePriceQty(3)
                .ship(
                        aShip().bundleKind(BundleKindType.BUNDLE).shipPolicyNo(shipPolicyNo).shipFee(3000)
                ).build();
        Cart cart2 = aCart().productNo(3L).prodSalePrice(100L).salePriceQty(1)
                .ship(
                        aShip().bundleKind(BundleKindType.BUNDLE).shipPolicyNo(shipPolicyNo).shipFee(3000)
                ).build();
        Cart cart3 = aCart().productNo(31L).prodSalePrice(200L).salePriceQty(3)
                .ship(
                        aShip().bundleKind(BundleKindType.BUNDLE).shipPolicyNo("others").shipFee(300)
                ).build();
        List<Cart> param = Lists.newArrayList(
                cart1, cart2, cart3
        );

        BundleResult result = service.toBundle(param);
        assertThat(result.getBundles().size()).isEqualTo(2);
        assertThat(result.getSumTotalPrice()).isEqualTo(1000 * 3 + 100 * 1 + 200 * 3);
        assertThat(result.getSumShipTotalPrice()).isEqualTo(cart1.getShip().getShipFee() + cart3.getShip().getShipFee());

        CartShipPolicyNo bundle = result.getBundles().get(0);
        assertThat(bundle.getCartList()).contains(cart1, cart2);

        assertThat(bundle.getShipPolicyNo()).isEqualTo(shipPolicyNo);

        CartShipPolicyNo bundle2 = result.getBundles().get(1);
        assertThat(bundle2.getCartList()).contains(cart3);

        assertThat(bundle2.getShipPolicyNo()).isEqualTo(cart3.getShip().getShipPolicyNo());
    }

    @Test
    public void testToBundle_복수아이템_번들유형_상품() {
        String shipPolicyNo = "1";

        Cart cart1 = aCart().productNo(1L).prodSalePrice(1000).salePriceQty(3)
                .ship(
                        aShip().bundleKind(BundleKindType.PRODUCT).shipPolicyNo(shipPolicyNo).shipFee(3000)
                ).build();
        Cart cart2 = aCart().productNo(3L).prodSalePrice(100L).salePriceQty(1)
                .ship(
                        aShip().bundleKind(BundleKindType.PRODUCT).shipPolicyNo(shipPolicyNo).shipFee(3000)
                ).build();
        Cart cart3 = aCart().productNo(31L).prodSalePrice(200L).salePriceQty(3)
                .ship(
                        aShip().bundleKind(BundleKindType.PRODUCT).shipPolicyNo("others").shipFee(300)
                ).build();
        List<Cart> param = Lists.newArrayList(
                cart1, cart2, cart3
        );

        BundleResult result = service.toBundle(param);
        assertThat(result.getBundles().size()).isEqualTo(3);
        assertThat(result.getSumTotalPrice()).isEqualTo(1000 * 3 + 100 * 1 + 200 * 3);
        assertThat(result.getSumShipTotalPrice()).isEqualTo(cart1.getShip().getShipFee() + cart2.getShip().getShipFee() + cart3.getShip().getShipFee());

        CartShipPolicyNo bundle = result.getBundles().get(0);
        assertThat(bundle.getCartList()).contains(cart1);

        assertThat(bundle.getShipPolicyNo()).isEqualTo(shipPolicyNo);

        CartShipPolicyNo bundle2 = result.getBundles().get(1);
        assertThat(bundle2.getCartList()).contains(cart2);

        assertThat(bundle2.getShipPolicyNo()).isEqualTo(cart2.getShip().getShipPolicyNo());
    }

    @Test
    public void testToBundle() throws Exception {
        CartRequest cartRequest = new CartRequest();
        List<Cart> cartList = Lists.newArrayList();

        List<Cart> sortedCart = Lists.newArrayList(aCart().ship(aShip().shipPolicyNo("1")).build());
        CartProductSortCollection sortedResult1 = new CartProductSortCollection();
        sortedResult1.setCarts(sortedCart);
        given(cartSortService.getCartProductSortCollection(cartRequest, cartList, user.getIsAdult()))
                .willReturn(sortedResult1);

        BundleResult result = service.toBundle(cartRequest, cartList, user);
        assertThat(result.getBundles().size()).isEqualTo(1);
        assertThat(result.getBundles().get(0).getShipPolicyNo()).isEqualTo("1");
    }
}
