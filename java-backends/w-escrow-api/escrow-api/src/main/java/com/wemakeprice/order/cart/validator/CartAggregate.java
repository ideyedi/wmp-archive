package com.wemakeprice.order.cart.validator;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.cart.DealCartSave;
import com.wemakeprice.escrow.common.dto.cart.ProdCartSave;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.order.product.ProductType;
import lombok.Getter;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_COMMON_VALIDATION_50302;

@Getter
public class CartAggregate {
    private DealCartSave request;
    private User user;
    private List<Prod> products;
    private Map<String, List<CartOptionSave>> requestOptionMap;

    public CartAggregate(DealCartSave request, User user, List<Prod> products) {
        // 장바구니 제한여부 세팅
        //대상상품정보를 Map방식으로 변환 (딜구매시 동일상품번호가 입력될경우 Duplicate Key 발생에 대해 처리)
        Map<Long, String> cartLimitMap = products.stream().collect(
                Collectors.toMap(Prod::getProdNo, x -> x.getSale().getBasketLimitYn(), (e1, e2) -> e1));
        //장바구니제한여부 저장
        for (ProdCartSave prodCartSave : request.getProdCartSave()) {
            prodCartSave.setCartLimitYn(cartLimitMap.get(prodCartSave.getProdNo()));
        }

        this.request = request;
        this.requestOptionMap = request.createOptionMap();
        this.user = user;
        this.products = products;
    }

    // 구매하기 여부
    public boolean isDirectOrder() {
        return Constants.Y.equals(request.getSelectionYn());
    }

    public boolean isCartSave() {
        return !isDirectOrder();
    }
    public boolean isDeal() {
        return Constants.Y.equals(request.getDealYn());
    }

    public String[] getCartOrPurchaseMsg() {
        return isDirectOrder() ? new String[]{"구매할 수"} : new String[]{"장바구니에 담을 수"};
    }

    public boolean isMember() {
        return user.isMemberOrderTrue();
    }

    public boolean hasProduct(ProductType productType) {
        return products.stream().anyMatch(p -> p.getProductType() == productType);
    }

    public List<Prod> getProducts(ProductType productType) {
        return products.stream().filter(p -> p.getProductType() == productType)
                .collect(Collectors.toList());
    }

    public boolean isMartOrder() {
        return hasProduct(ProductType.MART);
    }

    public long getMid() {
        return user.getMid();
    }

    public List<CartOptionSave> getOptionByProductNo(long productNo) {
        if (!requestOptionMap.containsKey(Long.toString(productNo))) {
            throw new CartValidationException(CART_COMMON_VALIDATION_50302,CART_COMMON_VALIDATION_50302.getMessage());
        }
        return requestOptionMap.get(Long.toString(productNo));
    }
}
