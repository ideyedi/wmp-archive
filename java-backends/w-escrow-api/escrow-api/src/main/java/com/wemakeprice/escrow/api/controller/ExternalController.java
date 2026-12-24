package com.wemakeprice.escrow.api.controller;

import com.wemakeprice.escrow.api.service.cart.CartSaveService;
import com.wemakeprice.escrow.api.service.claim.ClaimService;
import com.wemakeprice.escrow.api.service.external.ExternalService;
import com.wemakeprice.escrow.api.service.stock.item.StockItemService;
import com.wemakeprice.escrow.common.dto.admin.CashReceiptGetDto;
import com.wemakeprice.escrow.common.dto.admin.PaymentMethod;
import com.wemakeprice.escrow.common.dto.cart.CartCount;
import com.wemakeprice.escrow.common.dto.cart.CartSaveMerge;
import com.wemakeprice.escrow.common.dto.cart.CartSaveResponse;
import com.wemakeprice.escrow.common.dto.category.GroupCategoryPcMainAllListCacheListDto;
import com.wemakeprice.escrow.common.dto.claim.ClaimOrderCancelParam;
import com.wemakeprice.escrow.common.dto.claim.ClaimOrderCancelResponse;
import com.wemakeprice.escrow.common.dto.external.BusinessDayParam;
import com.wemakeprice.escrow.common.dto.external.ProdQuestionOrderInfo;
import com.wemakeprice.escrow.common.dto.order.ConfirmingDeposit;
import com.wemakeprice.escrow.common.dto.user.MyPageInformation;
import com.wemakeprice.green.web.client.ResourceConverter;
import com.wemakeprice.green.web.client.header.CartHeader;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import com.wemakeprice.green.web.client.model.ResponseObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

/**
 * 외부에 제공하는 컨트롤러
 */
@Api(tags = "외부제공 API(운영 API CUD 테스트 금지)(X)")
@Slf4j
@RequiredArgsConstructor
@RestController
public class ExternalController {

    private final ExternalService externalService;
    private final CartSaveService cartSaveService;
    private final ClaimService claimService;
    private final StockItemService stockItemService;

    @ApiOperation(value = "상품Q&A-주문정보조회")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = ProdQuestionOrderInfo.class)
    })
    @GetMapping(value = "/order/selectProdQuestionOrderInfo", params = {"mid", "prodNo"})
    public ResponseObject<List<ProdQuestionOrderInfo>> selectProdQuestionOrderInfo(@RequestParam("mid") long mid, @RequestParam("prodNo") long prodNo) {
        return ResourceConverter.toResponseObject(externalService.selectProdQuestionOrderInfo(mid, prodNo));
    }

    /**
     * 회원로그인시 / 비회원에 대한 장바구니번호,sessionId,장바구니 수량을 조회한다.
     * 주문완료시 장바구니 수량조회를 위해서도 사용
     */
    @ApiOperation(value = "고객-장바구니(번호,sessionId,갯수) 조회")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = CartSaveResponse.class)
    })
    @GetMapping(value = "/cart/selectCartCookieInfo", params = {"mid", "sessionId"})
    public ResponseObject<CartSaveResponse> selectCartCookieInfo(
            @ApiParam(value = "회원일련번호") @RequestParam(value = "mid") long mid
            , @ApiParam(value = "장바구니용 SessionId(Unique Key)") @RequestParam(value = "sessionId") String sessionId) {
        return ResourceConverter.toResponseObject(externalService.selectCartCookieInfo(mid, sessionId));
    }

    /**
     * 장바구니 수량 정보를 조회한다.
     */
    @ApiOperation(value = "고객-장바구니 정보조회")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = CartCount.class)
    })
    @GetMapping(value = "/cart/count")
    public ResponseObject<CartCount> cartCount(
            @ApiParam(value = "로그인 유저의 mid") @RequestParam(value = "mid", defaultValue = "0") long mid
            , @ApiParam(value = "sessionId(Unique Key)") @RequestParam(value = "sessionId") String sessionId) {
        return ResourceConverter.toResponseObject(externalService.getCartCount(mid, sessionId));
    }

    /**
     * 회원/비회원 장바구니 상품 Merge
     */
    @ApiOperation(value = "장바구니-장바구니Merge(X)")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = CartSaveResponse.class)
    })
    @PostMapping(value = "/cart/saveCartMerge")
    public ResponseObject<CartSaveResponse> saveCartMerge(
            @ApiParam(value = "user agent type", defaultValue = "PC") @RequestHeader(value = WmpHeaderKey.USER_AGENT_TYPE, required = false) String agentType
            , @RequestBody CartSaveMerge cartSaveMerge) {
        return ResourceConverter.toResponseObject(cartSaveService.saveCartMergeNew(cartSaveMerge, agentType));
    }

    /**
     * 파트너 > 주문/클레임관리 > 입금확인중
     * 입금확인전 리스트 조회
     */
    @ApiOperation(value = "파트너>주문/클레임관리>입금확인중 : 입금확인전 목록 조회")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = ConfirmingDeposit.class)
    })
    @GetMapping(value = "/order/selectOrderReceviedYn", params = {"partnerId"})
    public ResponseObject<List<ConfirmingDeposit>> selectOrderReceviedYn(
            @ApiParam(value = "파트너ID") @RequestParam(value = "partnerId") String partnerId) {
        return ResourceConverter.toResponseObject(externalService.getConfirmingDeposit(partnerId));
    }

    /**
     * mypage 총 건수정보 api
     */
    @ApiOperation(value = "MyPage 총건수정보(배송중상품갯수, 쿠폰갯수, 포인트잔액, 사용가능 지역티켓)")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = MyPageInformation.class)
    })
    @GetMapping("/mypage/getInformationTotal")
    public ResponseObject<MyPageInformation> getInformationTotal(
            @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") @RequestHeader(value = WmpHeaderKey.MID, required = false, defaultValue = "0") Long mid) {
        return ResourceConverter.toResponseObject(externalService.getInformationTotal(mid));
    }

    /**
     * 카테고리 정보
     */
    @GetMapping("/groupCategory/getAllGroupCategoryInfo")
    public ResponseObject<List<GroupCategoryPcMainAllListCacheListDto>> getCategory() {
        return ResourceConverter.toResponseObject(externalService.getCategory());
    }

    /**
     * 무통장입금 주문 취소처리
     * - 고객(mypage)이나 관리자(admin)로 취소처리시 상태값 철회(F8)로 변경처리 api
     */
    @ApiOperation(value = "무통장입금 주문 취소처리(X)")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = String.class)
    })
    @GetMapping(value = "/order/cancelVBank", params = {"purchaseNo", "chgId"})
    public ResponseObject<String> cancelVBank(
            @ApiParam(value = "구매번호") @RequestParam(value = "purchaseNo") long purchaseNo
            , @ApiParam(value = "수정ID") @RequestParam(value = "chgId") String chgId) throws Exception {
        return ResourceConverter.toResponseObject(externalService.cancelVBank(purchaseNo, chgId));
    }

    /**
     * 요청팀 : 관리개발팀
     * 요청자 : 김헌중 과장
     * 고객 장바구니 번호를 생성하여 리턴해준다
     * 현재 프론트 인터셉터/회원가입시 호출됨 2018.12.27
     */
    @ApiOperation(value = "장바구니-생성(X)")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = CartHeader.class)
    })
    @GetMapping(value = "/cart/createCartInfo")
    public ResponseObject<CartHeader> createCartInfo(
            @ApiParam(value = "회원일련번호") @RequestParam(value = "mid", defaultValue = "0") long mid) {
        return ResourceConverter.toResponseObject(cartSaveService.createCartSeed(mid, true));
    }

    /**
     * [신규] 회원가입시 장바구니 생성시 호출예정, 고객 장바구니 번호를 생성하여 리턴해준다(장바구니 조회안함)
     */
    @ApiOperation(value = "회원가입시 장바구니-생성(X)")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = CartHeader.class)
    })
    @GetMapping(value = "/cart/create/memberJoin")
    public ResponseObject<CartHeader> createCartMemberJoin(
            @ApiParam(value = "회원일련번호") @RequestParam(value = "mid", defaultValue = "0") long mid) {
        return ResourceConverter.toResponseObject(cartSaveService.createCartSeed(mid, false));
    }

    /**
     * 요청팀 : 주문개발팀
     * 요청자 : 김지혜 과장
     * 주문취소시 요청한 수량에 대해서 재고를 환원해 줍니다.
     */
    @ApiOperation(value = "주문취소-재고환원(X)")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = ClaimOrderCancelResponse.class)
    })
    @PostMapping(value = "/order/orderStockCancel")
    public ResponseObject<ClaimOrderCancelResponse> orderStockCancel(
            @RequestBody ClaimOrderCancelParam claimOrderCancelParam) throws Exception {
        return ResourceConverter.toResponseObject(claimService.orderStockCancel(claimOrderCancelParam));
    }


    /**
     * 요청팀 : 상품개발팀
     * 요청자 : 최소라 사원
     * 영업일계산 Function 호출
     */
    @ApiOperation(value = "영업일 조회")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = BusinessDayParam.class)
    })
    @PostMapping(value = "/order/getBusinessDay")
    public ResponseObject<BusinessDayParam> getBusinessDay(@RequestBody BusinessDayParam businessDayParam) {
        return ResourceConverter.toResponseObject(externalService.selectDelayShipDate(businessDayParam));
    }

    @ApiOperation(value = "현금영수증 조회(X)")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = CashReceiptGetDto.class)
    })
    @GetMapping(value = "/external/getCashReceiptInfo/{paymentNo}")
    public ResponseObject<List<CashReceiptGetDto>> getCashReceiptInfo(@PathVariable long paymentNo) {
        return ResourceConverter.toResponseObject(externalService.getCashReceiptInfo(paymentNo));
    }

    /**
     * 상품별 발송기한 일자 조회
     */
    @ApiOperation(value = "상품별 발송기한 일자 조회")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = String.class)
    })
    @GetMapping(value = "/external/getOriginShipDt", params = {"releaseDay", "releaseTime", "holidayExceptionYn"})
    public ResponseObject<String> getOriginShipDt(
            @ApiParam(value = "출고기한") @RequestParam(value = "releaseDay") int releaseDay
            , @ApiParam(value = "출고기한 1일 인 경우 출고시간") @RequestParam(value = "releaseTime") int releaseTime
            , @ApiParam(value = "휴일제외여부") @RequestParam(value = "holidayExceptionYn") String holidayExceptionYn) {
        return ResourceConverter.toResponseObject(externalService.selectOriginShipDt(releaseDay, releaseTime, holidayExceptionYn));
    }

    @ApiOperation(value = "결제수단별 혜택 관리의 상품상세 노출정보")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = String.class)
    })
    @GetMapping(value = "/external/paymentAdvantageDetailInfo")
    public ResponseObject<List<String>> getPaymentAdvantageDetailInfo(
            @ApiParam(value = "user agent type", defaultValue = "PC") @RequestHeader(value = WmpHeaderKey.USER_AGENT_TYPE, required = false) String agentType) {
        return ResourceConverter.toResponseObject(externalService.getPaymentAdvantageDetailInfo(agentType));
    }


    @GetMapping(value = "/external/product-sale-status/{stockBuyNo}/refresh")
    public String refreshSaleStatus(@PathVariable(value = "stockBuyNo") long stockBuyNo) {
        stockItemService.refreshStockQuantities(stockBuyNo);
        return "200";
    }

    @GetMapping(value = "/external/getPaymentMethodInfo")
    public List<PaymentMethod> getPaymentMethodInfo() {
        return externalService.getPaymentMethodInfo();
    }
}
