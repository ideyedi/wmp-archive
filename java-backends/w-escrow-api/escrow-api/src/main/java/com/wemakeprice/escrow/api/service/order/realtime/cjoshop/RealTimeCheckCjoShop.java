package com.wemakeprice.escrow.api.service.order.realtime.cjoshop;

import static com.wemakeprice.order.LogMarker.REAL_TIME_STOCK_PRICE;

import com.wemakeprice.escrow.api.core.exception.RealTimeStockPriceError;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.api.service.order.realtime.RealTimeCheckPartnerDelegator;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.prod.OptionSel;
import com.wemakeprice.escrow.common.dto.prod.OptionSelValue;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.realtime.PartnerStockMapping;
import com.wemakeprice.escrow.common.dto.realtime.cjoshop.CJOShopOderInfoOptionInfo;
import com.wemakeprice.escrow.common.dto.realtime.cjoshop.CJOShopOrderInfo;
import com.wemakeprice.escrow.common.dto.realtime.cjoshop.CJOShopOrderInfoProduct;
import com.wemakeprice.escrow.common.dto.realtime.cjoshop.CJOShopStockRemainInfo;
import com.wemakeprice.escrow.common.dto.realtime.cjoshop.CJOShopStockRemainInfoOptionInfo;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class RealTimeCheckCjoShop extends RealTimeCheckPartnerDelegator<CJOShopOrderInfo, CJOShopStockRemainInfo> {

    private final CJOShopApiClient cjoShopApiClient;

    @Override
    public void stockCheck(PartnerStockMapping partnerStockMapping, OrderRequest orderRequest) {

        List<CJOShopOrderInfo> cjoShopOrderInfos = this.makeStockCheckRequests(orderRequest, partnerStockMapping.getPartnerId());
        log.info(REAL_TIME_STOCK_PRICE, "[판매업체 실시간 재고체크] Request Data > cjoShopProduct: {}", cjoShopOrderInfos);

        for (CJOShopOrderInfo cjoShopOrderInfo : cjoShopOrderInfos) {
            try {
                CJOShopStockRemainInfo cjoShopStockResponse = this.getStockCheckResponse(partnerStockMapping, cjoShopOrderInfo);
                log.info(REAL_TIME_STOCK_PRICE, "[판매업체 실시간 재고체크] Response Data > CjoShopStockResponse: [{}]", cjoShopStockResponse);

                // 응답결과 체크
                this.handleCjoStockResponse(cjoShopOrderInfo, cjoShopStockResponse, partnerStockMapping);
            }
            // CJ 요청에 따라 통신 오류가 발생하는 경우 재고 처리 정상으로 통과
            catch (Exception e) {
                log.warn(REAL_TIME_STOCK_PRICE, "[판매업체 실시간 재고체크] Request Data > cjoShopOrderInfo: [{}] , 오류내역 : [{}]", cjoShopOrderInfo, e.getMessage(), e);
            }
        }
    }

    @Override
    protected CJOShopOrderInfo makeStockCheckRequest(OrderRequest orderRequest, String partnerId) {
        return null;
    }

    @Override
    protected List<CJOShopOrderInfo> makeStockCheckRequests(OrderRequest orderRequest, String partnerId) {

        return orderRequest.getBundleList().stream()
            .flatMap(bundle -> bundle.getOrderProdList().stream())
            .map(orderProd -> {
                Prod prod = orderRequest.getProduct(orderProd.getProdNo());
                if (prod == null || !partnerId.equals(prod.getPartnerId())) {
                    return null;
                }

                CJOShopOrderInfoProduct cjoShopOrderInfoProduct = this.createCjoOrderInfoProduct(prod, orderProd);
                List<CJOShopOderInfoOptionInfo> cjoShopOderInfoOptionInfos = this.createCjoOderInfoOptionInfoList(prod, orderProd);

                return CJOShopOrderInfo.builder()
                    .cjoShopOrderInfoProduct(cjoShopOrderInfoProduct)
                    .cjoShopOderInfoOptionInfo(cjoShopOderInfoOptionInfos)
                    .partnerId(prod.getPartnerId())
                    .build();
            })
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
    }

    @Override
    protected CJOShopStockRemainInfo callStockCheckApi(URI uri, CJOShopOrderInfo request) {
        return cjoShopApiClient.stockCheck(uri, request);
    }

    private CJOShopOrderInfoProduct createCjoOrderInfoProduct(Prod prod, OrderProd orderProd) {
        return CJOShopOrderInfoProduct.builder()
            .no(prod.getEtc().getSellerProdCd())
            .gdNo(String.valueOf(prod.getSalePrice()))
            .orderQty(String.valueOf(orderProd.getProdQty()))
            .price(String.valueOf(prod.getProdNo()))
            .build();
    }

    private List<CJOShopOderInfoOptionInfo> createCjoOderInfoOptionInfoList(Prod prod, OrderProd orderProd) {
        return orderProd.getOrderOpt().stream()
            .map(orderOpt -> {
                OptionSel optionSel = prod.getOption().getSel();
                OptionSelValue optionSelValue = optionSel.getSelectedOption(orderOpt.getOptNo()).get();

                return CJOShopOderInfoOptionInfo.builder()
                    .name(optionSel.getOptTitle1())
                    .value(optionSelValue.getOptVal())
                    .price(String.valueOf(optionSelValue.getOptSalePrice()))
                    .qty(String.valueOf(orderOpt.getOptQty()))
                    .stockNo(optionSelValue.getSellerOptCd())
                    .build();
            })
            .collect(Collectors.toList());
    }

    /*
     * 응답 결과 확인
     */
    private void handleCjoStockResponse(CJOShopOrderInfo cjoShopOrderInfo, CJOShopStockRemainInfo cjoShopStockResponse, PartnerStockMapping partnerStockMapping) {

        Map<String, CJOShopStockRemainInfoOptionInfo> cjoShopStockRemainInfoOptionInfoMap = cjoShopStockResponse.getCjoShopStockRemainInfoOptionInfo().stream()
            .collect(Collectors.toMap(CJOShopStockRemainInfoOptionInfo::getStockNo, Function.identity()));

        for (CJOShopOderInfoOptionInfo cjoShopOrderOptionInfo : cjoShopOrderInfo.getCjoShopOderInfoOptionInfo()) {
            CJOShopStockRemainInfoOptionInfo matched = cjoShopStockRemainInfoOptionInfoMap.get(cjoShopOrderOptionInfo.getStockNo());
            if ("N".equals(matched.getRemainYn())) {
                log.info(REAL_TIME_STOCK_PRICE, "{} > 파트너명=[{}], 파트너Id=[{}], 상품정보=[{}], 응답정보=[{}]"
                    , RealTimeStockPriceError.STOCK_SHORT.getLogMessage(), partnerStockMapping.getPartnerNm(), partnerStockMapping.getPartnerId(), cjoShopOrderOptionInfo, matched);
            }
        }
    }
}
