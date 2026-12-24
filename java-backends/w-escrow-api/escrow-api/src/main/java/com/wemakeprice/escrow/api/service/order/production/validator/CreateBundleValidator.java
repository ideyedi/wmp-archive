package com.wemakeprice.escrow.api.service.order.production.validator;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.common.CommonShipAddressService;
import com.wemakeprice.escrow.api.service.order.production.OrderLogicUtil;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.order.PurchaseProdType;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.verification.TotalOrderPrice;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.prod.Ship;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.dto.ship.ShippingAddress;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.order.product.Products;
import com.wemakeprice.order.product.ShipType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.wemakeprice.escrow.common.Constants.PROD_SHIP_METHOD_OD;
import static com.wemakeprice.escrow.common.Constants.PROD_SHIP_METHOD_OP;
import static com.wemakeprice.escrow.common.Constants.SHIP_AREA_TYPE_JEJU;
import static com.wemakeprice.escrow.common.Constants.SHIP_AREA_TYPE_NORMAL;
import static com.wemakeprice.escrow.common.Constants.SHIP_AREA_TYPE_REMOTE;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_SHIP_TYPE_WHOLE;

@Slf4j
@RequiredArgsConstructor
@Component
public class CreateBundleValidator {
    private final CommonShipAddressService commonShipAddressService;

    public void validate(OrderRequest orderRequest) {
        PaymentOrder paymentOrder = orderRequest.getPaymentOrder();
        Products products = orderRequest.getProducts();
        TotalOrderPrice totalOrderPrice = orderRequest.getTotalOrderPrice();
        PurchaseProdType purchaseProdType = orderRequest.getPurchaseProdType();
        long dbMid = orderRequest.getMid();

        List<Bundle> bundleList = paymentOrder.getBundleList();
        ShippingAddress shippingAddress = paymentOrder.getShippingAddress();

        //묶음배송단위별 상품 검증
        for (Bundle bundle : bundleList) {
            /** 배송비 가격 검증 및 배송금액 합산 **/
            Ship shipApi = products.getValues().stream().filter(p -> p.getShip().getShipPolicyNo().equals(bundle.getShipPolicyNo())).map(Prod::getShip).findFirst().orElse(null);

            /**배송비 계산 / 배송유형 검증 **/
            this.shipFeeCal(bundle, shipApi, totalOrderPrice, purchaseProdType, shippingAddress, dbMid);

            /** 해외배송상품인 경우 체크 **/
            this.prodPersonalOverseaNoChk(shipApi, paymentOrder.getPersonalOverseaNo());
        }
    }

    /**
     * 배송정책에 대한 검증 및 배송비 계산
     *
     * @param bundle
     * @param shipApi
     * @param totalOrderPrice
     * @param purchaseProdType
     * @param shippingAddress
     * @param dbMid
     * @throws Exception
     */
    private void shipFeeCal(Bundle bundle, Ship shipApi, TotalOrderPrice totalOrderPrice, PurchaseProdType purchaseProdType, ShippingAddress shippingAddress, long dbMid) {
        long bundlePrice = bundle.getBundlePrice();
        long shipFee = 0;
        long addShipFee = 0; // 추가 배송비
        if (EscrowStringUtils.isEmpty(shipApi)) {
            throw new InvalidRequestParameterException(EscrowApiResult.NOT_SHIP_PRICE, EscrowApiResult.NOT_SHIP_PRICE.getMessage());
        }
        /* 일반 배송비 유효성 검증 및 설정 */
        //배송종류가 다를경우 주문실패
        if (!bundle.getShipType().equals(shipApi.getShipType())) {
            log.info("배송종류상이 ... [ORG_SHIP_TYPE={}, SHIP_TYPE={}]", shipApi.getShipType(), bundle.getShipType());
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5066, EscrowApiResult.ORDER_CREATE_ERROR_5066.getMessage());

        } else if (!bundle.getShipMethod().equals(shipApi.getShipMethod())) {
            log.info("배송방법상이 ... [ORG_SHIP_METHOD={}, SHIP_METHOD={}]", shipApi.getShipMethod(), bundle.getShipMethod());
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5067, EscrowApiResult.ORDER_CREATE_ERROR_5067.getMessage());

        } else if (!bundle.getDiffYn().equals(shipApi.getDiffYn())) {
            log.info("차등수량정보변경 ... [ORG_DIFF_YN={}, DIFF_YN={}]", shipApi.getDiffYn(), bundle.getDiffYn());
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5084, EscrowApiResult.ORDER_CREATE_ERROR_5084.getMessage());

        } else if (bundle.getFreeCondition() != shipApi.getFreeCondition()) {
            log.info("무료조건비변경 ... [ORG_FREE_CONDITION={}, FREE_CONDITION={}]", shipApi.getFreeCondition(), bundle.getFreeCondition());
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5086, EscrowApiResult.ORDER_CREATE_ERROR_5086.getMessage());

        } else if (!bundle.getPrepaymentYn().equals(shipApi.getPrepaymentYn())) {
            log.info("착불/선불여부변경 ... [ORG_PREPAYMENT_YN={}, PREPAYMENT_YN={}]", shipApi.getShipMethod(), bundle.getShipMethod());
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5087, EscrowApiResult.ORDER_CREATE_ERROR_5087.getMessage());
        }
        log.info("배송정보 ... [배송정책번호={}, shipType={}, 차등여부={}]", bundle.getShipPolicyNo(), shipApi.getShipType(), shipApi.getDiffYn());

        //유료배송
        if (ShipType.FIXED.getCode().equals(shipApi.getShipType()) && "Y".equals(shipApi.getPrepaymentYn())) {
            shipFee = shipApi.getShipFee();
            //차등수량에 대한 배송비 계산 (유료배송만 차등수량 가능함)
            if ("Y".equals(shipApi.getDiffYn())) {
                if (bundle.getDiffCount() != shipApi.getDiffCount()) {
                    log.info("수량별배송비변경 ... [ORG_DIFF_COUNT={}, DIFF_COUNT={}]", shipApi.getDiffCount(), bundle.getDiffCount());
                    throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5068, EscrowApiResult.ORDER_CREATE_ERROR_5068.getMessage());
                }
                //차등수량은 묶음배송유형에 적용이 안되어 bundle에 상품한종류만 들어간다.
                int bundleQty = bundle.getOrderProdList().stream().mapToInt(OrderProd::getProdQty).sum();
                shipFee = OrderLogicUtil.diffShipFee(bundleQty, shipApi.getDiffCount(), shipApi.getShipFee());
            }
            //조건부무료배송
        } else if (ShipType.COND.getCode().equals(shipApi.getShipType())) {
            // 조건부무료이면서 무료조건금액이 0보다 작거나 같은경우
            if (shipApi.getFreeCondition() <= 0) {
                log.info("조건부무료 조건금액 이상 ... [SHIP_TYPE={}, FREE_CONDITION={}]", shipApi.getShipType(), shipApi.getFreeCondition());
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5121, EscrowApiResult.ORDER_CREATE_ERROR_5121.getMessage());
            }

            if (shipApi.getFreeCondition() > bundlePrice) {
                shipFee = shipApi.getShipFee();
            }
        }

        /* 추가 배송비 유효성 검증 및 설정 */
        addShipFee = this.getAddShipFee(bundle, shipApi, shipFee, purchaseProdType, shippingAddress, dbMid, bundlePrice);

        /** 묶음배송금액 저장 **/
        bundle.setBundlePrice(bundlePrice);
        //전체배송비계산
        totalOrderPrice.setTotShipPrice(totalOrderPrice.getTotShipPrice() + shipFee + addShipFee);
    }

    /**
     * 추가배송비 검증 및 계산
     *
     * @param bundle
     * @param shipApi
     * @param shipFee
     * @param purchaseProdType
     * @param shippingAddress
     * @param dbMid
     * @return
     * @throws Exception
     */
    private long getAddShipFee(Bundle bundle, Ship shipApi, long shipFee, PurchaseProdType purchaseProdType, ShippingAddress shippingAddress, long dbMid, long bundlePrice) {

        long addShipFee = 0; // 추가 배송비

        /**
         * 1. e티켓 상품, 지역상품,마트상품이 포함되어있지 않고,
         * 2. 선결제이면서
         * 3. 묶음 상품금액+배송비 > 0 인경우 추가배송비 검증 및 계산
         * 배송가능지역이나 제주/도서산간 배송비는 검증 확인을위해 예외조건 제외
         */
        if (isPossibleAddShipFeeValidation(shipApi, shipFee, purchaseProdType, bundlePrice)) {
            String shipAreaType = commonShipAddressService.getShipAreaType(dbMid, shippingAddress.getZipcode());

            if (EscrowStringUtils.isEmpty(shippingAddress.getShipAreaType())) {
                shippingAddress.setShipAreaType(SHIP_AREA_TYPE_NORMAL);
            }

            // 정의되지 않은 배송지 유형정보일 경우,
            if (EscrowStringUtils.isEmpty(shipAreaType) || !(SHIP_AREA_TYPE_NORMAL.equals(shipAreaType) || SHIP_AREA_TYPE_REMOTE.equals(shipAreaType) || SHIP_AREA_TYPE_JEJU.equals(shipAreaType))) {
                log.error("배송지유형정보 이상 ... [shipAreaType={}, zipCode={}]", shipAreaType, shippingAddress.getZipcode());
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5122, EscrowApiResult.ORDER_CREATE_ERROR_5122.getMessage());
            }

            // 화면에 넘겨받은 값과 검증시 배송유형정보가 서로다를경우 예외처리
            if (!shipAreaType.equals(shippingAddress.getShipAreaType())) {
                log.error("배송지유형정보 이상 ... [ShipAreaType(화면)={}, ShipAreaType(서버)={}, zipcode={}", shippingAddress.getShipAreaType(), shipAreaType, shippingAddress.getZipcode());
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5122, EscrowApiResult.ORDER_CREATE_ERROR_5122.getMessage());
            }

            // 도서산간 제외 상품 포함되었을경우,
            if (purchaseProdType.isShipAreaNoMountainIsland() && !SHIP_AREA_TYPE_NORMAL.equals(shipAreaType)) {
                // 일반주소지가 아닌경우 예외처리
                log.error("도서산간제외상품 도서산간/제주지역 주문된경우 ... [도서산간제외상품 포함여부={}, shipAreaType={}, zipcode={}]", purchaseProdType.isShipAreaNoMountainIsland(), shipAreaType, shippingAddress.getZipcode());
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5122, EscrowApiResult.ORDER_CREATE_ERROR_5122.getMessage());
            }

            // 일반배송지가 아니면서 추가배송비 금액이 존재하는경우,
            if (ORDER_PROD_SHIP_TYPE_WHOLE.equals(shipApi.getShipArea()) && !SHIP_AREA_TYPE_NORMAL.equals(shipAreaType)) {
                // 배송지역별 검증
                if (SHIP_AREA_TYPE_REMOTE.equals(shipAreaType)) {
                    // 도서산간지역 배송하는경우,
                    addShipFee = shipApi.getIslandMountainShipFee();
                } else if (SHIP_AREA_TYPE_JEJU.equals(shipAreaType)) {
                    // 제주지역 배송하는 경우,
                    addShipFee = shipApi.getJejuShipFee();
                }

                if ("Y".equals(shipApi.getDiffYn()) && addShipFee > 0) {
                    //차등수량은 묶음배송유형에 적용이 안되어 bundle에 상품한종류만 들어간다.
                    int bundleQty = bundle.getOrderProdList().stream().mapToInt(OrderProd::getProdQty).sum();
                    addShipFee = OrderLogicUtil.diffShipFee(bundleQty, shipApi.getDiffCount(), addShipFee);
                }
            }
        } else {
            log.info("getAddShipFee (묶음)결제금액 0원 도서산간 배송비 0원 계산 ... [bundlePrice={}, shipFee={}, prepaymentYn={}, isContainTicket={}, isContainLocalProd={}]", bundlePrice, shipFee, shipApi.getPrepaymentYn(), purchaseProdType.isContainTicket(), purchaseProdType.isContainLocalProd());
        }
        return addShipFee;
    }

    private boolean isPossibleAddShipFeeValidation(Ship shipApi, long shipFee, PurchaseProdType purchaseProdType, long bundlePrice) {
        return !(purchaseProdType.isContainTicket() || purchaseProdType.isContainLocalProd() || purchaseProdType.isContainMartProd()) && "Y".equals(shipApi.getPrepaymentYn()) && (bundlePrice + shipFee > 0);
    }

    /**
     * 해외배송상품 개인통관고유부호 체크
     *
     * @param ship
     * @param personalOverseaNo
     */
    private void prodPersonalOverseaNoChk(Ship ship, String personalOverseaNo) {
        //해외배송상품인 경우 개인통관고유부호가를 체크한다
        if (ship.getShipMethod().equals(PROD_SHIP_METHOD_OP) || ship.getShipMethod().equals(PROD_SHIP_METHOD_OD)) {
            //개인통관고유부호가 없으면 에러
            if (EscrowStringUtils.isEmpty(personalOverseaNo)) {
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5107, EscrowApiResult.ORDER_CREATE_ERROR_5107.getMessage());
            }
        }
    }
}
