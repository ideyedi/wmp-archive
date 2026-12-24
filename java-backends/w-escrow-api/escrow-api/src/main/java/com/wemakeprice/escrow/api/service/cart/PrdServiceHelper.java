package com.wemakeprice.escrow.api.service.cart;

import com.google.common.collect.Lists;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartOption;
import com.wemakeprice.escrow.common.dto.cart.CartOptionParam;
import com.wemakeprice.escrow.common.dto.cart.CartSave;
import com.wemakeprice.escrow.common.dto.cart.DealCartSave;
import com.wemakeprice.escrow.common.dto.prod.OptionProd;
import com.wemakeprice.escrow.common.dto.response.ApiName;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.web.util.UriComponentsBuilder;

public class PrdServiceHelper {

    public enum DBType {
        MASTER,
        SLAVE
    }

    /**
     * fdeal-api)) 상품조회 - 선택형 전체옵션 Param Create
     */
    public static List<OptionProd> createProdOptionsFrom(DealCartSave dealCartSave) {
        if (dealCartSave == null) {
            return Collections.emptyList();
        }

        return dealCartSave.getProdCartSave().stream()
            .map(prodCart -> OptionProd.from(prodCart, dealCartSave.getBranchId()))
            .collect(Collectors.toList());
    }

    /**
     * fdeal-api)) 상품조회 - 선택형 전체옵션 Param Create
     */
    public static List<OptionProd> createProdOptionsFrom(CartSave cartSave) {
        if (cartSave == null) {
            return Collections.emptyList();
        }

        return Lists.newArrayList(OptionProd.from(cartSave));
    }

    public static List<OptionProd> createProdOption(CartOptionParam optParam) {
        OptionProd optionProd = new OptionProd();
        optionProd.setProdNo(optParam.getProdNo());
        optionProd.setBranchId(optParam.getBranchId());
        return Lists.newArrayList(optionProd);
    }

    /**
     * fdeal-api) 상품 조회를 위한 requestParam 생성
     */
    public static List<OptionProd> createProdOptions(List<Cart> cartList) {
        return cartList.stream()
            .map(m -> {
                OptionProd optionProd = new OptionProd();
                optionProd.setProdNo(m.getProdNo());
                optionProd.setOptNoList(m.getCartOption().stream().map(CartOption::getOptNo).collect(Collectors.toList()));
                optionProd.setBranchId(m.getBranchId());

                return optionProd;
            })
            .collect(Collectors.toList());
    }

    public static List<OptionProd> createProdOptionsFrom(List<Long> prodNoList) {
        return prodNoList.stream()
                .map(p -> {
                OptionProd optionProd = new OptionProd();
                optionProd.setProdNo(p);

                return optionProd;
            })
            .collect(Collectors.toList());
    }

    public static String makeUrlForCategoryByProdNo(String param){
        return UriComponentsBuilder.fromPath(ApiName.GET_CATEGORIES_BY_PROD_NO_LIST.getPath())
                .buildAndExpand(param)
                .toUriString();
    }
}
