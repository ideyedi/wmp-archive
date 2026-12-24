package com.wemakeprice.escrow.api.service.mart;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.order.OrderableItem;
import com.wemakeprice.order.product.Products;

import java.util.List;

/**
 * Created by we on 2017- 2- 14.
 */
public interface MartProdValidationService {
    void validateForCartAndPurchase(Prod prod, User user);
    void validateForOrder(OrderRequest orderRequest);
    void validateZipCodeBranchMapping(String zipcode, String branchId);

    <T extends OrderableItem> void invalidStock(Products products, List<T> items, String branchId) throws CartValidationException;
}
