package com.wemakeprice.order.realtime;

import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.prod.OptionSel;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.realtime.wmp.WmpPartnerStockOptionInfo;
import com.wemakeprice.escrow.common.dto.realtime.wmp.WmpPartnerStockProductInfo;
import com.wemakeprice.escrow.common.dto.realtime.wmp.WmpPartnerStock;
import com.wemakeprice.order.product.SelectedOption;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class WmpPartnerStockCreator {

    public static List<WmpPartnerStock> from(OrderRequest request) {
        return request.getPaymentOrder().getBundleList().stream()
            .flatMap(bundle -> bundle.getOrderProdList().stream())
            .map(orderProd -> create(request, orderProd))
            .collect(Collectors.toList());
    }

    @NotNull
    private static WmpPartnerStock create(OrderRequest request, OrderProd orderProd) {
        Prod prod = request.getProduct(orderProd.getProdNo());
        OptionSel optionSel = prod.getOption().getSel();
        List<WmpPartnerStockOptionInfo> optionInfoList = makeOptionInfoList(orderProd.getOrderOpt(), optionSel);

        WmpPartnerStockProductInfo productInfo = WmpPartnerStockProductInfo.builder()
            .productNo(prod.getProductNo())
            .sellerProdCode(prod.getEtc().getSellerProdCd())
            .buyQty(orderProd.getProdQty())
            .optionInfo(optionInfoList)
            .build();

        return WmpPartnerStock.create(prod.getPartnerId(), productInfo);
    }

    private static List<WmpPartnerStockOptionInfo> makeOptionInfoList(List<OrderOpt> orderOptList, OptionSel optionSel) {
        if (!optionSel.isOptUse()) {
            return Collections.emptyList();
        }

        return orderOptList.stream()
            .map(orderOpt -> {
                SelectedOption selectedOption = optionSel.getSelectedOption(orderOpt.getOptNo());

                WmpPartnerStockOptionInfo.WmpPartnerStockOptionInfoBuilder optionInfoBuilder = WmpPartnerStockOptionInfo.builder()
                    .sellerOptionCode(selectedOption.get().getSellerOptCd())
                    .buyQty(orderOpt.getOptQty())
                    .selectOptionTitle1(optionSel.getOptTitle1())
                    .selectOptionTitle2(optionSel.getOptTitle2())
                    .selectOptionTitle3(optionSel.getOptTitle3())
                    .selectOptionTitle4(optionSel.getOptTitle4())
                    .selectOptionTitle5(optionSel.getOptTitle5());

                int optSize = selectedOption.getValues().size();
                if (optSize > 0) {
                    optionInfoBuilder.optionValue1(selectedOption.getValues().get(0));
                }
                if (optSize > 1) {
                    optionInfoBuilder.optionValue2(selectedOption.getValues().get(1));
                }
                if (optSize > 2) {
                    optionInfoBuilder.optionValue3(selectedOption.getValues().get(2));
                }
                if (optSize > 3) {
                    optionInfoBuilder.optionValue4(selectedOption.getValues().get(3));
                }
                if (optSize > 4) {
                    optionInfoBuilder.optionValue5(selectedOption.getValues().get(4));
                }

                return optionInfoBuilder.build();
            })
            .collect(Collectors.toList());
    }
}
