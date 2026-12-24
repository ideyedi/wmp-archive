package com.wemakeprice.order.cart.bundle;

import com.google.common.collect.Lists;
import com.wemakeprice.escrow.api.service.cart.CartSortService;
import com.wemakeprice.escrow.api.service.cart.CartProductSortCollection;
import com.wemakeprice.escrow.api.service.ship.DeliveryDateService;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartOption;
import com.wemakeprice.escrow.common.dto.cart.CartRequest;
import com.wemakeprice.escrow.common.dto.cart.CartShipPolicyNo;
import com.wemakeprice.escrow.common.dto.ship.DeliveryAvailableDateRequest;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.order.product.BundleKindType;
import com.wemakeprice.order.product.DesiredDelivery;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@RequiredArgsConstructor
@Service
public class CartBundleService {

    private final CartSortService cartSortService;
    private final DeliveryDateService deliveryDateService;

    public BundleResult toBundle(CartRequest cartRequest, List<Cart> cartList, User user) {
        CartProductSortCollection cartProductSortCollection = cartSortService.getCartProductSortCollection(cartRequest, cartList, user.getIsAdult());
        return this.toBundle(cartProductSortCollection.getCarts());
    }

    public BundleResult toBundle(List<Cart> carts) {
        Map<String, List<Cart>> policyNoCartListMap = carts.stream()
            .collect(Collectors.groupingBy(c -> c.getShip().getShipPolicyNo(), LinkedHashMap::new, Collectors.toList()));

        List<CartShipPolicyNo> cartShipPolicyNos = policyNoCartListMap.entrySet().stream()
            .map(this::createBundle)
            .flatMap(Collection::stream)
            .collect(Collectors.toList());

        return BundleResult.create(cartShipPolicyNos);
    }

    private List<CartShipPolicyNo> createBundle(Map.Entry<String, List<Cart>> bundleTarget) {
        Cart represent = bundleTarget.getValue().get(0);
        if (BundleKindType.BUNDLE.isEqual(represent.getShip().getBundleKind())) {
            return Lists.newArrayList(CartShipPolicyNoCreator.create(bundleTarget.getValue()));
        }
        return bundleTarget.getValue().stream()
            .map(CartShipPolicyNoCreator::create)
            .collect(Collectors.toList());
    }

    public List<String> getDeliveryAvailableDates(List<CartShipPolicyNo> bundles) {
        // 배송업체 2개 이상인 경우
        if (bundles.size() > 1) {
            return Collections.emptyList();
        }

        CartShipPolicyNo bundle = bundles.get(0);
        DesiredDelivery desiredDelivery = bundle.getDesiredDelivery();
        // 희망배송일 미사용
        if (desiredDelivery == null || DesiredDelivery.N.equals(desiredDelivery)) {
            return Collections.emptyList();
        }

        try {
            List<DeliveryAvailableDateRequest> deliveryAvailableDateRequests = new ArrayList<>();
            for (Cart cart : bundle.getCartList()) {
                CartOption cartOption = cart.getCartOption().get(0);
                String extProdCd = "Y".equals(cart.getOptYn()) ? cartOption.getSellerOptCd() : cart.getSellerProdCd();
                // 필수 파라미터(외부상품코드, 상품번호) 누락
                if (StringUtils.isEmpty(extProdCd) || cart.getProdNo() <= 0) {
                    return Collections.emptyList();
                }

                deliveryAvailableDateRequests.add(
                    DeliveryAvailableDateRequest.builder()
                        .hopeDeliveryType(desiredDelivery.getHopeDeliveryType())
                        .extSellerCd(cart.getPartnerId())
                        .extProdCd(extProdCd)
                        .partnerId(cart.getPartnerId())
                        .prodNo(String.valueOf(cart.getProdNo()))
                        .optNo(String.valueOf(cartOption.getOptNo()))
                        .qty(cartOption.getQty())
                        .build()
                );
            }

            return deliveryDateService.getDeliveryAvailableDates(deliveryAvailableDateRequests);

        } catch (Exception e) {
            log.error("배송가능일 조회 실패", e);
        }

        return Collections.emptyList();
    }
}
