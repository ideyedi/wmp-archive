package com.wemakeprice.order.cart.validator.product;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.mapper.order.CartValidationMapper;
import com.wemakeprice.escrow.api.service.cart.PurchaseValidationService;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.cart.PurchaseLimitDuration;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.prod.Sale;
import com.wemakeprice.order.cart.validator.CartAggregate;
import com.wemakeprice.order.product.PurchaseLimitDurationType;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50012;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50013;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50015;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50022;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50023;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50024;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50028;

@Component
@AllArgsConstructor
public class ProductCartDirectBuyValidator implements CartProductValidator {
    private PurchaseValidationService purchaseValidationService;

    private CartValidationMapper cartValidationMapper;

    @Override
    public boolean canApply(Prod product, CartAggregate cartAggregate) {
        return cartAggregate.isDirectOrder();
    }

    @Override
    public void validate(Prod product, CartAggregate aggregate) {
        /** 옵션관련 제약 사항 체크 **/
        List<CartOptionSave> cartOptionSaveList = aggregate.getOptionByProductNo(product.getProdNo());
        /* 구매하기 Action Validation */
        //상품관련 구매하기 validation
        int totProdQty = cartOptionSaveList.stream().mapToInt(CartOptionSave::getQty).sum();
        this.cartProdPurchaseValidation(product, aggregate, totProdQty, cartOptionSaveList.get(0));
        //구매하기 공통 validation
        purchaseValidationService.commonPurchaseValidation(product, cartOptionSaveList, aggregate.getRequest().getDealYn(), Constants.ZERO, aggregate.getUser());
    }

    /**
     * 상품관련 구매하기 Validation
     *
     * @param prod
     * @param totProdQty
     * @param cartOptionSave
     */
    private void cartProdPurchaseValidation(Prod prod, CartAggregate aggregate, int totProdQty, CartOptionSave cartOptionSave) {
        Sale sale = prod.getSale();
        checkPurchaseMinimum(prod, aggregate, totProdQty, cartOptionSave);

        //구매수량 제한
        if (Constants.isFalse(sale.getPurchaseLimitYn())) {
            return;
        }

        checkPurchaseLimitByOrder(prod, aggregate, totProdQty, cartOptionSave);
        checkPurchaseLimitByPeriod(prod, aggregate, totProdQty, cartOptionSave);
    }

    private void checkPurchaseMinimum(Prod prod, CartAggregate aggregate, int totProdQty, CartOptionSave cartOptionSave) {
        Sale sale = prod.getSale();
        /** 구매수량 체크 */
        //9.총 구매수량 < 상품의 최소구매수량
        if (totProdQty < sale.getPurchaseMinCount()) {
            if (aggregate.isDeal()) {
                String[] msg = new String[]{Integer.toString(prod.getSale().getPurchaseMinCount()), prod.getBasic().getProdNm()};
                throw new CartValidationException(PROD_VALIDATION_50022, PROD_VALIDATION_50022.getMessage(), prod.getBasic().getProdNo(), cartOptionSave.getOptNo(), msg);
            } else {
                throw new CartValidationException(PROD_VALIDATION_50012, PROD_VALIDATION_50012.getMessage(), prod.getBasic().getProdNo(), cartOptionSave.getOptNo(), new String[]{Integer.toString(prod.getSale().getPurchaseMinCount())});
            }
        }
    }


    //10.구매수량제한='제한설정 & 1회 최대구매제한' 총구매수량 > 상품 최대 구매수량
    private void checkPurchaseLimitByOrder(Prod prod, CartAggregate aggregate, int totProdQty, CartOptionSave cartOptionSave) {
        Sale sale = prod.getSale();
        if (!PurchaseLimitDurationType.ORDER.isType(sale.getPurchaseLimitDuration())) {
            return;
        }

        if (totProdQty > sale.getPurchaseLimitCount()) {
            if (aggregate.isDeal()) {
                String[] msg = new String[]{Integer.toString(prod.getSale().getPurchaseLimitCount()), prod.getBasic().getProdNm()};
                throw new CartValidationException(PROD_VALIDATION_50023, PROD_VALIDATION_50023.getMessage(), prod.getBasic().getProdNo(), cartOptionSave.getOptNo(), msg);
            } else {
                throw new CartValidationException(PROD_VALIDATION_50013, PROD_VALIDATION_50013.getMessage(), prod.getBasic().getProdNo(), cartOptionSave.getOptNo(), new String[]{Integer.toString(prod.getSale().getPurchaseLimitCount())});
            }
        }
    }

    private void checkPurchaseLimitByPeriod(Prod prod, CartAggregate aggregate, int totProdQty, CartOptionSave cartOptionSave) {
        Sale sale = prod.getSale();
        //11.구매수량제한 ='제한설정 & 기간제한' 총구매수량 > 상품 최대 구매수량
        if (!PurchaseLimitDurationType.PERIOD.isType(sale.getPurchaseLimitDuration())) {
            return;
        }

        //제한설정 : Y, 기간제한 상품은 비회원 구매 불가
        if (!aggregate.isMember()) {
            throw new CartValidationException(PROD_VALIDATION_50028, PROD_VALIDATION_50028.getMessage(), prod.getBasic().getProdNo());
        }

        PurchaseLimitDuration purchaseLimitDuration = cartValidationMapper.selectOrderPurchaseLimitDurationPeriod(aggregate.getMid(), prod.getBasic().getProdNo(), prod.getSale().getPurchaseLimitDay());
        if (StringUtils.isEmpty(purchaseLimitDuration)) {
            purchaseLimitDuration = new PurchaseLimitDuration();
        }
        //(주문수량+기간내주문수량) > 구매제한 갯수
        if ((totProdQty + purchaseLimitDuration.getProdQty()) > sale.getPurchaseLimitCount()) {
            if (aggregate.isDeal()) {
                String[] msg = new String[]{
                        Integer.toString(prod.getSale().getPurchaseLimitDay())
                        , Integer.toString(prod.getSale().getPurchaseLimitCount())
                        , prod.getBasic().getProdNm()};
                throw new CartValidationException(PROD_VALIDATION_50024, PROD_VALIDATION_50024.getMessage(), prod.getBasic().getProdNo(), cartOptionSave.getOptNo(), msg);
            } else {
                String[] msg = new String[]{
                        Integer.toString(prod.getSale().getPurchaseLimitDay())
                        , Integer.toString(prod.getSale().getPurchaseLimitCount())};
                throw new CartValidationException(PROD_VALIDATION_50015, PROD_VALIDATION_50015.getMessage(), prod.getBasic().getProdNo(), cartOptionSave.getOptNo(), msg);
            }
        }
    }

}
