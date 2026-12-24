package com.wemakeprice.escrow.api.service.mart;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartOption;
import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.cart.DealCartSave;
import com.wemakeprice.escrow.common.dto.cart.ProdCartSave;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.order.production.PurchaseMart;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.prod.Basic;
import com.wemakeprice.escrow.common.dto.prod.Etc;
import com.wemakeprice.escrow.common.dto.prod.MartProdBranch;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.ship.ShippingAddress;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.mart.adaptor.RemoteMartType;
import com.wemakeprice.mart.adaptor.internal.v1.BranchDto;
import com.wemakeprice.mart.adaptor.internal.v1.MartAdaptor;
import com.wemakeprice.mart.adaptor.internal.v1.client.DeliveryReserveRequest;
import com.wemakeprice.mart.adaptor.internal.v1.client.DeliveryReserveResponse;
import com.wemakeprice.mart.adaptor.internal.v1.client.StockProd;
import com.wemakeprice.mart.adaptor.internal.v1.client.StockRequest;
import com.wemakeprice.mart.adaptor.internal.v1.client.StockResponse;
import com.wemakeprice.mart.adaptor.internal.v1.order.RealTimeAdaptor;
import com.wemakeprice.mart.adaptor.internal.v2.MartV2Adaptor;
import com.wemakeprice.order.product.Products;
import org.assertj.core.util.Lists;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.test.util.ReflectionTestUtils;

import java.text.MessageFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;

import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_PROD_TYPE_M;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class MartProdValidationServiceImplTest {

    @InjectMocks
    MartProdValidationServiceImpl martProdValidationService;

    @Mock
    MartAdaptor martAdaptor;

    @Mock
    MartV2Adaptor martV2Adaptor;

    @Mock
    RealTimeAdaptor realTimeAdaptor;

    @Before
    public void setup() {
        ReflectionTestUtils.setField(martProdValidationService, "profilesActive" , Constants.PROFILES_PROD);
    }

    private int prodNo = 111122;
    private String branchId = "GS00011";
    private String zipCode = "22333";
    private String sellerProdCd = "SellerProdCd";

    private Basic aBasic() {
        Basic basic = new Basic();
        basic.setProdType(ORDER_PROD_PROD_TYPE_M);
        basic.setProdNo(prodNo);
        basic.setProdNm("상품명");
        return basic;
    }

    private MartProdBranch aMartProdBranch() {
        MartProdBranch martProdBranch = new MartProdBranch();
        martProdBranch.setBranchUseYn("Y");
        martProdBranch.setBranchId(branchId);
        return martProdBranch;
    }

    private Prod aProd() {
        Etc etc = new Etc();
        etc.setSellerProdCd(sellerProdCd);

        Prod prod = new Prod();
        prod.setBasic(aBasic());
        prod.setEtc(etc);
        prod.setMartProdBranch(aMartProdBranch());
        return prod;
    }

    private List<Prod> aProds() {
        List<Prod> prods = Lists.newArrayList();
        prods.add(aProd());
        return prods;
    }

    private User aUser() {
        User user = new User();
        user.setMid(1111L);
        user.setRoadNmAddr1("roadNmAddr1");
        user.setBaseShipAddr1("baseShipAddr1");
        return user;
    }

    private ShippingAddress aShippingAddress() {
        ShippingAddress shippingAddress = new ShippingAddress();
        shippingAddress.setZipcode(zipCode);
        return shippingAddress;
    }

    private PaymentOrder aPaymentOrder() throws ParseException {
        List<Bundle> bundles = Lists.newArrayList();
        List<OrderProd> orderProds = Lists.newArrayList();
        OrderProd orderProd = new OrderProd();
        orderProd.setProdNo(prodNo);
        orderProd.setProdQty(10);
        orderProd.setProdPrice(12000);
        orderProds.add(orderProd);

        Bundle bundle = new Bundle();
        bundle.setOrderProdList(orderProds);
        bundles.add(bundle);

        PurchaseMart purchaseMart = new PurchaseMart();
        purchaseMart.setBranchId(branchId);
        purchaseMart.setDeliveryId("12");
        purchaseMart.setDeliveryStartDt(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse("2019-11-11 10:10:00"));

        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setPurchaseMart(purchaseMart);
        paymentOrder.setBundleList(bundles);
        return paymentOrder;
    }

    private OrderRequest aOrderRequest() throws ParseException {
        OrderRequest orderRequest = new OrderRequest();
        orderRequest.setPaymentOrder(aPaymentOrder());
        orderRequest.setProducts(Products.create(aProds()));
        orderRequest.setShippingAddress(aShippingAddress());
        orderRequest.setUser(aUser());
        return orderRequest;
    }
    private CartOption aCartOption() {
        CartOption cartOption = new CartOption();
        cartOption.setQty(11);
        return cartOption;
    }

    private List<CartOption> aCartOptions() {
        List<CartOption> cartOptions = Lists.newArrayList();
        cartOptions.add(aCartOption());
        return cartOptions;
    }




    private Cart aCart() {
        Cart cart = new Cart();
        cart.setProdNo(prodNo);
        cart.setCartOption(aCartOptions());
        return cart;
    }

    @Test
    public void martProdVAalidationForCartAndPurchase_branchUseYn_defaultAddr() {
        // given
        MartProdBranch martProdBranch = aMartProdBranch();
        martProdBranch.setBranchUseYn("");

        Prod prod = aProd();
        prod.setMartProdBranch(martProdBranch);

        User user = aUser();
        user.setBaseShipAddr1(null);

        // when, then
        assertThatThrownBy(() -> martProdValidationService.validateForCartAndPurchase(prod, user))
                .isInstanceOf(CartValidationException.class)
                .hasMessage(PROD_VALIDATION_50052.getMessage());
    }

    @Test
    public void martProdVAalidationForCartAndPurchase_mid0() {
        // given
        Prod prod = aProd();

        User user = aUser();
        user.setMid(0L);

        // when, then
        assertThatThrownBy(() -> martProdValidationService.validateForCartAndPurchase(prod, user))
                .isInstanceOf(CartValidationException.class)
                .hasMessage(PROD_VALIDATION_50046.getMessage());
    }

    @Test
    public void martProdVAalidationForCartAndPurchase_BaseShipAddrIsEmpty() {
        // given
        Prod prod = aProd();

        User user = aUser();
        user.setBaseShipAddr1(null);

        // when, then
        assertThatThrownBy(() -> martProdValidationService.validateForCartAndPurchase(prod, user))
                .isInstanceOf(CartValidationException.class)
                .hasMessage(PROD_VALIDATION_50052.getMessage());
    }

    @Test
    public void martProdVAalidationForCartAndPurchase_notBranchID() {
        // given
        MartProdBranch martProdBranch = new MartProdBranch();
        martProdBranch.setBranchId("");

        Prod prod = aProd();
        prod.setMartProdBranch(martProdBranch);

        User user = aUser();

        // when, then
        assertThatThrownBy(() -> martProdValidationService.validateForCartAndPurchase(prod, user))
                .isInstanceOf(CartValidationException.class)
                .hasMessage(PROD_VALIDATION_50053.getMessage());
    }

    @Test
    public void martProdVAalidationForCartAndPurchaseNotEqualZipCode() {
        // given
        Prod prod = aProd();

        User user = aUser();
        user.setBaseShipZipcode("23433");

        given(martAdaptor.getBranchById(RemoteMartType.GS_FRESH, branchId)).willReturn(new BranchDto());

        // when, then
        assertThatThrownBy(() -> martProdValidationService.validateForCartAndPurchase(prod, user))
                .isInstanceOf(CartValidationException.class)
                .hasMessage(PROD_VALIDATION_50054.getMessage());
    }

    @Test
    public void martProdValidationForOrderZipMappingTest() throws ParseException {
        // given
        OrderRequest orderRequest = aOrderRequest();


        BranchDto branchDtoZip = new BranchDto();
        branchDtoZip.setBranchId("GS00222");
        given(martV2Adaptor.getBranchListByZipCode(RemoteMartType.GS_FRESH, zipCode)).willReturn(Lists.newArrayList(branchDtoZip));

        // when, then
        assertThatThrownBy(() -> martProdValidationService.validateForOrder(orderRequest))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(ORDER_CREATE_ERROR_5247.getMessage());

    }

    @Test
    public void martProdValidationForOrderIsUseTest() throws ParseException {
        // given
        OrderRequest orderRequest = aOrderRequest();

        BranchDto branchDtoZip = new BranchDto();
        branchDtoZip.setBranchId(branchId);
        given(martV2Adaptor.getBranchListByZipCode(RemoteMartType.GS_FRESH, zipCode)).willReturn(Lists.newArrayList(branchDtoZip));

        BranchDto branchDto = new BranchDto();
        branchDto.setActive(false);
        given(martAdaptor.getBranchById(RemoteMartType.GS_FRESH, branchId)).willReturn(branchDto);

        // when, then
        assertThatThrownBy(() -> martProdValidationService.validateForOrder(orderRequest))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(ORDER_CREATE_ERROR_5249.getMessage());
    }

    @Test
    public void martProdValidationForOrderRealTimeAvailableDeliveryIsFalse() throws ParseException {
        // given
        OrderRequest orderRequest = aOrderRequest();

        BranchDto branchDtoZip = new BranchDto();
        branchDtoZip.setBranchId(branchId);
        given(martV2Adaptor.getBranchListByZipCode(RemoteMartType.GS_FRESH, zipCode)).willReturn(Lists.newArrayList(branchDtoZip));

        BranchDto branchDto = new BranchDto();
        branchDto.setActive(true);
        given(martAdaptor.getBranchById(RemoteMartType.GS_FRESH, branchId)).willReturn(branchDto);

        DeliveryReserveRequest deliveryReserveRequest = new DeliveryReserveRequest(RemoteMartType.GS_FRESH, branchId,
                new SimpleDateFormat("yyyy-MM-dd").format(orderRequest.getPaymentOrder().getPurchaseMart().getDeliveryStartDt()), orderRequest.getPaymentOrder().getPurchaseMart().getDeliveryId());
        DeliveryReserveResponse deliveryReserveResponse = new DeliveryReserveResponse("200", "", false, RemoteMartType.GS_FRESH, branchId, "", "12");

        given(realTimeAdaptor.getAvailableDeliveryReserve(deliveryReserveRequest)).willReturn(deliveryReserveResponse);

        // when, then
        assertThatThrownBy(() -> martProdValidationService.validateForOrder(orderRequest))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(ORDER_CREATE_ERROR_5250.getMessage());
    }

    @Test
    public void martProdValidationForOrderRealTimeAvailableStockIsFalse() throws ParseException {
        // given
        OrderRequest orderRequest = aOrderRequest();

        BranchDto branchDtoZip = new BranchDto();
        branchDtoZip.setBranchId(branchId);
        given(martV2Adaptor.getBranchListByZipCode(RemoteMartType.GS_FRESH, zipCode)).willReturn(Lists.newArrayList(branchDtoZip));

        BranchDto branchDto = new BranchDto();
        branchDto.setActive(true);
        given(martAdaptor.getBranchById(RemoteMartType.GS_FRESH, branchId)).willReturn(branchDto);

        DeliveryReserveRequest deliveryReserveRequest = new DeliveryReserveRequest(RemoteMartType.GS_FRESH, branchId,
                new SimpleDateFormat("yyyy-MM-dd").format(orderRequest.getPaymentOrder().getPurchaseMart().getDeliveryStartDt()), orderRequest.getPaymentOrder().getPurchaseMart().getDeliveryId());
        DeliveryReserveResponse deliveryReserveResponse = new DeliveryReserveResponse(
                "200", "", true, RemoteMartType.GS_FRESH, branchId, "", "12");
        given(realTimeAdaptor.getAvailableDeliveryReserve(deliveryReserveRequest)).willReturn(deliveryReserveResponse);

        StockProd stockProd = new StockProd("111122", sellerProdCd, 10, 12000L, "02");
        List<StockProd> stockProds = Lists.newArrayList();
        stockProds.add(stockProd);
        StockResponse stockResponse = new StockResponse("200", "", branchId, stockProds);
        given(realTimeAdaptor.getAvailableStock(any())).willReturn(stockResponse);

        // when, then
        assertThatThrownBy(() -> martProdValidationService.validateForOrder(orderRequest))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(MessageFormat.format(ORDER_CREATE_ERROR_5251.getMessage(),aProd().getBasic().getProdNm()));
    }

    @Test
    public void martProdValidationForOrderMultipleBranch() throws ParseException{
        // given
        OrderRequest orderRequest = aOrderRequest();
        Prod prod1 = aProd();
        prod1.getBasic().setProdNo(1111);
        prod1.getMartProdBranch().setBranchId("GS00011");
        Prod prod2 = aProd();
        prod2.getBasic().setProdNo(2222);
        prod2.getMartProdBranch().setBranchId("GS00022");

        orderRequest.setProducts(Products.create(Lists.newArrayList(prod1, prod2)));

        // when, then
        assertThatThrownBy(() -> martProdValidationService.validateForOrder(orderRequest))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(ORDER_CREATE_ERROR_5260.getMessage());
    }

    @Test
    public void getStockProdsTest_장바구니구매하기() {
        // given
        List<Cart> rtnProdOptionList = Lists.newArrayList();
        rtnProdOptionList.add(aCart());

        // when
        List<StockProd> stockProds = martProdValidationService.getStockProds(Products.create(aProds()), rtnProdOptionList);

        // then
        assertThat(stockProds.get(0).getSellerProdCd()).isEqualTo(sellerProdCd);
    }


    @Test
    public void getStockProdsTest_장바구니담기바로구매하기() {
        // given
        CartOptionSave cartOptionSave = new CartOptionSave();
        cartOptionSave.setQty(12);

        List<CartOptionSave> cartOptionSaves = Lists.newArrayList();
        cartOptionSaves.add(cartOptionSave);

        ProdCartSave prodCartSave = new ProdCartSave();
        prodCartSave.setProdNo(prodNo);
        prodCartSave.setCartOptionSave(cartOptionSaves);

        DealCartSave dealCartSave = new DealCartSave();
        List<ProdCartSave> prodCartSaveList = Lists.newArrayList();
        prodCartSaveList.add(prodCartSave);

        dealCartSave.setProdCartSave(prodCartSaveList);
        dealCartSave.setBranchId(branchId);

        // when
        List<StockProd> stockProds = martProdValidationService.getStockProds(Products.create(aProds()), prodCartSaveList);

        // then
        assertThat(stockProds.get(0).getSellerProdCd()).isEqualTo(sellerProdCd);
    }

    @Test
    public void realStockValidationCodeNotOkTest() {
        // given
        int prodQty = 12;
        int prodPrice = 1000;

        List<StockProd> stockProds = Lists.newArrayList();
        StockProd StockProd = new StockProd(String.valueOf(prodNo), sellerProdCd, prodQty, prodPrice, "01");
        stockProds.add(StockProd);

        StockResponse expectedStockResponse = new StockResponse("300", "success", branchId, stockProds);
        given(realTimeAdaptor.getAvailableStock(
                new StockRequest(RemoteMartType.GS_FRESH, branchId, stockProds))).willReturn(expectedStockResponse);

        // when, then
        assertThat(martProdValidationService.realStockValidation(stockProds, branchId)).isEqualTo("0");
    }

    @Test
    public void realStockValidationCodeStatusSoldOutTest() {
        // given
        int prodQty = 12;
        int prodPrice = 1000;

        List<StockProd> stockProds = Lists.newArrayList();
        StockProd StockProd = new StockProd(String.valueOf(prodNo), sellerProdCd, prodQty, prodPrice, "01");
        stockProds.add(StockProd);

        List<StockProd> expectedStockProds = Lists.newArrayList();
        StockProd expectedStockProd = new StockProd(String.valueOf(prodNo), sellerProdCd, prodQty, prodPrice, "02");
        expectedStockProds.add(expectedStockProd);

        StockResponse expectedStockResponse = new StockResponse("200", "success", branchId, expectedStockProds);
        given(realTimeAdaptor.getAvailableStock(
                new StockRequest(RemoteMartType.GS_FRESH, branchId, stockProds))).willReturn(expectedStockResponse);

        // when, then
        assertThat(martProdValidationService.realStockValidation(stockProds, branchId)).isEqualTo(String.valueOf(prodNo));
    }

    @Test
    public void realStockValidationCodeOkTest() {
        // given
        int prodQty = 12;
        int prodPrice = 1000;

        List<StockProd> stockProds = Lists.newArrayList();
        StockProd StockProd = new StockProd(String.valueOf(prodNo), sellerProdCd, prodQty, prodPrice, "01");
        stockProds.add(StockProd);

        List<StockProd> expectedStockProds = Lists.newArrayList();
        StockProd expectedStockProd = new StockProd(String.valueOf(prodNo), sellerProdCd, prodQty, prodPrice, "01");
        expectedStockProds.add(expectedStockProd);

        StockResponse expectedStockResponse = new StockResponse("200", "success", branchId, expectedStockProds);
        given(realTimeAdaptor.getAvailableStock(
                new StockRequest(RemoteMartType.GS_FRESH, branchId, stockProds))).willReturn(expectedStockResponse);

        // when, then
        assertThat(martProdValidationService.realStockValidation(stockProds, branchId)).isEqualTo("");
    }

    @Test
    public void realStockValidationCode_일부품절() {
        // given
        int prodQty = 12;
        int prodPrice = 1000;

        List<StockProd> stockProds = Lists.newArrayList();
        StockProd StockProd = new StockProd(String.valueOf(prodNo), sellerProdCd, prodQty, prodPrice, "01");
        StockProd StockProd2 = new StockProd(String.valueOf(prodNo+1), sellerProdCd, prodQty, prodPrice, "02");
        StockProd StockProd3 = new StockProd(String.valueOf(prodNo+2), sellerProdCd, prodQty, prodPrice, "02");
        stockProds.add(StockProd);
        stockProds.add(StockProd2);
        stockProds.add(StockProd3);

        StockResponse expectedStockResponse = new StockResponse("200", "success", branchId, stockProds);
        given(realTimeAdaptor.getAvailableStock(
                new StockRequest(RemoteMartType.GS_FRESH, branchId, stockProds))).willReturn(expectedStockResponse);

        // when, then
        assertThat(martProdValidationService.realStockValidation(stockProds, branchId)).isEqualTo(String.valueOf(prodNo+1));
    }
    @Test
    public void invalidStock_getInvalidProdName() {
        // given
        List<Cart> rtnProdOptionList = Lists.newArrayList();
        rtnProdOptionList.add(aCart());

        StockProd stockProd = new StockProd("111122", sellerProdCd, 10, 12000L, "02");
        List<StockProd> stockProds = Lists.newArrayList();
        stockProds.add(stockProd);
        StockResponse stockResponse = new StockResponse("200", "", branchId, stockProds);
        given(realTimeAdaptor.getAvailableStock(any())).willReturn(stockResponse);

        // then
        assertThatThrownBy(() -> martProdValidationService.invalidStock(Products.create(aProds()), rtnProdOptionList,branchId))
                .isInstanceOf(CartValidationException.class)
                .hasMessage(MessageFormat.format(PROD_VALIDATION_50055.getMessage(), aBasic().getProdNm()));


    }

}