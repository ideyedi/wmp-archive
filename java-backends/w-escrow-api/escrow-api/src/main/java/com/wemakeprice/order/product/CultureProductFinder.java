package com.wemakeprice.order.product;

import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.util.ProdAdditionUtils;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CultureProductFinder {
    public boolean hasCultureWithNormalProducts(List<Prod> products) {
        return ProdAdditionUtils.hasCultureWithNormalProducts(products);
    }

    public Prod getCultureProduct(List<Prod> products) {
        return ProdAdditionUtils.getCultureProd(products);
    }
}
