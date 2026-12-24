package com.wemakeprice.escrow.api.service.order.realtime;

import static com.wemakeprice.order.LogMarker.REAL_TIME_STOCK_PRICE;

import com.wemakeprice.escrow.api.core.exception.RealTimeStockPriceError;
import com.wemakeprice.escrow.api.core.exception.RealTimeStockPriceException;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.api.service.slave.order.OrderPartnerRealTimeSlaveService;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.realtime.PartnerStockMapping;
import com.wemakeprice.escrow.common.dto.realtime.wmp.WmpPartnerCheckResponse;
import com.wemakeprice.escrow.common.dto.realtime.wmp.WmpPartnerPrice;
import com.wemakeprice.escrow.common.dto.realtime.wmp.WmpPartnerPriceRequest;
import com.wemakeprice.escrow.common.dto.realtime.wmp.WmpPartnerProductPriceInfo;
import com.wemakeprice.escrow.common.dto.realtime.wmp.WmpPartnerStock;
import com.wemakeprice.escrow.common.dto.realtime.wmp.WmpPartnerStockProductInfo;
import com.wemakeprice.escrow.common.dto.realtime.wmp.WmpPartnerStockRequest;
import com.wemakeprice.order.realtime.WmpPartnerStockCreator;
import feign.RetryableException;
import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

@Slf4j
@RequiredArgsConstructor
@Service
public class RealTimeCheckServiceWmp implements RealTimeCheckService {

    // [ESCROW-936] 실시간 재고/가격체크 Timeout 발생해도 주문이 흐르도록 할 예외 판매업체 (junga1:플랫폼기획팀 테스트업체)
    private static final List<String> API_TIMEOUT_IGNORE_PARTNERS = Arrays.asList("hmall01", "hdepart01", "hhome01", "junga1");

    private final OrderPartnerRealTimeSlaveService orderPartnerRealTimeSlaveService;
    private final WmpPartnerApiClient wmpPartnerApiClient;

    /**
     * 위메프 기반 실시간 재고/가격 체크
     */
    @Override
    public void check(OrderRequest request, List<String> partnerIds) throws Exception {
        // 파트너 아이디로 실시간 재고체크 여부와 URL 조회
        List<PartnerStockMapping> partnerStockMappingList = orderPartnerRealTimeSlaveService.selectOrderRealTimeMappingUrl(partnerIds);
        if (CollectionUtils.isEmpty(partnerStockMappingList)) {
            return;
        }

        List<WmpPartnerStock> wmpPartnerStockList = WmpPartnerStockCreator.from(request);
        for (PartnerStockMapping partnerStockMapping : partnerStockMappingList) {
            // 실시간 재고 체크
            this.realTimeStockCheck(request.getPaymentOrder(), partnerStockMapping, wmpPartnerStockList);
            // 실시간 가격 체크
            this.realTimePriceCheck(request.getPaymentOrder(), partnerStockMapping, request.getWmpPartnerPriceList());
        }
    }

    /**
     * 실시간 재고체크 (실시간 재고 체크 사용여부 Y 인 경우)
     */
    private void realTimeStockCheck(PaymentOrder paymentOrder, PartnerStockMapping partnerStockMapping, List<WmpPartnerStock> wmpPartnerStockList) {
        if (!partnerStockMapping.isRealTimeStockCheckAvailable()) {
            return;
        }

        String partnerId = partnerStockMapping.getPartnerId();
        String partnerNm = partnerStockMapping.getPartnerNm();

        WmpPartnerStockRequest request = this.makeRealTimeStockRequest(partnerId, wmpPartnerStockList);
        log.info(REAL_TIME_STOCK_PRICE, "[판매업체 실시간 재고체크] Request Uri=[{}], Data=[{}]", partnerStockMapping.getPriceMappingUrl(), request);

        try {
            URI uri = URI.create(partnerStockMapping.getPartnerMappingUrl());
            WmpPartnerCheckResponse response = wmpPartnerApiClient.stockCheck(uri, request).getData();
            log.info(REAL_TIME_STOCK_PRICE, "[판매업체 실시간 재고체크] Response Data=[{}]", response);

            // 재고 부족
            if (response == null || this.isUnavailableOrder(partnerId, response)) {
                throw RealTimeStockPriceException.builder(RealTimeStockPriceError.STOCK_SHORT)
                    .partnerId(partnerId)
                    .partnerNm(partnerNm)
                    .request(request.getProductInfo())
                    .response(response)
                    .build();
            }

        } catch (RealTimeStockPriceException e) {
            paymentOrder.getCartPathSeed().setPartnerId(partnerId);
            throw e;

        } catch (RetryableException e) {
            if (this.isIgnoreApiTimeout(partnerId)) {
                log.info("[판매업체 실시간 재고체크] 타임아웃 오류 제외 > 파트너명=[{}], 파트너Id=[{}]", partnerNm, partnerId);
                return;
            }

            paymentOrder.getCartPathSeed().setPartnerId(partnerId);
            throw RealTimeStockPriceException.builder(RealTimeStockPriceError.STOCK_TIMEOUT)
                .partnerId(partnerId)
                .partnerNm(partnerNm)
                .request(request.getProductInfo())
                .build();

        } catch (Exception e) {
            paymentOrder.getCartPathSeed().setPartnerId(partnerId);
            throw RealTimeStockPriceException.builder(RealTimeStockPriceError.STOCK_INTERNAL_ERROR)
                .partnerId(partnerId)
                .partnerNm(partnerNm)
                .request(request.getProductInfo())
                .cause(e)
                .build();
        }
    }

    /**
     * 실시간 가격체크 (실시간 가격 체크 사용여부 Y 인 경우)
     */
    private void realTimePriceCheck(PaymentOrder paymentOrder, PartnerStockMapping partnerStockMapping, List<WmpPartnerPrice> wmpPartnerPriceList) {
        if (!partnerStockMapping.isRealTimePriceCheckAvailable()) {
            return;
        }

        String partnerId = partnerStockMapping.getPartnerId();
        String partnerNm = partnerStockMapping.getPartnerNm();

        WmpPartnerPriceRequest request = this.makeRealTimePriceRequest(partnerId, wmpPartnerPriceList);
        log.info(REAL_TIME_STOCK_PRICE, "[판매업체 실시간 가격체크] Request Uri=[{}], Data=[{}]", partnerStockMapping.getPriceMappingUrl(), request);

        try {
            URI uri = URI.create(partnerStockMapping.getPriceMappingUrl());
            WmpPartnerCheckResponse response = wmpPartnerApiClient.priceCheck(uri, request).getData();
            log.info(REAL_TIME_STOCK_PRICE, "[판매업체 실시간 가격체크] Response Data=[{}]", response);

            // 가격 오류
            if (response == null|| this.isUnavailableOrder(partnerId, response)) {
                throw RealTimeStockPriceException.builder(RealTimeStockPriceError.PRICE_DIFFERENCE)
                    .partnerId(partnerId)
                    .partnerNm(partnerNm)
                    .request(request.getProductPriceInfoList())
                    .response(response)
                    .build();
            }

        } catch (RealTimeStockPriceException e) {
            paymentOrder.getCartPathSeed().setPartnerId("P_" + partnerId); // 실시간 재고체크 파트너사와 구별 위해 "P_" 추가
            throw e;

        } catch (RetryableException e) {
            if (this.isIgnoreApiTimeout(partnerId)) {
                log.info(REAL_TIME_STOCK_PRICE, "[판매업체 실시간 가격체크] 타임아웃 오류 제외 > 파트너명=[{}], 파트너Id=[{}]", partnerNm, partnerId);
                return;
            }

            paymentOrder.getCartPathSeed().setPartnerId("P_" + partnerId); // 실시간 재고체크 파트너사와 구별 위해 "P_" 추가
            throw RealTimeStockPriceException.builder(RealTimeStockPriceError.PRICE_TIMEOUT)
                .partnerId(partnerId)
                .partnerNm(partnerNm)
                .request(request.getProductPriceInfoList())
                .build();

        } catch (Exception e) {
            paymentOrder.getCartPathSeed().setPartnerId("P_" + partnerId); // 실시간 재고체크 파트너사와 구별 위해 "P_" 추가
            throw RealTimeStockPriceException.builder(RealTimeStockPriceError.PRICE_INTERNAL_ERROR)
                .partnerId(partnerId)
                .partnerNm(partnerNm)
                .request(request.getProductPriceInfoList())
                .cause(e)
                .build();
        }
    }

    /**
     * 실시간 재고체크 요청 객체 생성
     */
    private WmpPartnerStockRequest makeRealTimeStockRequest(String partnerId, List<WmpPartnerStock> wmpPartnerStockList) {
        List<WmpPartnerStockProductInfo> productInfoList = wmpPartnerStockList.stream()
            .filter(r -> partnerId.equals(r.getPartnerId()))
            .map(WmpPartnerStock::getProductInfo)
            .collect(Collectors.toList());

        return WmpPartnerStockRequest.create(partnerId, productInfoList);
    }

    /**
     * 실시간 가격체크 요청 객체 생성
     */
    private WmpPartnerPriceRequest makeRealTimePriceRequest(String partnerId, List<WmpPartnerPrice> wmpPartnerPriceList) {
        List<WmpPartnerProductPriceInfo> productPriceInfoList = wmpPartnerPriceList.stream()
            .filter(r -> partnerId.equals(r.getPartnerId()))
            .map(WmpPartnerPrice::getProductPriceInfo)
            .collect(Collectors.toList());

        return WmpPartnerPriceRequest.create(partnerId, productPriceInfoList);
    }

    /**
     * 주문 가능 여부
     * orderYn [Y : 정상 주문생성 , N : 없음 (Exception)]
     */
    private boolean isUnavailableOrder(String partnerId, WmpPartnerCheckResponse data) {
        return partnerId.equals(data.getPartnerId()) && "N".equals(data.getOrderYn());
    }

    /**
     * [ESCROW-936] 현대홈쇼핑 판매업체 3개에 대해서는 주문이 흐르도록 예외처리
     */
    private boolean isIgnoreApiTimeout(String partnerId) {
        return API_TIMEOUT_IGNORE_PARTNERS.contains(partnerId);
    }
}
