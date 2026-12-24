package com.wemakeprice.order.toss.creator;

import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartOption;
import com.wemakeprice.escrow.common.dto.cart.CartShipPolicyNo;
import com.wemakeprice.escrow.common.dto.prod.ShipMethod;
import com.wemakeprice.escrow.common.dto.toss.cart.TossCartProductOption;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TossCartProductOptionCreator {

    public static List<TossCartProductOption> of(CartShipPolicyNo cartShipPolicyNo, Cart cart) {
        if (CollectionUtils.isEmpty(cart.getCartOption())) {
            return Collections.emptyList();
        }

        return cart.getCartOption().stream()
            .filter(TossCartProductOptionCreator::isNotIgnoreCartOption)
            .map(cartOption -> TossCartProductOptionCreator.of(cartShipPolicyNo, cart, cartOption))
            .collect(Collectors.toList());
    }

    private static TossCartProductOption of(CartShipPolicyNo cartShipPolicyNo, Cart cart, CartOption cartOption) {
        String optionId = cartOption.getOptNo() + "-" + cartOption.getCartSeq();
        String optionName = makeOptionName(cartOption, cart.getOptYn(), cart.getTxtOptYn());
        BigDecimal originalPrice = makeOriginalPrice(cart.getProdSalePrice(), cartOption.getQty());
        BigDecimal unitPrice = BigDecimal.valueOf(cartOption.getOptSalePrice());
        boolean internationalShip = isInternationalShip(cartShipPolicyNo.getShipMethod());

        return TossCartProductOption.builder()
            .optionId(optionId)
            .optionName(optionName)
            .quantity(cartOption.getQty())
            .remainingCount(null)
            .soldout(false)
            .fullfillment(false)
            .originalPrice(originalPrice.longValue())
            .price(originalPrice.longValue())
            .unitPrice(unitPrice.longValue())
            .discountRate(null)
            .internationalShip(internationalShip)
            .build();
    }

    private static String makeOptionName(CartOption cartOption, String optYn, String txtOptYn) {
        StringBuilder optionName = new StringBuilder();

        if ("Y".equals(optYn)) {
            optionName.append(cartOption.getSelectedOptionValues().stream()
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.joining(" ・ ")));
        }

        if ("Y".equals(txtOptYn)) {
            if (StringUtils.isNotBlank(optionName.toString())) {
                optionName.append(" ・ ");
            }

            optionName.append(cartOption.getTopt1Title())
                .append(" : ")
                .append(cartOption.getTopt1Val());

            if (StringUtils.isNotBlank(cartOption.getTopt2Title())) {
                optionName.append(" ・ ")
                    .append(cartOption.getTopt2Title())
                    .append(" : ")
                    .append(cartOption.getTopt2Val());
            }
        }

        if (StringUtils.isNotBlank(optionName.toString())) {
            return optionName.toString();
        }

        return "옵션없음";
    }

    /**
     * saleStatus - A:판매중, S:품절
     * dispYn - Y:노출, N:비노출
     */
    private static boolean isNotIgnoreCartOption(CartOption cartOption) {
        return "A".equals(cartOption.getSaleStatus()) && "Y".equals(cartOption.getDispYn());
    }

    private static BigDecimal makeOriginalPrice(long optSalePrice, int qty) {
        BigDecimal unitPrice = BigDecimal.valueOf(optSalePrice);
        BigDecimal quantity = BigDecimal.valueOf(qty);
        return unitPrice.multiply(quantity);
    }

    private static boolean isInternationalShip(String shipMethodStr) {
        ShipMethod shipMethod = ShipMethod.from(shipMethodStr);

        if (shipMethod == null) {
            return false;
        }

        return shipMethod.isOversea();
    }
}
