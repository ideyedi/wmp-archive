package com.wemakeprice.order.api.v1.ordersheet.product;

import com.wemakeprice.escrow.api.service.cart.CartSortService;
import com.wemakeprice.escrow.api.service.cart.CartProductSortCollection;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartRequest;
import com.wemakeprice.escrow.common.dto.cart.SearchType;
import com.wemakeprice.escrow.common.dto.order.PurchaseProdType;
import com.wemakeprice.mart.adaptor.RemoteMartType;
import com.wemakeprice.mart.adaptor.internal.v1.BranchDto;
import com.wemakeprice.mart.adaptor.internal.v1.MartAdaptor;
import com.wemakeprice.order.adaptor.v1.ordersheet.product.OrderSheetProductRequest;
import com.wemakeprice.order.adaptor.v1.ordersheet.product.OrderSheetProductResponse;
import com.wemakeprice.order.cart.bundle.BundleResult;
import com.wemakeprice.order.cart.bundle.CartBundleService;
import com.wemakeprice.order.product.PurchaseProdTypeCreator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * - 상품정보
 * - 즉시할인
 */
@Service
@RequiredArgsConstructor
public class OrderSheetProductFinder {
    private final CartSortService cartSortService;
    private final CartBundleService cartBundleService;
    private final OrderSheetCartPathFinder orderSheetCartPathFinder;
    private final OrderSheetCartProductValidator orderSheetCartProductValidator;
    private final MartAdaptor martAdaptor;
    private final PurchaseProdTypeCreator purchaseProdTypeCreator;
    private final ServiceTermsConverter serviceTermsConverter;
    private final OrderSheetCartPathValidator cartPathValidator;
    private final OrderSheetCartSeedValidator cartSeedValidator;
    private final GlobalPartnerConverter globalPartnerConverter;

    public OrderSheetProductResponse find(OrderSheetProductRequest request) throws Exception {
        OrderSheetProductResponse response = new OrderSheetProductResponse();

        long mid = request.getMid();
        String sessionId = request.getSessionId();
        long cartNo = request.getCartNo();

        cartPathValidator.validate(mid, request.getCartPathNo());
        cartSeedValidator.validate(mid, sessionId, cartNo);

        List<Cart> cartList = orderSheetCartPathFinder.getCartPathList(mid, sessionId, request.getCartPathNo(), cartNo);
        CartProductSortCollection cartProductSortCollection = cartSortService.getCartProductSortCollection(CartRequest.create(mid, 0L, request.getUserAgentType().name(), "Y", SearchType.CART), cartList, request.isAdult());
        List<Cart> carts = cartProductSortCollection.getCarts();
        BundleResult bundleResult = cartBundleService.toBundle(carts);
        PurchaseProdType purchaseProdType = purchaseProdTypeCreator.create(cartProductSortCollection.getProducts());

        response.setCartNo(cartNo);
        response.setPurchaseProdType(PurchaseProdTypeConverter.toAdaptorDto(purchaseProdType));
        response.setCartListLength(bundleResult.getTotalItemCount());
        response.setProductBundles(ProductBundleConverter.from(bundleResult.getBundles()));
        response.setTotalPrice(bundleResult.getSumTotalPrice());
        response.setTotalShipPrice(bundleResult.getSumShipTotalPrice());
        response.setConsentNoticeTypes(cartProductSortCollection.getConsentNoticeType());

        String branchId = cartProductSortCollection.getBranchId();
        if (purchaseProdType.isContainMartProd() && branchId != null) {
            BranchDto branchDto = martAdaptor.getBranchById(RemoteMartType.GS_FRESH, branchId);
            Optional.ofNullable(branchDto)
                    .ifPresent(branch -> {
                        response.setBranchId(branch.getBranchId());
                        response.setBranchType(branch.getType());
                        response.setBranchGroupName(branch.getBranchGroupName());
                        response.setBranchName(branch.getName());
                    });
        }

        response.setServiceTermsList(serviceTermsConverter.convert(cartProductSortCollection.getRtnConditionList()));
        response.setConditionsStr(cartProductSortCollection.getConditionStr());
        response.setGlobalPartnerList(globalPartnerConverter.convert(cartProductSortCollection.getGlobalPartnerList()));
        response.setDeliveryAvailableDateList(cartBundleService.getDeliveryAvailableDates(bundleResult.getBundles()));

        /** 주문서 구매하기 Validation **/
        OrderSheetCartProduct orderSheetCartProduct = OrderSheetCartProduct.builder()
                .mid(mid)
                .cartNo(cartNo)
                .prodList(cartProductSortCollection.getProducts())
                .orderReferrerPage(request.getOrderReferrerPage())
                .rtnCartList(bundleResult.getBundles())
                .purchaseProdType(purchaseProdType)
                .rtnProdOptionList(carts)
                .isAdult(request.isAdult())
                .businessMember(request.isBusinessMember())
                .userClassifyType(request.getUserClassifyType())
                .userType(request.getUserType())
                .baseShipAddr1(request.getBaseShipAddr1())
                .baseShipRoadNmAddr1(request.getBaseShipRoadNmAddr1())
                .baseShipZipcode(request.getBaseShipZipcode())
                .build();
        orderSheetCartProductValidator.validate(orderSheetCartProduct);

        return response;
    }
}
