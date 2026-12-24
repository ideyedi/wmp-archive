package com.wemakeprice.escrow.api.service.cart;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.service.mart.MartProdValidationService;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartRequest;
import com.wemakeprice.escrow.common.dto.order.PurchaseProdType;
import com.wemakeprice.escrow.common.dto.prod.Addition;
import com.wemakeprice.escrow.common.dto.prod.Basic;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.order.product.Products;
import org.assertj.core.util.Lists;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static com.wemakeprice.escrow.CartDtoBuilder.makeProdHelper;
import static com.wemakeprice.escrow.CartDtoBuilder.makeProdListHelper;
import static com.wemakeprice.escrow.CartDtoBuilder.makePurchaseProdTypeHelper;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_PROD_TYPE_M;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_PURCHASE_VALIDATION_50214;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_PURCHASE_VALIDATION_50215;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_PURCHASE_VALIDATION_50222;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_PURCHASE_VALIDATION_50223;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50055;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;

@RunWith(MockitoJUnitRunner.class)
public class CartValidationServiceImplTest {

    private static final String ORDER_PROD_PROD_TYPE_N = "N";
    @InjectMocks
    private CartValidationService cartValidationService;
    @Mock
    MartProdValidationService martProdValidationService;


    @Test
    public void purchaseProdValidation_비회원이면_진입불가() {
        List<Prod> prodList = makeProdListHelper("L");

        assertThatThrownBy(() -> cartValidationService.cartPurchaseOrderValidation(prodList, makePurchaseProdTypeHelper("L"), 0, 0))
                .isInstanceOf(CartValidationException.class)
                .hasMessage(CART_PURCHASE_VALIDATION_50215.getMessage());
    }

    @Test
    public void purchaseProdValidation_문화비_소득공제_상품이_포함된_경우() {
        Prod isbn13Prod = makeIsbnProdHelper("979-12345-12345", null);
        Prod localProd = makeProdHelper("L");
        List<Prod> prodList = new ArrayList<>();

        prodList.add(isbn13Prod);
        prodList.add(localProd);

        assertThatThrownBy(() -> cartValidationService.cartPurchaseOrderValidation(prodList, new PurchaseProdType(), 1004, 0))
                .isInstanceOf(CartValidationException.class)
                .hasMessage(CART_PURCHASE_VALIDATION_50214.getMessage());
    }

    @Test
    public void purchaseProdValidation_지역상품_단독주문이_아니면_진입불가() {
        Prod localProd = makeProdHelper("L");
        Prod eTicket = makeProdHelper("E");
        List<Prod> prodList = new ArrayList<>();

        prodList.add(localProd);
        prodList.add(eTicket);

        assertThatThrownBy(() -> cartValidationService.cartPurchaseOrderValidation(prodList, makePurchaseProdTypeHelper("L"), 1004, 0))
                .isInstanceOf(CartValidationException.class)
                .hasMessage(CART_PURCHASE_VALIDATION_50222.getMessage());
    }

    @Test
    public void purchaseProdvalidation_구매_상품_개수_총_합이_30개가_넘으면_진입불가() {
        List<Prod> prodList = makeProdListHelper("L");

        assertThatThrownBy(() -> cartValidationService.cartPurchaseOrderValidation(prodList, makePurchaseProdTypeHelper("L"), 1004, 31))
                .isInstanceOf(CartValidationException.class)
                .hasMessage(CART_PURCHASE_VALIDATION_50223.getMessage());
    }

    @Test
    public void purchaseProdValidation_통과() {
        List<Prod> prodList = makeProdListHelper("L");

        cartValidationService.cartPurchaseOrderValidation(prodList, makePurchaseProdTypeHelper("L"), 1004, 30);
    }

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    @Test
    public void martValidationDifferentCartNo() {
        CartRequest cartRequest = new CartRequest();
        cartRequest.setMid(2004);
        cartRequest.setCartNo(1000);
        cartRequest.setSessionId("231353c5719e4b13a1f4d2b7e24c56c0");

        Cart cart = new Cart();
        cart.setCartNo(2000);

        thrown.expect(CartValidationException.class);

        cartValidationService.selectMartValidation(cartRequest, cart);
    }

    @Test
    @Deprecated//invalidStock안으로 exception을 넣어 invalidStock테스트로 대체
    public void cartPurchaseValidation_마트상품재고체크() {
        // given
        String branchId = "1";
        List<Prod> prodList = makeProdListHelper(ORDER_PROD_PROD_TYPE_M);
        Cart cart = new Cart();
        cart.setCartType(Cart.CartType.MART);
        cart.setBranchId(branchId);
        List<Cart> rtnProdOptionList = Lists.newArrayList();
        rtnProdOptionList.add(cart);

        doThrow(new CartValidationException(PROD_VALIDATION_50055, PROD_VALIDATION_50055.getMessage())).when(martProdValidationService).invalidStock(Products.create(prodList), rtnProdOptionList, branchId);

        // when, then
        assertThatThrownBy(() -> cartValidationService.validateMartProduct(prodList, rtnProdOptionList))
                .isInstanceOf(CartValidationException.class)
                .hasMessage(PROD_VALIDATION_50055.getMessage());
    }

    private static Prod makeIsbnProdHelper(String isbn13, String isbn10) {
        Prod prod = new Prod();
        Basic basic = new Basic();
        basic.setProdType(ORDER_PROD_PROD_TYPE_N);
        prod.setBasic(basic);
        Addition addition = new Addition();
        addition.setRestriction("ISBN");
        addition.setIsbn13(isbn13);
        addition.setIsbn10(isbn10);
        prod.setAddition(addition);
        return prod;
    }
}
