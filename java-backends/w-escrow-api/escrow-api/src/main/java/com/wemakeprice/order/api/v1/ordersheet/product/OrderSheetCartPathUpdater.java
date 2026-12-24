package com.wemakeprice.order.api.v1.ordersheet.product;

import com.google.common.collect.Lists;
import com.wemakeprice.escrow.api.mapper.order.CartPathMapper;
import com.wemakeprice.escrow.common.dto.cart.CartCouponPath;
import com.wemakeprice.escrow.common.dto.cart.CartPath;
import com.wemakeprice.order.adaptor.v1.ordersheet.product.OrderSheetProductRequest;
import com.wemakeprice.order.adaptor.v1.ordersheet.product.OrderSheetProductResponse;
import com.wemakeprice.order.adaptor.v1.ordersheet.product.Product;
import com.wemakeprice.order.adaptor.v1.ordersheet.product.ProductBundle;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class OrderSheetCartPathUpdater {
    private final CartPathMapper cartPathMapper;

    public void cartPathUpdate(OrderSheetProductResponse response, OrderSheetProductRequest request) {
        insertCouponPopUpInfo(response.getProductBundles(), request.getCartPathNo(), request.getMid(), request.getSessionId());
        updateCartPathOptPrice(response, request.getCartPathNo());
    }

    /**
     * 주문서 쿠폰대상 상품정보 저장
     *
     * @param cartPathNo
     */
    public void insertCouponPopUpInfo(List<ProductBundle> productBundles, long cartPathNo, long mid, String sessionId) {

        cartPathMapper.deleteCartCouponPath(cartPathNo, mid, sessionId);

        List<CartCouponPath> cartCouponPathList = new ArrayList<>();
        for (ProductBundle productBundle : productBundles) {
            for (Product product : productBundle.getProducts()) {
                CartCouponPath cartCouponPath = new CartCouponPath();
                cartCouponPath.setCartPathNo(cartPathNo);
                cartCouponPath.setMid(mid);
                cartCouponPath.setSessionId(sessionId);
                cartCouponPath.setProdNo(product.getProdNo());
                cartCouponPath.setProdNm(product.getProdNm());
                cartCouponPath.setImgUrl(product.getImgUrl());
                cartCouponPath.setLcateCd(product.getLcateCd());
                cartCouponPath.setMcateCd(product.getMcateCd());
                cartCouponPath.setScateCd(product.getScateCd());
                cartCouponPath.setDcateCd(product.getDcateCd());
                cartCouponPath.setSalePrice(product.getProdSalePrice());
                cartCouponPath.setSalePriceQty(product.getSalePriceQty());
                cartCouponPath.setShipPolicyNo(productBundle.getShipPolicyNo());
                cartCouponPath.setShipFee(productBundle.getShipFee());
                cartCouponPath.setShipType(productBundle.getShipType().getCode());
                cartCouponPath.setFreeCondition(productBundle.getFreeConditionAmt());
                cartCouponPath.setBundleKind(product.getBundleKind());
                cartCouponPath.setPrepaymentYn(productBundle.isPrepayment() ? "Y" : "N");
                cartCouponPath.setDiffYn(productBundle.isDiffShipping() ? "Y" : "N");
                cartCouponPath.setDiffCount(productBundle.getDiffCount());
                cartCouponPath.setShipSalePrice(productBundle.getShipSalePrice());
                cartCouponPath.setProdType(product.getProdType());
                cartCouponPath.setTotalAmount(product.getTotalSalePrice());
                cartCouponPathList.add(cartCouponPath);
            }
        }
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("cartCouponList", cartCouponPathList);
        cartPathMapper.insertCartCouponPath(paramMap);
    }

    public void updateCartPathOptPrice(OrderSheetProductResponse response, long cartPathNo) {
        List<CartPath> cartPaths = Lists.newArrayList();
        response.getProductBundles().stream()
                .flatMap(bundle -> bundle.getProducts().stream())
                .filter(prod -> CollectionUtils.isNotEmpty(prod.getOptions()))
                .forEach(product -> getCartPath(product, cartPaths));

        if (CollectionUtils.isNotEmpty(cartPaths)) {
            cartPathMapper.updateCartPathOptPrice(cartPathNo, cartPaths);
        }
    }

    private static void getCartPath(Product product, List<CartPath> cartPaths) {
        product.getOptions().forEach(
                c -> cartPaths.add(CartPath.createWithOptPrice(product.getProdNo(), c.getOptNo(), c.getOptPrice()))
        );
    }
}
