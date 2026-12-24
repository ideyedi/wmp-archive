package com.wemakeprice.escrow.api.service.order.realtime.gsshop;

import static com.wemakeprice.order.LogMarker.REAL_TIME_STOCK_PRICE;

import com.wemakeprice.escrow.api.core.exception.RealTimeStockPriceError;
import com.wemakeprice.escrow.api.core.exception.RealTimeStockPriceException;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.api.service.order.realtime.RealTimeCheckPartnerDelegator;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.prod.OptionSel;
import com.wemakeprice.escrow.common.dto.prod.OptionSelValue;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.realtime.PartnerStockMapping;
import com.wemakeprice.escrow.common.dto.realtime.gsshop.GSShopProd;
import com.wemakeprice.escrow.common.dto.realtime.gsshop.GSShopProduct;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class RealTimeCheckGsShop extends RealTimeCheckPartnerDelegator<GSShopProduct, GSShopProduct> {

    private final GSShopApiClient gsShopApiClient;

    @Override
    public void stockCheck(PartnerStockMapping partnerStockMapping, OrderRequest orderRequest) {

        GSShopProduct gsShopStockRequest = this.makeStockCheckRequest(orderRequest, partnerStockMapping.getPartnerId());
        log.info(REAL_TIME_STOCK_PRICE, "[판매업체 실시간 재고체크] Request Data > GsShopProduct: {}", gsShopStockRequest);

        GSShopProduct gsShopStockResponse = this.getStockCheckResponse(partnerStockMapping, gsShopStockRequest);
        log.info(REAL_TIME_STOCK_PRICE, "[판매업체 실시간 재고체크] Response Data > GsShopStockResponse: [{}]", gsShopStockResponse);

        // 응답결과 체크
        this.handleGsShopStockResponse(gsShopStockResponse, gsShopStockRequest, partnerStockMapping);
    }

    @Override
    protected GSShopProduct makeStockCheckRequest(OrderRequest orderRequest, String partnerId) {
        List<GSShopProd> gsShopProds = new ArrayList<>();
        for (Bundle bundle : orderRequest.getBundleList()) {
            for (OrderProd orderProd : bundle.getOrderProdList()) {
                Prod prod = orderRequest.getProduct(orderProd.getProdNo());
                if (prod == null || !partnerId.equals(prod.getPartnerId())) {
                    continue;
                }

                for (OrderOpt orderOpt : orderProd.getOrderOpt()) {
                    GSShopProd gsShopProd = this.makeGsShopProd(prod, orderOpt);
                    gsShopProds.add(gsShopProd);
                }
            }
        }

        return GSShopProduct.create(gsShopProds);
    }

    @Override
    protected List<GSShopProduct> makeStockCheckRequests(OrderRequest orderRequest, String partnerId) {
        return Collections.emptyList();
    }

    @Override
    protected GSShopProduct callStockCheckApi(URI uri, GSShopProduct gsShopRequest) {
        return gsShopApiClient.stockCheck(uri, gsShopRequest);
    }

    private GSShopProd makeGsShopProd(Prod prod, OrderOpt orderOpt) {
        OptionSel optionSel = prod.getOption().getSel();
        OptionSelValue optionSelValue = optionSel.getSelectedOption(orderOpt.getOptNo()).get();

        return GSShopProd.builder()
            .prdNo(String.valueOf(prod.getProdNo()))
            .stockNo(String.valueOf(orderOpt.getOptNo()))
            .ordQty(String.valueOf(orderOpt.getOptQty()))
            .prdNm(prod.getBasic().getProdNm())
            .stockNm(EscrowStringUtils.NVL(optionSel.getOptTitle1()))
            .selPrc(String.valueOf(prod.getSalePrice()))
            .sellerPrdCd(prod.getEtc().getSellerProdCd())
            .sellerStockCd(optionSelValue.getSellerOptCd())
            .build();
    }

    /*
     * 응답 결과 확인
     */
    private void handleGsShopStockResponse(GSShopProduct gsShopStockResponse, GSShopProduct gsShopStockRequest, PartnerStockMapping partnerStockMapping) {
        if ("200".equals(gsShopStockResponse.getResultCode())) {
            boolean isSuccess = gsShopStockResponse.getProduct().stream()
                .allMatch(gsShopProd -> GSShopStockStatus.isSuccess(gsShopProd.getStockStat()));
            if (isSuccess) {
                return;
            }

            // 에러 응답 처리
            this.handleGsShopException(gsShopStockResponse, gsShopStockRequest, partnerStockMapping);

        } else {
            throw RealTimeStockPriceException.builder(RealTimeStockPriceError.STOCK_ERROR_RESPONSE)
                .partnerId(partnerStockMapping.getPartnerId())
                .partnerNm(partnerStockMapping.getPartnerNm())
                .request(gsShopStockRequest.getProduct())
                .response(gsShopStockResponse)
                .build();
        }
    }

    /*
     * 에러 응답 확인
     */
    private void handleGsShopException(GSShopProduct gsShopStockResponse, GSShopProduct gsShopStockRequest, PartnerStockMapping partnerStockMapping) {
        // 재고 오류인경우
        boolean isStockIssue = gsShopStockResponse.getProduct().stream()
            .anyMatch(gsShopProd -> GSShopStockStatus.isStockIssue(gsShopProd.getStockStat()));
        if (isStockIssue) {
            throw RealTimeStockPriceException.builder(RealTimeStockPriceError.STOCK_SHORT)
                .partnerId(partnerStockMapping.getPartnerId())
                .partnerNm(partnerStockMapping.getPartnerNm())
                .request(gsShopStockRequest.getProduct())
                .response(gsShopStockResponse)
                .build();
        }

        // 가격 오류인경우
        boolean isPriceIssue = gsShopStockResponse.getProduct().stream()
            .anyMatch(gsShopProd -> GSShopStockStatus.isPriceIssue(gsShopProd.getStockStat()));
        if (isPriceIssue) {
            throw RealTimeStockPriceException.builder(RealTimeStockPriceError.PRICE_DIFFERENCE)
                .partnerId(partnerStockMapping.getPartnerId())
                .partnerNm(partnerStockMapping.getPartnerNm())
                .request(gsShopStockRequest.getProduct())
                .response(gsShopStockResponse)
                .build();
        }

        // 그외 정의되지 않은 오류코드
        throw RealTimeStockPriceException.builder(RealTimeStockPriceError.STOCK_ERROR_RESPONSE)
            .partnerId(partnerStockMapping.getPartnerId())
            .partnerNm(partnerStockMapping.getPartnerNm())
            .request(gsShopStockRequest.getProduct())
            .response(gsShopStockResponse)
            .build();
    }
}
