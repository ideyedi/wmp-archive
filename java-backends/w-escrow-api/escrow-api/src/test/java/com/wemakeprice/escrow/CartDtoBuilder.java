package com.wemakeprice.escrow;

import com.google.common.collect.Lists;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartDelete;
import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.cart.CartPathSeed;
import com.wemakeprice.escrow.common.dto.cart.CartSave;
import com.wemakeprice.escrow.common.dto.cart.CartSaveResponse;
import com.wemakeprice.escrow.common.dto.cart.DealCartSave;
import com.wemakeprice.escrow.common.dto.cart.ProdCartSave;
import com.wemakeprice.escrow.common.dto.order.PurchaseProdType;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.prod.Addition;
import com.wemakeprice.escrow.common.dto.prod.Basic;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.prod.Sale;
import com.wemakeprice.green.web.client.header.CartHeader;

import com.wemakeprice.order.product.SaleStatus;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_PROD_TYPE_E;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_PROD_TYPE_L;

public class CartDtoBuilder {

    private CartDtoBuilder() {
    }

    /**
     * 상품유형에 따른 상품 리턴하는 헬퍼
     *
     * @param prodType
     * @return
     */
    public static Prod makeProdHelper(String prodType) {
        Prod prod = new Prod();
        Basic basic = new Basic();
        Addition addition = new Addition();
        basic.setProdType(prodType);
        prod.setBasic(basic);
        prod.setAddition(addition);
        return prod;
    }

    /**
     * 상품유형에 따른 상품리스트 리턴하는 헬퍼
     *
     * @param prodType
     * @return
     */
    public static List<Prod> makeProdListHelper(String prodType) {
        Basic basic = new Basic();
        basic.setProdType(prodType);
        Prod prod = new Prod();
        prod.setBasic(basic);
        prod.getBasic().setDispYn(Constants.Y);
        prod.getBasic().setSaleStatus(SaleStatus.SALE.getCode());
        prod.setSale(new Sale());
        List<Prod> prodList = new ArrayList<>();
        prodList.add(prod);
        return prodList;
    }

    /**
     * 상품유형에 따른 구매상품타입 리턴하는 헬퍼
     *
     * @param prodType
     * @return
     */
    public static PurchaseProdType makePurchaseProdTypeHelper(String prodType) {
        PurchaseProdType purchaseProdType = new PurchaseProdType();

        switch (prodType) {
            case ORDER_PROD_PROD_TYPE_E:
                purchaseProdType.setContainTicket(true);
                break;
            case ORDER_PROD_PROD_TYPE_L:
                purchaseProdType.setContainLocalProd(true);
                break;
        }
        return purchaseProdType;
    }

    public static DealCartSave createDealCartSave(long dealNo, long cartNo, long mid, String sessionId, int prodCount, int optCount) {
        DealCartSave dealCartSave = new DealCartSave();
        dealCartSave.setMid(mid);
        dealCartSave.setCartNo(cartNo);
        dealCartSave.setSessionId(sessionId);
        dealCartSave.setDealNo(dealNo);
        dealCartSave.setDealYn("Y");
        dealCartSave.setProdCartSave(createProdList(prodCount, optCount));
        return dealCartSave;
    }

    public static DealCartSave createDealCartSave(int prodCount, int optCount) {
        ThreadLocalRandom current = ThreadLocalRandom.current();
        int dealNo = current.nextInt(1, 100);
        int prodNo = current.nextInt(1, 100);
        int mid = current.nextInt(1, 100);
        return createDealCartSave(dealNo, prodNo, mid, createSessionId(), prodCount, optCount);
    }

    public static List<ProdCartSave> createProdList(int prodCount, int optCount) {
        return IntStream.rangeClosed(1, prodCount)
                .mapToObj(seq -> {
                    ProdCartSave prod = new ProdCartSave();
                    prod.setProdNo(seq);
                    prod.setSalePrice(seq * 1000);
                    prod.setCartLimitYn("N");
                    prod.setCartOptionSave(createOptionList(optCount));
                    return prod;
                }).collect(Collectors.toList());
    }

    public static List<CartOptionSave> createOptionList(int optCount) {
        return IntStream.rangeClosed(1, optCount)
                .mapToObj(seq -> {
                    CartOptionSave option = new CartOptionSave();
                    option.setOptNo(seq);
                    option.setCartSeq(seq);
                    option.setTopt1Title(seq + "title1");
                    option.setTopt2Title(seq + "title2");
                    option.setTopt1Val(seq + "val1");
                    option.setTopt2Val(seq + "val2");
                    option.setQty(1);
                    return option;
                }).collect(Collectors.toList());
    }

    public static List<OrderOpt> createOrderOptList(long cartNo, long orderNo, int orderOptCount) {
        return IntStream.rangeClosed(1, orderOptCount)
                .mapToObj(seq -> {
                    OrderOpt orderOpt = new OrderOpt();
                    orderOpt.setOrderNo(orderNo);
                    orderOpt.setCartNo(cartNo);
                    orderOpt.setOptNo(seq);
                    orderOpt.setTopt1Title(seq + "title1");
                    orderOpt.setTopt2Title(seq + "title2");
                    orderOpt.setTopt1Val(seq + "val1");
                    orderOpt.setTopt2Val(seq + "val2");
                    orderOpt.setOptQty(1);
                    return orderOpt;
                }).collect(Collectors.toList());
    }

    public static List<Prod> createProds(int prodCount) {
        return IntStream.rangeClosed(1, prodCount)
                .mapToObj(seq -> {
                    Prod prod = new Prod();
                    prod.setBasic(new Basic());

                    Basic basic = prod.getBasic();
                    basic.setProdNo(seq);
                    basic.setDcateCd(1);
                    basic.setLcateCd(2);
                    basic.setMcateCd(3);
                    basic.setScateCd(4);

                    return prod;
                }).collect(Collectors.toList());
    }

    public static CartSaveResponse createCartSaveResponse(long cartNo, String sessionId, int cartSaveCount) {
        CartSaveResponse cartSaveResponse = new CartSaveResponse();
        CartHeader cartHeader = new CartHeader();
        cartHeader.setCartNo(cartNo);
        cartHeader.setSessionId(sessionId);
        cartSaveResponse.setCartHeader(cartHeader);
        cartSaveResponse.setCartSaveCount(cartSaveCount);
        return cartSaveResponse;
    }

    public static CartPathSeed createCartPathSeed(long cartNo, String sessionId, long mid) {
        CartPathSeed cartPathSeed = new CartPathSeed();
        cartPathSeed.setCartNo(cartNo);
        cartPathSeed.setSessionId(sessionId);
        cartPathSeed.setMid(mid);
        return cartPathSeed;
    }


    public static CartSave createCartSave(long prodNo, long mid, long cartNo, String sessionId) {
        CartSave cartSave = new CartSave();
        cartSave.setProdNo(prodNo);
        cartSave.setMid(mid);
        cartSave.setCartNo(cartNo);
        cartSave.setSessionId(sessionId);
        cartSave.setCartOptionSave(Collections.emptyList());
        return cartSave;
    }

    public static CartSave createCartSave(long prodNo, long mid, long cartNo) {
        return createCartSave(prodNo, mid, cartNo, createSessionId());
    }

    public static String createSessionId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    public static CartDelete createCartDelete(long cartNo) {
        CartDelete cartDelete = new CartDelete();
        cartDelete.setCartNo(cartNo);
        cartDelete.setMid(4L);
        cartDelete.setSessionId(UUID.randomUUID().toString());
        cartDelete.setProdNo(5L);
        cartDelete.setCartSeq(Lists.newArrayList(1L, 2L));
        cartDelete.setProdNoList(Lists.newArrayList(1L, 2L));
        cartDelete.setBranchId("1234");
        return cartDelete;
    }

    public static CartDelete createCartDelete() {
        return createCartDelete(1);
    }

    public static List<Cart> createCartListWithProductId(int prodCount) {
        return IntStream.rangeClosed(1, prodCount)
                .mapToObj(seq -> {
                    Cart cart = new Cart();
                    cart.setProdNo(seq);
                    cart.setMid(1);
                    return cart;
                }).collect(Collectors.toList());
    }
}
