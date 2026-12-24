package com.wemakeprice.escrow.api.service.mart;

import com.google.common.collect.ImmutableList;
import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.prod.Etc;
import com.wemakeprice.escrow.common.dto.prod.MartProdBranch;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.mart.adaptor.RemoteMartType;
import com.wemakeprice.mart.adaptor.internal.v1.BranchDto;
import com.wemakeprice.mart.adaptor.internal.v1.MartAdaptor;
import com.wemakeprice.mart.adaptor.internal.v1.client.*;
import com.wemakeprice.mart.adaptor.internal.v1.order.RealTimeAdaptor;
import com.wemakeprice.mart.adaptor.internal.v2.MartV2Adaptor;
import com.wemakeprice.order.OrderableItem;
import com.wemakeprice.order.product.Products;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.wemakeprice.escrow.common.Constants.*;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.*;

/**
 * Created by we on 2017- 2- 14.
 * 딜(상품상세) 저장시 Validation
 */
@Slf4j
@Service("MartProdValidationService")
public class MartProdValidationServiceImpl implements MartProdValidationService {
    public static final String SELL_OK = "01";

    @Autowired
    private MartAdaptor martAdaptor;
    @Autowired
    private MartV2Adaptor martV2Adaptor;
    @Autowired
    private RealTimeAdaptor realTimeAdaptor;
    @Value("${spring.profiles.active}")
    private String profilesActive;

    private static final List<String> AVAILABLE_PROFILES = ImmutableList.of(Constants.PROFILES_PROD, Constants.PROFILES_STG);

    /**
     * 마트상품 validation (장바구니 담기,구매하기)
     *
     * @param prod
     * @param user
     */
    @Override
    public void validateForCartAndPurchase(Prod prod, User user) {
        String branchUseYn = prod.getMartProdBranch().getBranchUseYn();
        String fdealBranchid = prod.getMartProdBranch().getBranchId();
        long prodNo = prod.getBasic().getProdNo();
        log.info("[GSFRESH] validateForCartAndPurchase() IN mid={}", user.getMid());
        // 비회원 구매 불가
        if (!user.isMember()) {
            throw new CartValidationException(PROD_VALIDATION_50046, PROD_VALIDATION_50046.getMessage(), prodNo);
        }

        // 기본배송지가 없는경우
        if (ObjectUtils.isEmpty(user.getBaseShipAddr1()) && ObjectUtils.isEmpty(user.getBaseShipRoadNmAddr1())) {
            throw new CartValidationException(PROD_VALIDATION_50052, PROD_VALIDATION_50052.getMessage(), prodNo);
        }

        // 브랜치아이디가 없는경우
        if (ObjectUtils.isEmpty(fdealBranchid)) {
            throw new CartValidationException(PROD_VALIDATION_50053, PROD_VALIDATION_50053.getMessage(), prodNo);
        }

        // 마트사용여부, 지점정보 api의 사용여부
        BranchDto branchDto = martAdaptor.getBranchById(RemoteMartType.GS_FRESH, fdealBranchid);
        boolean isBranchActive = branchDto != null && branchDto.getActive();
        if (!Y.equals(branchUseYn) || !isBranchActive) {
            log.info("[GSFRESH] 지점사용여부 branchId = {}, isBranchUseYn={}, getActive={}", fdealBranchid, branchUseYn, isBranchActive);
            throw new CartValidationException(PROD_VALIDATION_50055, PROD_VALIDATION_50055.getMessage(), new String[]{prod.getBasic().getProdNm()});
        }

        // 우편번호 맵핑 여부
        try {
            validateZipCodeBranchMapping(user.getBaseShipZipcode(), fdealBranchid);
        } catch (CartValidationException ex) {
            log.info("[GSFRESH] 우편번호 맵핑 여부 branchId = {}, getBaseShipZipcode={}", fdealBranchid, user.getBaseShipZipcode());
            throw new CartValidationException(PROD_VALIDATION_50054, PROD_VALIDATION_50054.getMessage(), prodNo);
        }
        // 실시간 재고 체크 밖으로 뺌.
    }


    @Override
    public void validateForOrder(OrderRequest orderRequest) {
        log.info("[GSFRESH] validateForOrder() IN mid={}", orderRequest.getMid());
        Products products = orderRequest.getProducts();
        if (!products.containMartProduct()) {
            return;
        }

        checkOnlyOneBranch(products.getValues());

        String branchId = orderRequest.getPaymentOrder().getPurchaseMart().getBranchId();

        // 우편번호-지점 맵핑여부
        List<BranchDto> branchDtoZip = martV2Adaptor.getBranchListByZipCode(RemoteMartType.GS_FRESH, orderRequest.getShippingAddress().getZipcode());
        if (ObjectUtils.isEmpty(branchDtoZip) || branchDtoZip.stream().noneMatch(b -> b.getBranchId().equals(branchId))) {
            log.info("[GSFRESH] 우편번호-지점 맵핑여부 branchId ={} ", branchId);
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5247, EscrowApiResult.ORDER_CREATE_ERROR_5247.getMessage());
        }

        // 상품사용여부
        boolean isBranchUseYn = orderRequest.getProducts().getValues().stream().anyMatch(prod -> N.equals(prod.getMartProdBranch().getBranchUseYn()));
        BranchDto branchDto = martAdaptor.getBranchById(RemoteMartType.GS_FRESH, branchId);
        if (isBranchUseYn || !branchDto.getActive()) {
            log.info("[GSFRESH] 상품사용여부 branchId = {}, isBranchUseYn={}, getActive={}", branchId, isBranchUseYn, branchDto.getActive());
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5249, EscrowApiResult.ORDER_CREATE_ERROR_5249.getMessage());
        }

        checkDeliveryAvailable(orderRequest, branchId);

        // 실시간재고체크
        try {
            invalidStock(products, orderRequest.getOrderProds(), branchId);
        } catch (CartValidationException e) {
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5251, EscrowApiResult.ORDER_CREATE_ERROR_5251.getMessage());
        }

    }

    private void checkOnlyOneBranch(List<Prod> prodList) {
        long branchCount = prodList.stream()
                .map(Prod::getMartProdBranch)
                .filter(Objects::nonNull)
                .map(MartProdBranch::getBranchId)
                .distinct()
                .count();
        if(branchCount > 1) {
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5260, EscrowApiResult.ORDER_CREATE_ERROR_5260.getMessage());
        }
    }

    private void checkDeliveryAvailable(OrderRequest orderRequest, String branchId) {
        if (!AVAILABLE_PROFILES.contains(profilesActive)) {
            return;
        }
        // 실시간슬롯체크
        DeliveryReserveResponse deliveryReserveResponse;
        try{
            deliveryReserveResponse = realTimeAdaptor.getAvailableDeliveryReserve(
                    new DeliveryReserveRequest(RemoteMartType.GS_FRESH, branchId,
                            new SimpleDateFormat("yyyy-MM-dd").format(orderRequest.getPaymentOrder().getPurchaseMart().getDeliveryStartDt()), orderRequest.getPaymentOrder().getPurchaseMart().getDeliveryId()));
        }catch(Exception e){
            log.warn("[GSFRESH] 실시간슬롯체크 branchId = {}, getDeliveryStartDt={}, getDeliveryId={}", branchId, new SimpleDateFormat("yyyy-MM-dd").format(orderRequest.getPaymentOrder().getPurchaseMart().getDeliveryStartDt()), orderRequest.getPaymentOrder().getPurchaseMart().getDeliveryId());
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5250, EscrowApiResult.ORDER_CREATE_ERROR_5250.getMessage());
        }

        if (!Boolean.TRUE.equals(deliveryReserveResponse.getEnableDelivery())) {
            log.info("[GSFRESH] 실시간슬롯체크 branchId = {}, getDeliveryStartDt={}, getDeliveryId={}", branchId, new SimpleDateFormat("yyyy-MM-dd").format(orderRequest.getPaymentOrder().getPurchaseMart().getDeliveryStartDt()), orderRequest.getPaymentOrder().getPurchaseMart().getDeliveryId());
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5250, EscrowApiResult.ORDER_CREATE_ERROR_5250.getMessage());
        }
    }

    @Override
    public void validateZipCodeBranchMapping(String zipcode, String branchId) {

        List<BranchDto> branchDtoZip = martV2Adaptor.getBranchListByZipCode(RemoteMartType.GS_FRESH, zipcode);
        if (ObjectUtils.isEmpty(branchDtoZip) || branchDtoZip.stream().noneMatch(b -> b.getBranchId().equals(branchId))) {
            log.info("[GSFRESH] 실시간슬롯체크 zipcode = {}, branchId={}", zipcode, branchId);
            throw new CartValidationException(PROD_VALIDATION_50056, PROD_VALIDATION_50056.getMessage());
        }
    }

    <T extends OrderableItem> List<StockProd> getStockProds(Products products, List<T> items) {

        return items.stream()
                .map(item ->
                        new StockProd(
                                String.valueOf(item.getProductNo()),
                                extractSellerProductCd(products, item.getProductNo()),
                                item.getQuantity(),
                                extractProductPrice(products, item.getProductNo()),
                                null
                        )
                )
                .collect(Collectors.toList());
    }

    private long extractProductPrice(Products products, long productNo) {
        return products.getOptional(productNo)
                .map(Prod::getSalePrice)
                .orElseThrow(() -> new CartValidationException(PROD_VALIDATION_50047));
    }

    private String extractSellerProductCd(Products products, long productNo) {
        return products.getOptional(productNo)
                .map(Prod::getEtc)
                .map(Etc::getSellerProdCd)
                .orElseThrow(() -> new CartValidationException(PROD_VALIDATION_50055));
    }

    String realStockValidation(List<StockProd> stockProds, String branchId) {
        if (!AVAILABLE_PROFILES.contains(profilesActive)) {
            return EMPTY_STRING;
        }
        log.info("[GSFRESH] 실시간 재고체크 stockProds:{}", stockProds.toString());
        StockResponse stockResponse;
        try {
            stockResponse = realTimeAdaptor.getAvailableStock(new StockRequest(RemoteMartType.GS_FRESH, branchId, stockProds));
        } catch (Exception e) {
            log.warn("[GSFRESH] 실시간 재고체크 stockProds:[{}], error[{}]", stockProds.toString(), e.getMessage());
            return "0";
        }

        if (!"200".equals(stockResponse.getResponseCd())) {
            log.warn("실시간 재고 체크 연동", "요청 데이터 - { responseCd:" + stockResponse.getResponseCd() + ", responseMsg:" + stockResponse.getResponseMsg() + " }");
            return "0";
        }
        boolean isNotOK = stockResponse.getStockInfo().stream().anyMatch(p -> !SELL_OK.equals(p.getStatus()));

        if (isNotOK) {
            log.info("[GSFRESH] 실시간 재고체크 stockResponse:{}", stockResponse.toString());
        }

        return stockResponse.getStockInfo().stream()
                .filter(p -> !SELL_OK.equals(p.getStatus()))
                .findFirst()
                .map(p -> p.getProdNo())
                .orElse(EMPTY_STRING);
    }

    @Override
    public <T extends OrderableItem> void invalidStock(Products products, List<T> items, String branchId) throws CartValidationException {
        List<StockProd> request = getStockProds(products, items);
        String invalidProd = realStockValidation(request, branchId);
        getInvalidProdName(products, invalidProd);
    }

    private void getInvalidProdName(Products products, String invalidProd) {
        if (!invalidProd.equals(EMPTY_STRING)) {
            String invalidProdNm = products.getValues().stream()
                    .filter(prod -> invalidProd.equals(String.valueOf(prod.getBasic().getProdNo())))
                    .findFirst()
                    .map(prod -> prod.getBasic().getProdNm())
                    .orElseThrow(() -> new CartValidationException(PROD_VALIDATION_50058, PROD_VALIDATION_50058.getMessage()));
            throw new CartValidationException(PROD_VALIDATION_50055, PROD_VALIDATION_50055.getMessage(), new String[]{invalidProdNm});
        }

    }
}