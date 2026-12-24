package com.wemakeprice.order.toss.creator;

import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartShipPolicyNo;
import com.wemakeprice.escrow.common.dto.toss.request.TossGetCartsRequest;
import com.wemakeprice.escrow.common.dto.toss.cart.TossCartProduct;
import com.wemakeprice.escrow.common.dto.toss.cart.TossCartProductOption;
import com.wemakeprice.order.toss.comparator.TossCartProductComparator;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

@Component
public class TossCartProductCreator {

    @Value("${front-web-url.pc}")
    private String frontWebUrl;

    @Value("${channel-id.toss}")
    private String channelId;

    public List<TossCartProduct> of(List<CartShipPolicyNo> cartShipPolicyNos, TossGetCartsRequest request) {
        if (CollectionUtils.isEmpty(cartShipPolicyNos)) {
            return Collections.emptyList();
        }

        List<TossCartProduct> cartProducts = new ArrayList<>();

        for (CartShipPolicyNo cartShipPolicyNo : cartShipPolicyNos) {
            for (Cart cart : cartShipPolicyNo.getCartList()) {
                if (this.isIgnoreCart(cart)) {
                    continue;
                }

                TossCartProduct product = this.of(cartShipPolicyNo, cart);

                if (CollectionUtils.isEmpty(product.getOptions())) {
                    continue;
                }

                cartProducts.add(product);
            }
        }

        // 품절 상품 최하단 처리
        cartProducts.sort(new TossCartProductComparator());

        if (request == null) {
            return cartProducts;
        }

        int endIndex = cartProducts.size();

        // 값이 있을 경우 해당 값부터 장바구니 목록을 전달
        if (StringUtils.isNotBlank(request.getLastId())) {
            Optional<TossCartProduct> optProduct = cartProducts.stream()
                .filter(p -> p.getProductId().equals(request.getLastId()))
                .findFirst();

            if (optProduct.isPresent()) {
                int startIndex = cartProducts.indexOf(optProduct.get());
                cartProducts = cartProducts.subList(startIndex, endIndex);
            }
        }

        int reqIndex = request.getSize() == null ? 0 : request.getSize();

        // 값이 있을 경우 해당 값만큼 장바구니 목록을 전달
        if (reqIndex > 0 && reqIndex < endIndex) {
            cartProducts = cartProducts.subList(0, reqIndex);
        }

        return cartProducts;
    }

    /**
     * saleStatus - A:판매중, S:품절/판매중지, F:판매종료
     * dispYn - Y:노출, D:비노출-상세접근만가능, N:비노출-상세접근불가
     * isProdTxtOptionChangeFlag - 텍스트옵션타이틀변경여부
     */
    private boolean isIgnoreCart(Cart cart) {
        return !"A".equals(cart.getSaleStatus())
            || !"Y".equals(cart.getDispYn())
            || cart.isProdTxtOptionChangeFlag();
    }

    private TossCartProduct of(CartShipPolicyNo cartShipPolicyNo, Cart cart) {
        List<TossCartProductOption> options = TossCartProductOptionCreator.of(cartShipPolicyNo, cart);
        BigDecimal productDiscountAmount = BigDecimal.valueOf(cart.getDirectDiscountAmount());
        String detailPageUrl = this.makeDetailPageUrl(cart.getDealNo(), cart.getProdNo());

        return TossCartProduct.builder()
            .productId(String.valueOf(cart.getProdNo()))
            .order(null)
            .thumbnailUrl(cart.getImgUrl())
            .brandName(cart.getPartner().getDisplayPartnerNm())
            .productName(cart.getProdNm())
            .options(options)
            .discountAmount(0L)
            .productDiscountAmount(productDiscountAmount.longValue())
            .detailPageUrl(detailPageUrl)
            .category(null)
            .subCategory(null)
            .deliveryFee(cartShipPolicyNo.calculateShipFee())
            .build();
    }

    private String makeDetailPageUrl(long dealNo, long prodNo) {
        StringBuilder detailPageUrl = new StringBuilder(frontWebUrl);
        detailPageUrl.append("/affiliate/bridge?channelId=").append(channelId);

        if (dealNo > 0L) {
            detailPageUrl.append("&dealNo=").append(dealNo);
        } else {
            detailPageUrl.append("&prodNo=").append(prodNo);
        }

        return detailPageUrl.toString();
    }
}
