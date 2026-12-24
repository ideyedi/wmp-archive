package com.wemakeprice.escrow.api.service.cart;

import static com.wemakeprice.escrow.common.Constants.CONDITION_TYPE_A;
import static com.wemakeprice.escrow.common.Constants.CONDITION_TYPE_B;
import static com.wemakeprice.escrow.common.Constants.CONDITION_TYPE_C;
import static com.wemakeprice.escrow.common.Constants.CONDITION_TYPE_D;
import static com.wemakeprice.escrow.common.Constants.PROD_SHIP_METHOD_OD;
import static com.wemakeprice.escrow.common.Constants.PROD_SHIP_METHOD_OP;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_TRANS_TYPE_C;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_TRANS_TYPE_D;

import com.google.common.collect.Lists;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderGetDto;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.order.Conditions;
import com.wemakeprice.escrow.common.dto.order.production.GlobalPartner;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;

@Getter
@NoArgsConstructor
public class CartProductSortCollection {

    @Setter
    private List<Cart> carts;
    private List<DiscountOrderGetDto> discounts;
    private List<Conditions> conditionsList;
    private List<Prod> products;

    public static CartProductSortCollection create(List<Prod> prodList, List<Cart> cartList, List<Conditions> conditionList) {
        CartProductSortCollection collection = new CartProductSortCollection();
        collection.carts = cartList;
        collection.discounts = cartList.stream()
            .map(Cart::getDirectProdList)
            .filter(CollectionUtils::isNotEmpty)
            .flatMap(Collection::stream)
            .collect(Collectors.toList());
        collection.conditionsList = conditionList;
        collection.products = prodList;
        return collection;
    }

    /**
     * 상품할인 합계를 계산한다
     */
    public long getSumTotalSalePriceDiscount() {
        if (CollectionUtils.isEmpty(discounts)) {
            return 0L;
        }

        long sumTotalSalePriceDiscount = discounts.stream()
            .mapToLong(DiscountOrderGetDto::getSalePriceDiscount)
            .sum();
        if (sumTotalSalePriceDiscount < 0L) {
            sumTotalSalePriceDiscount = 0L;
        }

        return sumTotalSalePriceDiscount;
    }

    /**
     * 제 3자 제공동의 리스트
     */
    public List<Conditions> getRtnConditionList() {
        if (CollectionUtils.isEmpty(conditionsList)) {
            return Collections.emptyList();
        }

        // 총 갯수와 직매입의 갯수가 동일하면 거래유형을 직매입으로 만든다
        if (conditionsList.stream().allMatch(p -> ORDER_PROD_TRANS_TYPE_D.equals(p.getTransType()))) {
            Conditions conditions = new Conditions();
            conditions.setTransType(CONDITION_TYPE_D);
            return Lists.newArrayList(conditions);
        }

        return conditionsList.stream()
            .filter(p -> !ORDER_PROD_TRANS_TYPE_D.equals(p.getTransType()))
            .collect(Collectors.toList());
    }

    public String getConditionStr() {
        return getRtnConditionList().stream()
            .anyMatch(c -> c.getTransType().equals(CONDITION_TYPE_D)) ? "Y" : "N";
    }

    public List<String> getConsentNoticeType() {

        boolean transTypeC = products.stream().anyMatch(p -> ORDER_PROD_TRANS_TYPE_C.equals(p.getBasic().getTransType()));
        boolean allTransTypeD = products.stream().allMatch(p -> ORDER_PROD_TRANS_TYPE_D.equals(p.getBasic().getTransType()));
        boolean oversea = products.stream().anyMatch(p -> (p.getShip().getShipMethod().equals(PROD_SHIP_METHOD_OP) || p.getShip().getShipMethod().equals(PROD_SHIP_METHOD_OD)));

        List<String> consentNoticeTypes = new ArrayList<>();
        if (transTypeC) {
            if (oversea) {
                consentNoticeTypes.add(CONDITION_TYPE_A);
            } else {
                consentNoticeTypes.add(CONDITION_TYPE_B);
            }
        }
        if (allTransTypeD) {
            consentNoticeTypes.add(CONDITION_TYPE_C);
        }
        return consentNoticeTypes;
    }

    /**
     * 개인정보 국외이전 글로벌 파트너 정보
     */
    public List<GlobalPartner> getGlobalPartnerList() {
        if (CollectionUtils.isEmpty(products)) {
            return Collections.emptyList();
        }

        return products.stream()
            .map(Prod::getPartner)
            .distinct()
            .filter(partner ->
                    "GLOBAL".equals(partner.getOperatorType())
                    && !"대한민국".equals(partner.getCountryNm())
            )
            .map(partner -> {
                GlobalPartner globalPartner = new GlobalPartner();
                globalPartner.setBusinessNm(partner.getBusinessNm());
                globalPartner.setCountryNm(partner.getCountryNm());
                globalPartner.setInfoCenter(partner.getInfoCenter());

                return globalPartner;
            })
            .collect(Collectors.toList());
    }

    /**
     * 장바구니에서 마트의 한 지점만 주문이 가능하여
     * 첫 번째 상품의 지점 Id를 가져온다.
     */
    public String getBranchId() {
        if (CollectionUtils.isEmpty(carts)) {
            return null;
        }
        return carts.get(0).getBranchId();
    }
}
