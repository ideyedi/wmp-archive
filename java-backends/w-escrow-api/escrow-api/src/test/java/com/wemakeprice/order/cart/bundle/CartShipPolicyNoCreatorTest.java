package com.wemakeprice.order.cart.bundle;

import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartShipPolicyNo;
import com.wemakeprice.order.product.BundleKindType;
import com.wemakeprice.order.product.ShipAreaType;
import com.wemakeprice.order.product.ShipType;
import org.assertj.core.util.Lists;
import org.junit.Test;

import java.util.List;

import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_PROD_TYPE_E;
import static com.wemakeprice.order.cart.builder.CartBuilder.aCart;
import static com.wemakeprice.order.cart.builder.ShipBuilder.aShip;
import static org.assertj.core.api.Assertions.assertThat;

public class CartShipPolicyNoCreatorTest {

    @Test
    public void testCreate_번들() {
        long productNo = 30001;
        long salePrice = 100;
        int quantity = 2;
        String shipPolicyNo = "1";
        long shipFee = 100;
        long freeCondition = 1000;
        boolean prepayment = true;
        List<Cart> param = Lists.newArrayList(aCart()
                .productNo(productNo).prodSalePrice(salePrice).salePriceQty(quantity)
                .ship(
                        aShip().bundleKind(BundleKindType.BUNDLE).shipPolicyNo(shipPolicyNo).shipFee(shipFee)
                                .freeCondition(freeCondition).prepayment(prepayment)
                )
                .build());

        CartShipPolicyNo bundle = CartShipPolicyNoCreator.create(param);

        assertThat(bundle.getCartList()).isEqualTo(param);
        assertThat(bundle.getShipPolicyNo()).isEqualTo(shipPolicyNo);
        assertThat(bundle.getShipSalePrice()).isEqualTo(salePrice * quantity);
        assertThat(bundle.getFreeCondition()).isEqualTo(freeCondition);
        assertThat(bundle.getShipProdNo()).isEqualTo(productNo + "");
        assertThat(bundle.getPrepaymentYn()).isEqualTo(Constants.toYN(prepayment));
        assertThat(bundle.getAddShipPriceYn()).isEqualTo(Constants.toYN(false));
    }

    @Test
    public void testCreate_조건부_무료배송조건충족() {
        List<Cart> param = Lists.newArrayList(aCart()
                .prodSalePrice(40000)
                .salePriceQty(3)
                .ship(
                        aShip().shipArea(ShipAreaType.WHOLE)
                                .shipType(ShipType.COND)
                                .freeCondition(100000)
                                .shipFee(3000)
                                .prepayment(true)
                )
                .build());

        CartShipPolicyNo result = CartShipPolicyNoCreator.create(param);

        assertThat(result.isProdFreeCondition()).isTrue();
        assertThat(result.getShipSalePrice()).isEqualTo(40000 * 3);
    }

    @Test
    public void testCreate_조건부_무료배송조건충족_X() {
        List<Cart> param = Lists.newArrayList(aCart()
                .prodSalePrice(30000)
                .salePriceQty(3)
                .ship(
                        aShip().shipArea(ShipAreaType.WHOLE)
                                .shipType(ShipType.COND)
                                .freeCondition(100000)
                                .shipFee(3000)
                                .prepayment(true)
                )
                .build());

        CartShipPolicyNo result = CartShipPolicyNoCreator.create(param);

        assertThat(result.isProdFreeCondition()).isFalse();
    }

    @Test
    public void testCreate_유료_조건부무료적용안됨() {
        Cart param = aCart()
                .prodSalePrice(40000)
                .salePriceQty(3)
                .ship(
                        aShip().shipArea(ShipAreaType.WHOLE)
                                .shipType(ShipType.FIXED)
                                .freeCondition(100000)
                                .shipFee(3000)
                                .prepayment(true)
                )
                .build();

        CartShipPolicyNo result = CartShipPolicyNoCreator.create(param);

        assertThat(result.isProdFreeCondition()).isFalse();
    }

    @Test
    public void testCreate_추가배송비() {
        List<Cart> param = Lists.newArrayList(aCart()
                .ship(
                        aShip().shipArea(ShipAreaType.WHOLE)
                                .jejuShipFee(100)
                                .prepayment(true)
                )
                .build());


        CartShipPolicyNo result = CartShipPolicyNoCreator.create(param);
        assertThat(result.getAddShipPriceYn()).isEqualTo(Constants.toYN(true));
        assertThat(result.getJejuShipPrice()).isEqualTo(100);
        assertThat(result.getIslandMountainShipPrice()).isZero();
    }

    @Test
    public void testCreate_지역상품_추가배송비_없음() {
        List<Cart> param = Lists.newArrayList(aCart()
                .productType(ORDER_PROD_PROD_TYPE_E)
                .ship(
                        aShip().shipArea(ShipAreaType.WHOLE)
                                .jejuShipFee(100)
                                .prepayment(true)
                )
                .build());

        CartShipPolicyNo result = CartShipPolicyNoCreator.create(param);
        assertThat(result.getAddShipPriceYn()).isEqualTo(Constants.toYN(false));
    }

    @Test
    public void testCreate_제주산간비용_0_추가배송비_없음() {
        List<Cart> param = Lists.newArrayList(aCart()
                .ship(
                        aShip().shipArea(ShipAreaType.WHOLE)
                                .prepayment(true)
                )
                .build());

        CartShipPolicyNo result = CartShipPolicyNoCreator.create(param);
        assertThat(result.getAddShipPriceYn()).isEqualTo(Constants.toYN(false));
    }

    @Test
    public void testCreate_상품금액_0_배송비0_추가배송비_없음() {
        List<Cart> param = Lists.newArrayList(aCart()
                .prodSalePrice(0)
                .ship(
                        aShip().shipArea(ShipAreaType.WHOLE)
                                .shipFee(0)
                                .jejuShipFee(100)
                                .prepayment(true)
                )
                .build());

        CartShipPolicyNo result = CartShipPolicyNoCreator.create(param);

        assertThat(result.getAddShipPriceYn()).isEqualTo(Constants.toYN(false));
    }

    @Test
    public void testCreate_도서산간제외_제주배송비있더라도_추가배송비없음() {
        List<Cart> param = Lists.newArrayList(aCart()
                .ship(
                        aShip().shipArea(ShipAreaType.NO_MOUNTAIN_ISLAND)
                                .jejuShipFee(1000)
                                .prepayment(true)
                )
                .build());

        CartShipPolicyNo result = CartShipPolicyNoCreator.create(param);

        assertThat(result.getAddShipPriceYn()).isEqualTo(Constants.toYN(false));
    }
}