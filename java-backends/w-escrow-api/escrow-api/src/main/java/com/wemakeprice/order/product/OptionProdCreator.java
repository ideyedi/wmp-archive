package com.wemakeprice.order.product;

import com.wemakeprice.escrow.common.dto.prod.OptionProd;
import com.wemakeprice.escrow.common.dto.toss.order.TossOrderProduct;
import com.wemakeprice.escrow.common.dto.toss.order.TossOrderProductOption;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class OptionProdCreator {

    public static List<OptionProd> from(List<TossOrderProduct> orderProducts) {
        return orderProducts.stream()
            .map(OptionProdCreator::from)
            .collect(Collectors.toList());
    }

    private static OptionProd from(TossOrderProduct orderProduct) {
        List<Long> optNoList = makeOptNoList(orderProduct.getSelectedOptions());

        OptionProd optionProd = new OptionProd();
        optionProd.setProdNo(Long.parseLong(orderProduct.getProductId()));
        optionProd.setOptNoList(optNoList);
        return optionProd;
    }

    private static List<Long> makeOptNoList(List<TossOrderProductOption> selectedOptions) {
        return selectedOptions.stream()
            .map(TossOrderProductOption::getOptNo)
            .collect(Collectors.toList());
    }
}
