package com.wemakeprice.order.realtime;

import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.prod.OptionSel;
import com.wemakeprice.escrow.common.dto.prod.OptionSelValue;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.realtime.wmp.WmpPartnerPriceOptionInfo;
import com.wemakeprice.escrow.common.dto.realtime.wmp.WmpPartnerProductPriceInfo;
import com.wemakeprice.escrow.common.dto.realtime.wmp.WmpPartnerPrice;
import com.wemakeprice.order.product.Products;
import com.wemakeprice.order.product.SelectedOption;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class WmpPartnerPriceCreator {

    public static List<WmpPartnerPrice> from(PaymentOrder paymentOrder, Products products) {

        return paymentOrder.getBundleList().stream()
            .flatMap(bundle -> bundle.getOrderProdList().stream())
            .map(orderProd -> {
                Prod prod = products.get(orderProd.getProdNo());
                // todo - [OC-1367]
//                OptionSel optionSel = prod.getOption().getSel();
//                List<WmpPartnerPriceOptionInfo> optionInfoList = makeOptionInfoList(orderProd.getOrderOpt(), optionSel);

                WmpPartnerProductPriceInfo productPriceInfo = WmpPartnerProductPriceInfo.builder()
                    .productNo(prod.getBasic().getProdNo())
                    .sellerProdCode(prod.getEtc().getSellerProdCd())
                    .prodPrice(prod.getSalePrice())
                    // todo - [OC-1367]
//                    .optionInfo(optionInfoList)
                    .build();

                return WmpPartnerPrice.create(prod.getBasic().getPartnerId(), productPriceInfo);
            })
            .collect(Collectors.toList());
    }

    private static List<WmpPartnerPriceOptionInfo> makeOptionInfoList(List<OrderOpt> orderOptList, OptionSel optionSel) {
        if (!optionSel.isOptUse()) {
            return Collections.emptyList();
        }

        return orderOptList.stream()
            .map(orderOpt -> {
                SelectedOption selectedOption = optionSel.getSelectedOption(orderOpt.getOptNo());
                OptionSelValue optionSelValue = selectedOption.get();

                return WmpPartnerPriceOptionInfo.builder()
                    .optNo(orderOpt.getOptNo())
                    .sellerOptionCode(optionSelValue.getSellerOptCd())
                    .optPrice(optionSelValue.getOptPrice())
                    .optSalePrice(optionSelValue.getOptSalePrice())
                    .build();

            })
            .collect(Collectors.toList());
    }
}
