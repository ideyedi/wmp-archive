package com.wemakeprice.order.api.v1.ordersheet.product;

import com.wemakeprice.escrow.api.service.cart.CartValidationService;
import com.wemakeprice.escrow.api.service.mart.MartProdValidationService;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.order.adaptor.v1.ordersheet.OrderReferrerPage;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class OrderSheetCartProductValidator {
    private final CartValidationService cartValidationService;
    private final MartProdValidationService martProdValidationService;
    /**
     * 구매하기시 상품 Validation 체크
     * <p>
     * 1. 전통주 사업자 또는 판매업체 구매제한
     * 2. 장바구니 구매하기 Validation
     *
     * @throws Exception
     */
    public void validate(OrderSheetCartProduct orderSheetCartProduct) throws Exception {
        List<Cart> rtnProdOptionList = orderSheetCartProduct.getRtnProdOptionList();
        if (orderSheetCartProduct.getOrderReferrerPage() == OrderReferrerPage.CART) { //카트에서 구매하기 눌렀을때.
            cartValidationService.purchaseValidationFromCart(orderSheetCartProduct.getProdList(), orderSheetCartProduct.getRtnCartList(), "Y", orderSheetCartProduct.getUser(), orderSheetCartProduct.getCartNo(), orderSheetCartProduct.getPurchaseProdType(), rtnProdOptionList);
        }

        //마트상품 이면 validation
        Cart cart = rtnProdOptionList.get(0);
        if (StringUtils.isNotEmpty(cart.getBranchId())) {
            martProdValidationService.validateZipCodeBranchMapping(orderSheetCartProduct.getBaseShipZipcode(),cart.getBranchId());
        }
    }
}
