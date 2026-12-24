package com.wemakeprice.escrow.api.controller;

import com.wemakeprice.escrow.api.service.order.realtime.RealTimeCheckVirtualService;
import com.wemakeprice.escrow.common.dto.realtime.cjoshop.CJOShopOrderInfo;
import com.wemakeprice.escrow.common.dto.realtime.cjoshop.CJOShopStockRemainInfo;
import com.wemakeprice.escrow.common.dto.realtime.gsshop.GSShopProduct;
import com.wemakeprice.escrow.common.dto.realtime.hnsmall.HnsMallStockRequest;
import com.wemakeprice.escrow.common.dto.realtime.hnsmall.HnsMallStockResponse;
import com.wemakeprice.escrow.common.dto.realtime.wmp.WmpPartnerCheckResponse;
import com.wemakeprice.escrow.common.dto.realtime.wmp.WmpPartnerPriceRequest;
import com.wemakeprice.escrow.common.dto.response.ResponseObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Profile({"!prod", "!test"})
@Api(value = "파트너사 재고/가격 체크 가상 테스트 API URL", hidden = true)
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/virtual/realTime")
@RestController
public class RealTimeCheckVirtualController {

    private final RealTimeCheckVirtualService realTimeCheckVirtualService;


    /**
     * Wmp Partner
     **/
    @ApiOperation("위메프기반 실시간 가격 체크 API 정상 - 주문 가능")
    @PostMapping("/wmpPartner/available")
    public ResponseObject<WmpPartnerCheckResponse> wmpPartnerAvailable(@RequestBody WmpPartnerPriceRequest request) {
        return realTimeCheckVirtualService.wmpPartnerAvailable(request);
    }

    @ApiOperation("위메프기반 실시간 가격 체크 API 정상 - 주문 불가")
    @PostMapping("/wmpPartner/unavailable")
    public ResponseObject<WmpPartnerCheckResponse> wmpPartnerUnavailable(@RequestBody WmpPartnerPriceRequest request) {
        return realTimeCheckVirtualService.wmpPartnerUnavailable(request);
    }

    @ApiOperation("위메프기반 실시간 가격 체크 API Error")
    @PostMapping("/wmpPartner/error")
    public ResponseObject<WmpPartnerCheckResponse> wmpPartnerError(@RequestBody WmpPartnerPriceRequest request) {
        return realTimeCheckVirtualService.wmpPartnerError(request);
    }

    @ApiOperation("위메프기반 실시간 가격 체크 API Error (timeout)")
    @PostMapping("/wmpPartner/timeout")
    public ResponseObject<WmpPartnerCheckResponse> wmpPartnerTimeout(@RequestBody WmpPartnerPriceRequest request) throws InterruptedException {
        return realTimeCheckVirtualService.wmpPartnerTimeout(request);
    }

    @ApiOperation("위메프기반 실시간 가격 체크 API Error (return null)")
    @PostMapping("/wmpPartner/null")
    public ResponseObject<WmpPartnerCheckResponse> wmpPartnerNull() {
        return new ResponseObject<>();
    }


    /**
     * GSShop
     **/
    @ApiOperation("GSShop 실시간 재고 체크 API 정상 - 주문 가능")
    @PostMapping("/gsShop/available")
    public GSShopProduct gsShopAvailable(@RequestBody GSShopProduct request) {
        return realTimeCheckVirtualService.gsShopAvailable(request);
    }

    @ApiOperation("GSShop 실시간 재고 체크 API 정상 - 주문 불가")
    @PostMapping("/gsShop/unavailable")
    public GSShopProduct gsShopUnavailable(@RequestBody GSShopProduct request) {
        return realTimeCheckVirtualService.gsShopUnavailable(request);
    }

    @ApiOperation("GSShop 실시간 재고 체크 API Error")
    @PostMapping("/gsShop/error")
    public GSShopProduct gsShopError(@RequestBody GSShopProduct request) {
        return realTimeCheckVirtualService.gsShopError(request);
    }


    /**
     * CJOShop
     **/
    @ApiOperation("CJOShop 실시간 재고 체크 API 정상 - 주문 가능")
    @PostMapping(value = "/cjoShop/available", produces = "text/html;charset=UTF-8")
    public CJOShopStockRemainInfo cjoShopAvailable(HttpServletRequest httpRequest, HttpServletResponse httpResponse, @RequestBody CJOShopOrderInfo request) {
        return realTimeCheckVirtualService.cjoShopAvailable(request);
    }

    @ApiOperation("CJOShop 실시간 재고 체크 API 정상 - 주물 불가")
    @PostMapping(value = "/cjoShop/unavailable", produces = "text/html;charset=UTF-8")
    public CJOShopStockRemainInfo cjoShopUnavailable(@RequestBody CJOShopOrderInfo request) {
        return realTimeCheckVirtualService.cjoShopUnavailable(request);
    }

    @ApiOperation("CJOShop 실시간 재고 체크 API Null")
    @PostMapping(value = "/cjoShop/null", produces = "text/html;charset=UTF-8")
    public CJOShopStockRemainInfo cjoShopNull(@RequestBody CJOShopOrderInfo request) {
        return realTimeCheckVirtualService.cjoShopNull(request);
    }


    /**
     * HnsMall
     **/
    @ApiOperation("HnsMall 실시간 재고 체크 API 정상 - 주문 가능")
    @PostMapping("/hnsMall/available")
    public HnsMallStockResponse hnsMallAvailable(@RequestBody HnsMallStockRequest request) {
        return realTimeCheckVirtualService.hnsMallAvailable(request);
    }

    @ApiOperation("HnsMall 실시간 재고 체크 API 정상 - 주문 불가")
    @PostMapping("/hnsMall/unavailable")
    public HnsMallStockResponse hnsMallUnavailable(@RequestBody HnsMallStockRequest request) {
        return realTimeCheckVirtualService.hnsMallUnavailable(request);
    }

    @ApiOperation("HnsMall 실시간 재고 체크 API Error")
    @PostMapping("/hnsMall/error")
    public HnsMallStockResponse hnsMallError(@RequestBody HnsMallStockRequest request) {
        return realTimeCheckVirtualService.hnsMallError(request);
    }
}
