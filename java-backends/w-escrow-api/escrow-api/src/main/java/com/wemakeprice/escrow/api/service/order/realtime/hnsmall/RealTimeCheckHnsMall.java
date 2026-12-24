package com.wemakeprice.escrow.api.service.order.realtime.hnsmall;

import static com.wemakeprice.order.LogMarker.REAL_TIME_STOCK_PRICE;

import com.wemakeprice.escrow.api.core.exception.RealTimeStockPriceError;
import com.wemakeprice.escrow.api.core.exception.RealTimeStockPriceException;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.api.service.order.realtime.RealTimeCheckPartnerDelegator;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.prod.OptionSel;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.realtime.PartnerStockMapping;
import com.wemakeprice.escrow.common.dto.realtime.hnsmall.HnsMallStockProdOption;
import com.wemakeprice.escrow.common.dto.realtime.hnsmall.HnsMallStockProduct;
import com.wemakeprice.escrow.common.dto.realtime.hnsmall.HnsMallStockRequest;
import com.wemakeprice.escrow.common.dto.realtime.hnsmall.HnsMallStockResponse;
import com.wemakeprice.escrow.common.dto.realtime.hnsmall.HnsMallStockResponse.HnsMallStockData;
import com.wemakeprice.order.product.SelectedOption;
import java.net.URI;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

@Slf4j
@RequiredArgsConstructor
@Service
public class RealTimeCheckHnsMall extends RealTimeCheckPartnerDelegator<HnsMallStockRequest, HnsMallStockResponse> {

    private final HnsMallApiClient hnsMallApiClient;

    @Override
    public void stockCheck(PartnerStockMapping partnerStockMapping, OrderRequest request) {

        HnsMallStockRequest hnsMallStockRequest = this.makeStockCheckRequest(request, partnerStockMapping.getPartnerId());
        log.info(REAL_TIME_STOCK_PRICE, "[판매업체 실시간 재고체크] Request Data > hnsMallProduct: {}", hnsMallStockRequest.getProductInfo());

        HnsMallStockResponse hnsMallStockResponse = this.getStockCheckResponse(partnerStockMapping, hnsMallStockRequest);
        log.info(REAL_TIME_STOCK_PRICE, "[판매업체 실시간 재고체크] Response Data > HnsMallStockResponse: [{}]", hnsMallStockResponse);

        // 응답결과 체크
        this.handleHnsMallStockResponse(hnsMallStockRequest, hnsMallStockResponse, partnerStockMapping);
    }

    @Override
    protected HnsMallStockRequest makeStockCheckRequest(OrderRequest orderRequest, String partnerId) {
        List<HnsMallStockProduct> hnsMallStockProductInfo = orderRequest.getBundleList().stream()
            .flatMap(bundle -> bundle.getOrderProdList().stream())
            .map(orderProd -> {
                Prod prod = orderRequest.getProduct(orderProd.getProdNo());
                if (prod == null || !partnerId.equals(prod.getPartnerId())) {
                    return null;
                }

                List<HnsMallStockProdOption> hnsMallStockProdOptions = this.makeHnsMallStockProdOption(prod, orderProd.getOrderOpt());

                return HnsMallStockProduct.builder()
                    .productNo(orderProd.getProdNo())
                    .sellerProdCode(prod.getEtc().getSellerProdCd())
                    .buyQty(orderProd.getProdQty())
                    .option(hnsMallStockProdOptions)
                    .build();
            })
            .filter(Objects::nonNull)
            .collect(Collectors.toList());

        return HnsMallStockRequest.create(hnsMallStockProductInfo);
    }

    @Override
    protected List<HnsMallStockRequest> makeStockCheckRequests(OrderRequest orderRequest, String partnerId) {
        return Collections.emptyList();
    }

    @Override
    protected HnsMallStockResponse callStockCheckApi(URI uri, HnsMallStockRequest request) {
        return hnsMallApiClient.stockCheck(uri, request);
    }

    private List<HnsMallStockProdOption> makeHnsMallStockProdOption(Prod product, List<OrderOpt> orderOpts) {
        OptionSel optionSel = product.getOption().getSel();
        // 옵션 없음
        if (!optionSel.isOptUse()) {
            return Collections.emptyList();
        }

        return orderOpts.stream()
            .map(orderOpt -> {
                SelectedOption selectedOption = optionSel.getSelectedOption(orderOpt.getOptNo());
                String sellerOptCd = selectedOption.get().getSellerOptCd();

                return HnsMallStockProdOption.builder()
                    .buyQty(orderOpt.getOptQty())
                    .sellerOptionCode(sellerOptCd)
                    .build();
            })
            .collect(Collectors.toList());
    }

    /*
     * 응답 결과 확인
     */
    private void handleHnsMallStockResponse(HnsMallStockRequest hnsMallStockRequest, HnsMallStockResponse hnsMallStockResponse, PartnerStockMapping partnerStockMapping) {

        // 에러응답
        if (!CollectionUtils.isEmpty(hnsMallStockResponse.getErrors())) {
            throw RealTimeStockPriceException.builder(RealTimeStockPriceError.STOCK_ERROR_RESPONSE)
                .partnerId(partnerStockMapping.getPartnerId())
                .partnerNm(partnerStockMapping.getPartnerNm())
                .request(hnsMallStockRequest.getProductInfo())
                .response(hnsMallStockResponse)
                .build();
        }

        // N개 상품 요청 시 하나의 상품이라도 재고가 존재하지 않는 경우 N
        HnsMallStockData stockData = hnsMallStockResponse.getData();
        if ("N".equals(stockData.getOrderYn())) {
            throw RealTimeStockPriceException.builder(RealTimeStockPriceError.STOCK_SHORT)
                .partnerId(partnerStockMapping.getPartnerId())
                .partnerNm(partnerStockMapping.getPartnerNm())
                .request(hnsMallStockRequest.getProductInfo())
                .response(hnsMallStockResponse)
                .build();
        }
    }
}
