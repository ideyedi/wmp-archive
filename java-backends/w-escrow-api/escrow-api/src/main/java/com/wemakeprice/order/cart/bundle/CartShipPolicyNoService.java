package com.wemakeprice.order.cart.bundle;

import com.google.common.collect.Lists;
import com.wemakeprice.escrow.api.mapper.order.CartSelectMapper;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartRequest;
import com.wemakeprice.escrow.common.dto.cart.CartShipPolicyNo;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.mart.adaptor.RemoteMartType;
import com.wemakeprice.mart.adaptor.internal.v1.BranchDto;
import com.wemakeprice.mart.adaptor.internal.v1.MartAdaptor;
import java.util.ArrayList;
import java.util.Collections;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.util.CollectionUtils;

@RequiredArgsConstructor
@Service
public class CartShipPolicyNoService {

    private final CartSelectMapper cartSelectMapper;
    private final MartAdaptor martAdaptor;
    private final CartBundleService cartBundleService;

    private List<CartShipPolicyNo> getCartShipPolicyNoListByMart(CartRequest cartRequest, List<Cart> cartList, User user) {
        if (CollectionUtils.isEmpty(cartList)) {
            return Collections.emptyList();
        }

        Map<String, List<Cart>> groupByBranch = cartList.stream()
                .collect(Collectors.groupingBy(Cart::getBranchId, LinkedHashMap::new, Collectors.toList()));
        Map<String, BranchDto> branchMap = getBranchMap(groupByBranch.keySet());

        List<CartShipPolicyNo> cartShipPolicyNoList = new ArrayList<>();
        for (Map.Entry<String, List<Cart>> entry : groupByBranch.entrySet()) {
            BundleResult result = cartBundleService.toBundle(cartRequest, entry.getValue(), user);
            // FIXME 다른곳에서 주입
            result.setBranch(branchMap.get(entry.getKey()));
            cartShipPolicyNoList.addAll(result.getBundles());
        }
        return cartShipPolicyNoList;
    }

    private Map<String, BranchDto> getBranchMap(Set<String> branchIds) {
        List<BranchDto> branchDtos = martAdaptor.getBranchByIds(RemoteMartType.GS_FRESH, Lists.newArrayList(branchIds));
        return branchDtos.stream()
            .collect(Collectors.toMap(BranchDto::getBranchId, Function.identity()));
    }

    public List<CartShipPolicyNo> getCartShipPolicyNos(CartRequest cartRequest, User user) {
        // 카트 목록 조회
        List<Cart> cartList = cartSelectMapper.selectCartList(cartRequest.getCart());
        if (CollectionUtils.isEmpty(cartList)) {
            return Collections.emptyList();
        }

        if (cartRequest.getCartType() == Cart.CartType.MART) {
            return getCartShipPolicyNoListByMart(cartRequest, cartList, user);
        }
        return cartBundleService.toBundle(cartRequest, cartList, user).getBundles();
    }
}
