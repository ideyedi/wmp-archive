package com.wemakeprice.escrow.api.service.order.realtime;

import com.wemakeprice.escrow.api.service.order.realtime.gsshop.GSShopStockStatus;
import com.wemakeprice.escrow.common.dto.realtime.cjoshop.CJOShopOrderInfo;
import com.wemakeprice.escrow.common.dto.realtime.cjoshop.CJOShopStockRemainInfo;
import com.wemakeprice.escrow.common.dto.realtime.cjoshop.CJOShopStockRemainInfoOptionInfo;
import com.wemakeprice.escrow.common.dto.realtime.gsshop.GSShopProduct;
import com.wemakeprice.escrow.common.dto.realtime.hnsmall.HnsMallStockRequest;
import com.wemakeprice.escrow.common.dto.realtime.hnsmall.HnsMallStockResponse;
import com.wemakeprice.escrow.common.dto.realtime.hnsmall.HnsMallStockResponse.HnsMallStockData;
import com.wemakeprice.escrow.common.dto.realtime.hnsmall.HnsMallStockResponse.HnsMallStockError;
import com.wemakeprice.escrow.common.dto.realtime.wmp.WmpPartnerCheckResponse;
import com.wemakeprice.escrow.common.dto.realtime.wmp.WmpPartnerPriceRequest;
import com.wemakeprice.escrow.common.dto.response.ResponseError;
import com.wemakeprice.escrow.common.dto.response.ResponseObject;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Profile({"!prod", "!test"})
@Slf4j
@RequiredArgsConstructor
@Service
public class RealTimeCheckVirtualService {

    @Value("${spring.profiles.active}")
    private String profilesActive;

    /**
     * Wmp Partner
     **/
    public ResponseObject<WmpPartnerCheckResponse> wmpPartnerAvailable(WmpPartnerPriceRequest request) {
        if ("prod".equals(profilesActive)) {
            return null;
        }

        WmpPartnerCheckResponse data = WmpPartnerCheckResponse.create(request.getPartnerId(), "Y");
        return ResponseObject.successBody(data);
    }

    public ResponseObject<WmpPartnerCheckResponse> wmpPartnerUnavailable(WmpPartnerPriceRequest request) {
        WmpPartnerCheckResponse data = WmpPartnerCheckResponse.create(request.getPartnerId(), "N");
        return ResponseObject.successBody(data);
    }

    public ResponseObject<WmpPartnerCheckResponse> wmpPartnerError(WmpPartnerPriceRequest request) {
        ResponseError error = ResponseError.builder()
            .status(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR))
            .title("실시간 가격 체크 서버 오류")
            .detail("실시간 가격 체크 API 서버 오류가 발생했습니다.")
            .build();

        return ResponseObject.errorBody(Collections.singletonList(error));
    }

    public ResponseObject<WmpPartnerCheckResponse> wmpPartnerTimeout(WmpPartnerPriceRequest request) throws InterruptedException {
        WmpPartnerCheckResponse data = WmpPartnerCheckResponse.create(request.getPartnerId(), "Y");
        ResponseObject<WmpPartnerCheckResponse> response = ResponseObject.successBody(data);

        Thread.sleep(12000);

        return response;
    }


    /**
     * GSShop
     **/
    public GSShopProduct gsShopAvailable(GSShopProduct request) {
        request.setResultCode("200");
        request.getProduct()
            .forEach(gsShopProd -> gsShopProd.setStockStat(GSShopStockStatus.SUCCESS.getCode()));
        return request;
    }

    public GSShopProduct gsShopUnavailable(GSShopProduct request) {
        request.setResultCode("200");
        request.getProduct()
            .forEach(gsShopProd -> gsShopProd.setStockStat(GSShopStockStatus.PRICE_DIFFERENT.getCode()));

        return request;
    }

    public GSShopProduct gsShopError(GSShopProduct request) {
        request.setResultCode("500");
        request.setResultMessage("실시간 가격 체크 서버 오류");
        return request;
    }


    /**
     * CJOShop
     **/
    public CJOShopStockRemainInfo cjoShopAvailable(CJOShopOrderInfo request) {

        List<CJOShopStockRemainInfoOptionInfo> options = request.getCjoShopOderInfoOptionInfo().stream()
            .map(requestOption -> {
                CJOShopStockRemainInfoOptionInfo option = new CJOShopStockRemainInfoOptionInfo();
                option.setRemainYn("Y");
                option.setStockNo(requestOption.getStockNo());

                return option;
            })
            .collect(Collectors.toList());

        CJOShopStockRemainInfo response = new CJOShopStockRemainInfo();
        response.setCjoShopStockRemainInfoOptionInfo(options);

        return response;
    }

    public CJOShopStockRemainInfo cjoShopUnavailable(CJOShopOrderInfo request) {
        List<CJOShopStockRemainInfoOptionInfo> options = request.getCjoShopOderInfoOptionInfo().stream()
            .map(requestOption -> {
                CJOShopStockRemainInfoOptionInfo option = new CJOShopStockRemainInfoOptionInfo();
                option.setRemainYn("N");
                option.setStockNo(requestOption.getStockNo());

                return option;
            })
            .collect(Collectors.toList());

        CJOShopStockRemainInfo response = new CJOShopStockRemainInfo();
        response.setCjoShopStockRemainInfoOptionInfo(options);

        return response;
    }

    public CJOShopStockRemainInfo cjoShopNull(CJOShopOrderInfo request) {
        CJOShopStockRemainInfo response = new CJOShopStockRemainInfo();
        response.setCjoShopStockRemainInfoOptionInfo(Collections.emptyList());

        return response;
    }


    /**
     * HnsMall
     **/
    public HnsMallStockResponse hnsMallAvailable(HnsMallStockRequest request) {
        HnsMallStockData stockData = new HnsMallStockData();
        stockData.setPartnerId(request.getPartnerId());
        stockData.setOrderYn("Y");

        HnsMallStockResponse response = new HnsMallStockResponse();
        response.setData(stockData);

        return response;
    }

    public HnsMallStockResponse hnsMallUnavailable(HnsMallStockRequest request) {
        HnsMallStockData stockData = new HnsMallStockData();
        stockData.setPartnerId(request.getPartnerId());
        stockData.setOrderYn("N");

        HnsMallStockResponse response = new HnsMallStockResponse();
        response.setData(stockData);

        return response;
    }

    public HnsMallStockResponse hnsMallError(HnsMallStockRequest request) {
        HnsMallStockError error = new HnsMallStockError();
        error.setStatus("500");
        error.setTitle("실시간 가격 체크 서버 오류");
        error.setDetail("실시간 가격 체크 API 서버 오류가 발생했습니다.");

        HnsMallStockResponse response = new HnsMallStockResponse();
        response.setErrors(Collections.singletonList(error));

        return response;
    }
}
