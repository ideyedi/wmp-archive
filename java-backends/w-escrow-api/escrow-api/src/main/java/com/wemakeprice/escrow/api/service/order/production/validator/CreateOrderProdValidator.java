package com.wemakeprice.escrow.api.service.order.production.validator;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.mapper.order.CartValidationMapper;
import com.wemakeprice.escrow.api.service.order.production.OrderLogicUtil;
import com.wemakeprice.escrow.api.service.order.production.OrderTicketLogic;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.ProdConstants;
import com.wemakeprice.escrow.common.dto.cart.PurchaseLimitDuration;
import com.wemakeprice.escrow.common.dto.order.TicketIssue;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscount;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.verification.TotalOrderPrice;
import com.wemakeprice.escrow.common.dto.payment.verification.TotalOrderProd;
import com.wemakeprice.escrow.common.dto.prod.Basic;
import com.wemakeprice.escrow.common.dto.prod.Etc;
import com.wemakeprice.escrow.common.dto.prod.Option;
import com.wemakeprice.escrow.common.dto.prod.OptionSel;
import com.wemakeprice.escrow.common.dto.prod.OptionSelValue;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.prod.Sale;
import com.wemakeprice.escrow.common.dto.prod.Ticket;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.escrow.common.util.ProdAdditionUtils;
import com.wemakeprice.order.create.validator.product.ProductOptionValidatorForCreate;
import com.wemakeprice.order.discount.coupon.CouponServiceAdaptor;
import com.wemakeprice.order.product.Products;
import com.wemakeprice.order.product.PurchaseLimitDurationType;
import com.wemakeprice.order.product.SaleStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.wemakeprice.escrow.common.Constants.COUPON_NPU_RPU_ERROR_CODE_6602;
import static com.wemakeprice.escrow.common.Constants.COUPON_NPU_RPU_ERROR_CODE_6603;
import static com.wemakeprice.escrow.common.Constants.COUPON_NPU_RPU_ERROR_CODE_6604;
import static com.wemakeprice.escrow.common.Constants.COUPON_NPU_RPU_ERROR_CODE_6605;
import static com.wemakeprice.escrow.common.Constants.COUPON_NPU_RPU_SUCCESS_CODE;
import static com.wemakeprice.escrow.common.Constants.PROD_AFFI_PURCHASELIMIT_Y;
import static com.wemakeprice.escrow.common.Constants.PROD_OPT_USE_Y;
import static com.wemakeprice.escrow.common.Constants.PROD_PURCHASE_LIMIT_Y;
import static com.wemakeprice.escrow.common.Constants.USER_STATUS_Y;
import static com.wemakeprice.escrow.common.Constants.USER_TYPE_3;
import static com.wemakeprice.escrow.common.Constants.Y;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_MALL_TYPE_BIZ;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_PROD_TYPE_E;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_PROD_TYPE_L;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_TICKET_LINK_TYPE_DIRECT;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_TICKET_LINK_TYPE_EXTERNAL;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_TICKET_LINK_TYPE_INTERNAL;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_TICKET_LINK_TYPE_PARTNER;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_TICKET_VALID_PERIOD_DATE;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_TICKET_VALID_PERIOD_PERIOD;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_TRANS_TYPE_D;

/**
 * 상품상태 검증, 옵션상태 검증, 재고검증
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class CreateOrderProdValidator {
    private final ProductOptionValidatorForCreate productOptionValidator;

    private final CartValidationMapper cartValidationMapper;

    private final OrderTicketLogic orderTicketLogic;

    private final CouponServiceAdaptor couponAdaptor;

    public void validate(OrderRequest orderRequest) {
        PaymentOrder paymentOrder = orderRequest.getPaymentOrder();
        Products products = orderRequest.getProducts();
        long dbMid = orderRequest.getMid();
        TotalOrderPrice totalOrderPrice = orderRequest.getTotalOrderPrice();


        List<Bundle> bundleList = paymentOrder.getBundleList();
        String userStatus = paymentOrder.getJoinNonuserParam().getUserStatus();
        User user = paymentOrder.getUser();
        Long affiliateCd = paymentOrder.getAffiliateCd();

        long totalProdPrice = 0L;
        Map<Long, TotalOrderProd> totalOrderProdMap = new HashMap<>();
        //묶음배송단위별 상품 검증
        for (Bundle bundle : bundleList) {
            for (OrderProd orderProd : bundle.getOrderProdList()) {
                Prod resultProd = products.get(orderProd.getProdNo());
                if (EscrowStringUtils.isEmpty(resultProd)) {
                    log.info(" - 주문가능한 상품 없음 ... [PROD_NO={}]", orderProd.getProdNo());
                    throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5032);
                }
                TotalOrderProd totalOrderProd = new TotalOrderProd();
                totalOrderProd.setProdNo(orderProd.getProdNo());
                totalOrderProd.setProdPrice(orderProd.getProdPrice());
                totalOrderProd.setProdQty(orderProd.getProdQty());


                /** 판매유형에 따른 유효성 체크 (첫구매 전용상품(NPU), 재구매 전용상품(RPU) */
                this.prodMallTypeValidation(resultProd.getBasic(), userStatus, dbMid, user);

                /** 상품유형 구매제한 체크 */
                this.prodTypeValidation(paymentOrder, orderProd, resultProd);

                /** 제휴진입 구매제한 확인 **/
                this.validationAffiLimit(affiliateCd, resultProd);

                /** 상품판매상태 확인 **/
                this.prodStatus(resultProd.getBasic().getSaleStatus(), resultProd.getBasic().getProdNo());

                /** 상품노출여부 확인(비노출 - 상세 접근 불가) **/
                this.prodDispYn(resultProd.getBasic().getDispYn(), resultProd.getBasic().getProdNo());

                /** 판매가격 불일치 **/
                this.validationProdPrice(resultProd.getSalePrice(), orderProd.getProdPrice(), resultProd.getBasic().getProdNo(), orderProd.getProdNo());


                /** 최소구매수량 **/
                int saleQty = OrderLogicUtil.selectOrderOptQty(orderProd.getOrderOpt());

                /** 상품 옵션수량 합계와 상품수량 합계가 다를경우 **/
                this.validationProdQty(saleQty, orderProd.getProdQty());

                /** 상품최소구매수량 조건과 현재구매상품수량 비교 **/
                this.validationPurchaseMinCount(resultProd.getSale().getPurchaseMinCount(), saleQty);

                /** 주문서 배송정책과 상품API배송정책 비교 **/
                this.validationShipPolicyNoDiff(resultProd.getShip().getShipPolicyNo(), bundle.getShipPolicyNo());

                /** 구매수량 제한 확인 **/
                this.prodPurchaseLimit(resultProd, userStatus, saleQty, dbMid, orderProd);

                /**
                 * 옵션 제약사항 체크
                 * 1. 재고수량, 판매상태, 노출여부 텍스트타이틀 변경여부
                 */
                productOptionValidator.validate(orderProd, resultProd);

                /** 장바구니구매 제한상품은 한개만 구매가능함. **/
                //TODO http://internal.example.com/browse/QA-15138 장바구니 제한 상품을 여러개 구매할 수 있도록 변경 향후 문제생기면 다시 막기
                if (resultProd.getSale().getBasketLimitYn().equals(Y) && products.size() > 1) {
                    log.info("장바구니제한상품 포함 ... [productNo={}]", products.getProductsNos());
                }

                /** 상품구매금액을 저장한다 (상품금액 * 상품구매수량), 주문생성 이후 상품구매금액은 orderPrice 변수 사용 **/
                orderProd.setOrderPrice(orderProd.getProdPrice() * orderProd.getProdQty());

                /** 장바구니할인 유효성 검증시 필요한 상품구매금액 저장 **/
                totalOrderProd.setOrderPrice(orderProd.getOrderPrice());
                totalOrderProdMap.put(orderProd.getProdNo(), totalOrderProd);
                totalProdPrice += totalOrderProd.getOrderPrice();

                /** 가격비교 등록여부, 위메프 할인지원여부 검증 **/
                this.orderProdEpCheck(resultProd.getEtc());
            }
        }
        /** 문화비 소득공제 대상/비대상 합주문 여부 체크*/
        if (ProdAdditionUtils.hasCultureWithNormalProducts(products.getValues())) {
            log.info("문화비소득공제 정보 변경 ... [allProdNo={}]", products.getProductsNos());
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5116);
        }
        /** 주문금액 검증용 상품금액 저장 **/
        totalOrderPrice.setTotProdPrice(totalProdPrice);
        totalOrderPrice.setTotOrderProdMap(totalOrderProdMap);

    }

    /**
     * 상품유형(mallType)에따른 Validation
     * NPU/RPU 전용상품
     * 1) 비회원 구매 불가 체크
     * 2) 구매조건 체크(CouponService)
     *
     * @param basic
     * @param userStatus
     * @param dbMid
     */
    private void prodMallTypeValidation(Basic basic, String userStatus, long dbMid, User user) {

        if (ProdConstants.ORDER_PROD_MALL_TYPE_NPU.equals(basic.getMallType()) || ProdConstants.ORDER_PROD_MALL_TYPE_RP1.equals(basic.getMallType()) || ProdConstants.ORDER_PROD_MALL_TYPE_RP2.equals(basic.getMallType())
                || ProdConstants.ORDER_PROD_MALL_TYPE_RP3.equals(basic.getMallType()) || ProdConstants.ORDER_PROD_MALL_TYPE_RP4.equals(basic.getMallType()) || ProdConstants.ORDER_PROD_MALL_TYPE_RP5.equals(basic.getMallType())
                || ProdConstants.ORDER_PROD_MALL_TYPE_RP6.equals(basic.getMallType()) || ProdConstants.ORDER_PROD_MALL_TYPE_RP7.equals(basic.getMallType()) || ProdConstants.ORDER_PROD_MALL_TYPE_RP8.equals(basic.getMallType())) {

            /** NPU/RPU 전용상품 유효성 체크 */
            // 비회원 구매 불가
            if (USER_STATUS_Y.equals(userStatus)) {
                log.info("NPU/RPU 비회원 구매제한 ... [userStatus={}]", userStatus);
                throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5209);
            }

            /** 사업자회원 구매 불가*/
            if (USER_TYPE_3 == user.getUserType()) {
                log.info("NPU/RPU 사업자회원 구매제한 ... [UserType={}]", user.getUserType());
                throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5234);
            }

            String npuRpuPeriod = ProdConstants.ORDER_PROD_MALL_TYPE_NPU.equals(basic.getMallType()) ? "0" : basic.getUnPurchaseDay();
            log.info("NPU/RPU 구매제한 - getNpuRpuPeriod - [mid={}, prodNo={}, npuRpuPeriod={}]", dbMid, basic.getProdNo(), npuRpuPeriod);

            // Coupon Service Call..
            String returnCode = couponAdaptor.validateUserBuyDate(dbMid, Integer.parseInt(npuRpuPeriod));
            log.info(" NPU/RPU - CouponService Return - [mid={}, prodNo={}, returnCode={}]", dbMid, basic.getProdNo(), returnCode);

            if (!COUPON_NPU_RPU_SUCCESS_CODE.equals(returnCode)) {
                if (COUPON_NPU_RPU_ERROR_CODE_6602.equals(returnCode)) {
                    // NPU 구매이력이 없는 고객님만 구매 가능한 경우
                    throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5221);
                } else if (COUPON_NPU_RPU_ERROR_CODE_6603.equals(returnCode)) {
                    // NPU 재가입 후 6개월 경과한 고객님만 구매 가능한경우
                    throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5222);
                } else if (COUPON_NPU_RPU_ERROR_CODE_6604.equals(returnCode)) {
                    // RPU 구매이력이 없는경우
                    throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5223);
                } else if (COUPON_NPU_RPU_ERROR_CODE_6605.equals(returnCode)) {
                    // RPU 기간내 구매이력이 있는경우
                    throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5224);
                } else {
                    // 정의되지 않는 응답코드에 따른 오류처리(주문생성시에만 추가됨)
                    throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5225);
                }
            }
        } else if (ORDER_PROD_MALL_TYPE_BIZ.equals(basic.getMallType())) {
            /** 비즈몰 전용상품 Validation */
            if (userStatus.equals(USER_STATUS_Y) || user.getUserType() != USER_TYPE_3) {
                log.info("비즈몰 구매제한 회원정보 .. [prodNo={}, userStatus={}, userType={}]", basic.getProdNo(), userStatus, user.getUserType());
                throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5232);
            }
        } else if (ProdConstants.ORDER_PROD_MALL_TYPE_ICP.equals(basic.getMallType())) {
            /** 본인인증 상품 Validation */
            // 비회원 구매 불가
            if (USER_STATUS_Y.equals(userStatus)) {
                log.info("본인인증 상품 비회원 구매제한 ... [userStatus={}]", userStatus);
                throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5209);
            }
            // 사업자/판매자 회원 구매 불가
            if (USER_TYPE_3 == user.getUserType()) {
                log.info("본인인증 상품 사업자회원 구매제한 ... [UserType={}]");
                throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5234);
            }
        }
    }

    /**
     * 상품 유형 Validaiton - 주문생성
     *
     * @param paymentOrder
     * @param orderProd
     * @param prod
     */
    void prodTypeValidation(PaymentOrder paymentOrder, OrderProd orderProd, Prod prod) {
        Basic basic = prod.getBasic();
        Ticket ticket = prod.getTicket();
        List<OrderDiscount> orderDiscountList = paymentOrder.getOrderDiscount();

        /* 비배송상품(E티켓,지역상품) Validation */
        if (ORDER_PROD_PROD_TYPE_E.equals(basic.getProdType()) || ORDER_PROD_PROD_TYPE_L.equals(basic.getProdType())) {

            /* 공통 유효성 체크 */
            // 1. 거래유형 직매입 구매제한
            if (ORDER_PROD_TRANS_TYPE_D.equals(basic.getTransType())) {
                log.error("비배송상품 직매입 구매제한 - [prodType={}, prodNo={}]" + basic.getProdType(), basic.getProdNo());
                throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5228);
            }
            // 2. 티켓정보, 티켓연동유형 empty 체크
            if (EscrowStringUtils.isEmpty(ticket) || EscrowStringUtils.isEmpty(ticket.getLinkType())) {
                log.error("비배송상품 티켓정보 Empty - [prodType={}, prodNo={}, ticket={}", basic.getProdType(), basic.getProdNo(), ticket);
                throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5228);
            }

            /* 티켓 유형에 따른 티켓연동타입 체크 */
            // 3. 지역상품 전용 validation
            if (ORDER_PROD_PROD_TYPE_L.equals(basic.getProdType())) {
                // 3-1. 할인금액의 나머지가 존재하는경우 구매제한 (낙전)
                if (EscrowStringUtils.isNotEmpty(orderDiscountList)) {
                    boolean canNotDivisible = orderDiscountList.stream()
                            .filter(p -> p.getProdNo() == orderProd.getProdNo())
                            .anyMatch(p -> p.getDiscountPrice() % orderProd.getProdQty() != 0);
                    if (canNotDivisible) {
                        log.error("지역상품 낙전발생 - [prodNo={}, orderDiscounts={}]", basic.getProdNo(), orderDiscountList);
                        throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5228);
                    }
                }
                // 3-2. 티켓유형 직접연동 제한
                if (ticket.getLinkType().equals(ORDER_PROD_TICKET_LINK_TYPE_DIRECT)) {
                    log.error("지역상품 직접연동 유형 구매제한 ... [prodNo={}]", basic.getProdNo());
                    throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5228);
                }
                // 3-3. 티켓유형(내부/외부)에 따른 유효성 체크
                if (ticket.getLinkType().equals(ORDER_PROD_TICKET_LINK_TYPE_INTERNAL) || ticket.getLinkType().equals(ORDER_PROD_TICKET_LINK_TYPE_PARTNER)) {
                    // 3-3-1. 티켓유효기간(기간/발급일) 구분값 empty 체크
                    if (EscrowStringUtils.isEmpty(ticket.getValidPeriod())) {
                        log.error("지역상품 티켓유효기간 구분값 empty - [prodNo={}, ticket={}]", basic.getProdNo(), ticket);
                        throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5228);
                    }
                    // 3-3-2. 티켓유효기간에 따른 유효성 체크 -> '기간'이면 시작일과 종료일 empty 체크
                    if (ticket.getValidPeriod().equals(ORDER_PROD_TICKET_VALID_PERIOD_PERIOD) && (EscrowStringUtils.isEmpty(ticket.getValidStartDt()) || EscrowStringUtils.isEmpty(ticket.getValidEndDt()))) {
                        log.error("지역상품 PERIOD 유효기간 empty - [prodNo:{}, ticket:{}]", basic.getProdNo(), ticket);
                        throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5228);
                    }
                    // 3-3-3. 티켓유효기간에 따른 유효성 체크 -> '구매일'이면 발급일 empty 체크
                    if (ticket.getValidPeriod().equals(ORDER_PROD_TICKET_VALID_PERIOD_DATE) && EscrowStringUtils.isEmpty(ticket.getValidDay())) {
                        log.error("지역상품 DATE 구매일 empty - [prodNo:{}, ticket:{}]", basic.getProdNo(), ticket);
                        throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5228);
                    }
                }
                // 3-4. 티켓유형(외부연동)에 따른 유효성 체크 -> 상품업체코드/옵션업체코드/티켓발급처
                if (ticket.getLinkType().equals(ORDER_PROD_TICKET_LINK_TYPE_EXTERNAL)) {
                    this.linkTicketValidation(orderProd, prod);
                }
            }
            // 4. E티켓 전용 validation
            if (ORDER_PROD_PROD_TYPE_E.equals(basic.getProdType())) {
                // 4-1. 티켓유형 내부티켓,외부티켓 구매제한
                if (ticket.getLinkType().equals(ORDER_PROD_TICKET_LINK_TYPE_INTERNAL) || ticket.getLinkType().equals(ORDER_PROD_TICKET_LINK_TYPE_PARTNER)) {
                    log.error("E티켓 내부티켓,외부티켓 구매제한 - [prodNo:{}, ticket:{}]", basic.getProdNo(), ticket);
                    throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5228);
                }
                // 4-2. 티켓유형(외부연동,직접연동)에 따른 유효성 체크 -> 상품업체코드/옵션업체코드/티켓발급처
                this.linkTicketValidation(orderProd, prod);
            }
        }
    }


    /**
     * 지역상품(외부연동), E티켓(외부연동,직접연동) 만 검증하는 메소드
     *
     * @param orderProd
     * @param prod
     * @throws Exception
     */
    private void linkTicketValidation(OrderProd orderProd, Prod prod) {
        Etc etc = prod.getEtc();
        Basic basic = prod.getBasic();
        Option option = prod.getOption();
        OptionSel sel = option.getSel();

        // 5. 상품업체상품코드/옵션업체상품코드 체크
        for (OrderOpt orderOpt : orderProd.getOrderOpt()) {
            /** 선택형 옵션 상품인경우, **/
            if (sel.getOptUseYn().equals(PROD_OPT_USE_Y)) {
                OptionSelValue optionSelValue = sel.getSelectedOption(orderOpt.getOptNo()).get();
                if (EscrowStringUtils.isEmpty(optionSelValue.getSellerOptCd())) {
                    // 업체옵션코드 없는경우, Exception
                    log.error("비배송상품 옵션 업체상품코드 구매제한 ... [prodType={}, prodNo={}]" + basic.getProdType(), basic.getProdNo());
                    throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5228);
                }
            } else {
                /** 일반/텍스트옵션 상품인경우 **/
                if (EscrowStringUtils.isEmpty(etc.getSellerProdCd())) {
                    // 업체상품코드 없는경우 Exception
                    log.error("비배송상품 업체상품코드 구매제한 - [prodType={}, prodNo={}]", basic.getProdType(), basic.getProdNo());
                    throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5228);
                }
            }
        }
        // 6. 티켓발급처(백엔드개발팀 제공쿼리 사용)
        TicketIssue ticketIssue = orderTicketLogic.getTicketPartnerInfo(basic.getPartnerId());
        if (EscrowStringUtils.isNotEmpty(ticketIssue)) {
            if (Y.equals(ticketIssue.getIsOrder()) && Y.equals(ticketIssue.getIsIssue())) {
                // 정상 주문성공
                orderProd.setIssueChannel(ticketIssue.getIssueChannel());   // 티켓주문정보(order_ticket) 적재시 발급채널 사용됨
            } else {
                // 구매제한.. 로그 찍고 Exception
                log.error("비배송상품 티켓발급처 구매제한 - [prodType:{}, prodNo:{}, ticketIssue:{}]", basic.getProdType(), basic.getProdNo(), ticketIssue);
                throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5228);
            }
        } else {
            // 해당 파트너업체 정보 없을경우 Exception
            log.error("비배송상품 티켓발급처 구매제한 - ... [prodType={}, prodNo={}, ticketIssue=null]", basic.getProdType(), basic.getProdNo());
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5228);
        }
    }

    /**
     * 제휴진입 구매제한 상품 validation
     *
     * @param affiliateCd
     * @param prod
     */
    private void validationAffiLimit(Long affiliateCd, Prod prod) {
        //제휴쿠키 존재 & 제휴구매 제한 상품 존재
        if (affiliateCd != null && prod.getSale().getAffiPurchaseLimitYn().equals(PROD_AFFI_PURCHASELIMIT_Y)) {
            log.info(" - 제휴진입 구매제한 상품 [prodNo:{} affiliateCd:{}]", (EscrowStringUtils.isNotEmpty(prod) ? prod.getBasic().getProdNo() : ""), affiliateCd);
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5217);
        }
    }

    /**
     * 구매수량 제한
     * 1. 구매수량제한='제한설정 & 1회 최대구매제한' 총구매수량 > 상품 최대 구매수량
     * 2. 구매수량제한 ='제한설정 & 기간제한' 총구매수량 > 상품 최대 구매수량
     *
     * @param prod
     * @param userStatus
     * @param saleQty
     * @param dbMid
     * @param orderProd
     */
    private void prodPurchaseLimit(Prod prod, String userStatus, int saleQty, long dbMid, OrderProd orderProd) {
        Sale sale = prod.getSale();
        //구매수량 제한
        if (sale.getPurchaseLimitYn().equals(PROD_PURCHASE_LIMIT_Y)) {
            //비회원일경우 : 기간제한상품은 구매 불가
            if (userStatus.equals(USER_STATUS_Y)) {
                if (PurchaseLimitDurationType.PERIOD.getCode().equals(sale.getPurchaseLimitDuration())) {
                    log.info(" - 기간제한상품 비회원 구매제한 [userStatus:{}]", userStatus);
                    throw InvalidRequestParameterException.create(EscrowApiResult.NON_USER_LIMIT_DATE);
                }
            }

            //구매수량제한='제한설정 & 1회 최대구매제한' 총구매수량 > 상품 최대 구매수량
            if (PurchaseLimitDurationType.ORDER.getCode().equals(sale.getPurchaseLimitDuration())) {
                if (sale.getPurchaseLimitCount() < saleQty) {
                    log.info(" - 최대 구매수량 초과 [orgPurchaseLimitCount:{}, orderQty:{}]", sale.getPurchaseLimitCount(), saleQty);
                    throw InvalidRequestParameterException.create(EscrowApiResult.PURCHASE_LIMIT_COUNT);
                }
            }
            //구매수량제한 ='제한설정 & 기간제한' 총구매수량 > 상품 최대 구매수량
            if (PurchaseLimitDurationType.PERIOD.getCode().equals(sale.getPurchaseLimitDuration())) {
                PurchaseLimitDuration purchaseLimitDuration = cartValidationMapper.selectOrderPurchaseLimitDurationPeriod(dbMid, prod.getBasic().getProdNo(), prod.getSale().getPurchaseLimitDay());
                if (EscrowStringUtils.isEmpty(purchaseLimitDuration)) {
                    purchaseLimitDuration = new PurchaseLimitDuration();
                }
                if (((orderProd.getProdQty() + purchaseLimitDuration.getProdQty()) > sale.getPurchaseLimitCount())) {
                    log.info(" - 최대 구매수량 초과 [orgPurchaseLimitCount:{}, durationOrderQty:{}", sale.getPurchaseLimitCount(), orderProd.getProdQty() + purchaseLimitDuration.getProdQty());
                    throw InvalidRequestParameterException.create(EscrowApiResult.PURCHASE_LIMIT_COUNT);
                }
            }
        }
    }

    /**
     * 가격비교 등록여부, 위메프 할인지원여부 검증
     */
    private void orderProdEpCheck(Etc etc) {

        // 가격비교등록여부 검증 (Y/N) 만 가능
        if (EscrowStringUtils.isEmpty(etc.getEpYn()) || (!etc.getEpYn().equals("Y") && !etc.getEpYn().equals("N"))) {
            log.info("가격비교등록여부 정보 오류 [epYn:{}]", etc.getEpYn());
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5210);
        }

        if (etc.getEpYn().equals("Y")) {
            // 위메프 할인지원여부 검증 (Y/N) 만 가능
            if (EscrowStringUtils.isEmpty(etc.getEpDiscountSupportYn()) || (!etc.getEpDiscountSupportYn().equals("Y") && !etc.getEpDiscountSupportYn().equals("N"))) {
                log.info("위메프할인지원여부 정보 오류 epDiscountSupportYn:{}", etc.getEpDiscountSupportYn());
                throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5211);
            }
        } else {
            if (EscrowStringUtils.isEmpty(etc.getEpDiscountSupportYn())) {
                log.info("위메프할인지원여부 정보 NULL / N 강제세팅 epDiscountSupportYn:{}", etc.getEpDiscountSupportYn());
                //빈값일경우 N으로 강제세팅
                etc.setEpDiscountSupportYn("N");
            }
        }

    }

    /**
     * 상품 판매상태 확인
     *
     * @param saleStatus
     */
    private void prodStatus(String saleStatus, long ordProdNo) {

        switch (SaleStatus.from(saleStatus)) {
            case STOP: // 품절/판매중지
                log.info(" - 품절상품 포함 [PROD_SALE_STATUS:{}, PROD_NO:{}]", saleStatus, ordProdNo);
                throw InvalidRequestParameterException.create(EscrowApiResult.NOT_SALE);
            case CLOSE: // 판매 종료
                log.info(" - 판매종료상품 포함 [{PROD_SALE_STATUS:{}, PROD_NO:{}]", saleStatus, ordProdNo);
                throw InvalidRequestParameterException.create(EscrowApiResult.END_SALE);
            case WAIT: // 판매 대기
                log.info(" 판매대기상품 포함 - [PROD_SALE_STATUS:{}, PROD_NO:{}]", saleStatus, ordProdNo);
                throw InvalidRequestParameterException.create(EscrowApiResult.WAITING_SALE);

            default: break;
        }
    }

    /**
     * 상품노출여부 확인
     * 비노출-상세접근불가 : 구매불가
     *
     * @param dispYn
     */
    private void prodDispYn(String dispYn, long orgProdNo) {
        if ("N".equals(dispYn)) {
            log.info(" - 비노출상품 포함 [dispYn:{},prodNo:{}]", dispYn, orgProdNo);
            throw InvalidRequestParameterException.create(EscrowApiResult.END_SALE);
        }
    }


    /**
     * 상품별 판매금액 검증
     *
     * @param orgPrice
     * @param price
     */
    private void validationProdPrice(long orgPrice, long price, long orgProdNo, long prodNo) {
        if (orgPrice != price) {
            log.info(" - 상품금액 변경 [ORG_PROD_NO:{}, ORG_PROD_PRICE:{}, PROD_NO:{}, PROD_PRICE:{}]", orgProdNo, orgPrice, prodNo, price);
            throw InvalidRequestParameterException.create(EscrowApiResult.NOT_SALE_PRICE);
        }
    }

    /**
     * 상품 옵션별 구매수량 합계와 주문서 상품구매수량 합계 검증
     *
     * @param optQtySum
     * @param prodQty
     */
    private void validationProdQty(long optQtySum, long prodQty) {
        if (optQtySum != prodQty) {
            log.info(" - 구매수량 불일치  optQtySum:{}, prodQty:{}", optQtySum, prodQty);
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5074);
        }
    }

    private void validationShipPolicyNoDiff(String orgShipPolicyNo, String shipPolicyNo) {
        if (!shipPolicyNo.equals(orgShipPolicyNo)) {
            log.info(" - 배송비변경 [orgShipPolicyNo:{}, shipPolicyNo:{}]", orgShipPolicyNo, shipPolicyNo);
            throw InvalidRequestParameterException.create(EscrowApiResult.NOT_SHIP_PRICE);
        }
    }

    /**
     * 상품 최소구매수량 조건 보다 현재구매하는 수량이 작을경우
     *
     * @param purchaseMinCount
     * @param saleQty
     */
    private void validationPurchaseMinCount(long purchaseMinCount, long saleQty) {
        if (purchaseMinCount > saleQty) {
            log.info(" - 최소구매수량 > 구매수량 [apiPurchaseMinCount:{}, orderQty:{}]", purchaseMinCount, saleQty);
            throw InvalidRequestParameterException.create(EscrowApiResult.PURCHASE_MIN_COUNT);
        }
    }
}
