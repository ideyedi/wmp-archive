package com.wemakeprice.order.product;

import com.wemakeprice.escrow.common.dto.prod.Prod;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.wemakeprice.escrow.common.Constants.Y;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_MALL_TYPE_NPU;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_MALL_TYPE_RP1;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_MALL_TYPE_RP2;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_MALL_TYPE_RP3;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_MALL_TYPE_RP4;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_MALL_TYPE_RP5;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_MALL_TYPE_RP6;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_MALL_TYPE_RP7;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_MALL_TYPE_RP8;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_PROD_TYPE_E;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_PROD_TYPE_L;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_PROD_TYPE_M;

@Setter
@Getter
@EqualsAndHashCode(of = {"values"})
@ToString(of = {"values"})
public class Products {
    private List<Prod> values;
    private Map<Long, Prod> cache;

    private Products(List<Prod> param) {
        List<Prod> products = Optional.ofNullable(param).orElse(Collections.emptyList());
        this.values = products;
        this.cache = products.stream().collect(Collectors.toMap(Prod::getProductNo, Function.identity()));
    }

    public static Products create(List<Prod> param) {
        return new Products(param);
    }

    public Prod get(long prodNo) {
        return cache.get(prodNo);
    }

    public Optional<Prod> getOptional(long prodNo) {
        return Optional.ofNullable(get(prodNo));
    }

    public boolean containMartProduct() {
        return values.stream().anyMatch(prod -> prod.getBasic().getProdType().equals(ORDER_PROD_PROD_TYPE_M));
    }

    public Map<Long, Prod> map() {
        return cache;
    }

    public boolean isContainNpuRpuProduct() {
        return values.stream().anyMatch(p -> ORDER_PROD_MALL_TYPE_NPU.equals(p.getBasic().getMallType()) || ORDER_PROD_MALL_TYPE_RP1.equals(p.getBasic().getMallType()) || ORDER_PROD_MALL_TYPE_RP2.equals(p.getBasic().getMallType())
                || ORDER_PROD_MALL_TYPE_RP3.equals(p.getBasic().getMallType()) || ORDER_PROD_MALL_TYPE_RP4.equals(p.getBasic().getMallType()) || ORDER_PROD_MALL_TYPE_RP5.equals(p.getBasic().getMallType())
                || ORDER_PROD_MALL_TYPE_RP6.equals(p.getBasic().getMallType()) || ORDER_PROD_MALL_TYPE_RP7.equals(p.getBasic().getMallType()) || ORDER_PROD_MALL_TYPE_RP8.equals(p.getBasic().getMallType())); // NPU/RPU 전용상품 포함 여부
    }

    public boolean isCartLimit() {
        return values.stream().anyMatch(p -> p.getSale().getBasketLimitYn().equals(Y));
    }

    public boolean isOnlyETicketOrder() {
        return values.stream().allMatch(p -> p.getBasic().getProdType().equals(ORDER_PROD_PROD_TYPE_E));
    }

    public boolean isOnlyLocalOrder() {
        return values.stream().allMatch(p -> p.getBasic().getProdType().equals(ORDER_PROD_PROD_TYPE_L));
    }

    public int size() {
        return values.size();
    }

    public Set<Long> getProductsNos() {
        return cache.keySet();
    }

    public boolean isContainExpProduct() {
        return values.stream().anyMatch(p -> MallType.EXP.isType(p.getBasic().getMallType()));
    }
}