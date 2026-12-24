package com.wemakeprice.escrow.support.coupon;

import com.wemakeprice.escrow.support.discount.RemoteCardDiscount;
import com.wemakeprice.escrow.support.discount.RemoteDiscount;
import com.wemakeprice.escrow.support.dto.PurchaseResponse;
import java.io.IOException;
import java.text.MessageFormat;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.configurationprocessor.json.JSONArray;
import org.springframework.boot.configurationprocessor.json.JSONException;
import org.springframework.boot.configurationprocessor.json.JSONObject;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import retrofit2.Call;
import retrofit2.Response;

@Slf4j
@RequiredArgsConstructor
@Component
public class CouponAdaptor {

    private final RemoteCouponApi remoteCouponApi;
    private final RemoteExceptCouponApi remoteExceptCouponApi;

    private static final String COUPON_BUSINESS_ERROR_STATUS = "422";
    private static final String COUPON_BUDGET_ERROR_CODE = "5019";

    public void use(long mid, List<RemoteCouponUse> remoteCouponUseList) {
        log.info("coupon use ... mid={}, couponInfos={}", mid, remoteCouponUseList);
        Call<Void> call = remoteCouponApi.use(RemoteCouponUseRequest.create(mid, remoteCouponUseList));
        try {
            Response<Void> response = call.execute();
            if (response.raw().isSuccessful()) {
                return;
            }

            throwCouponException(response);

        } catch (IOException | JSONException e) {
            log.error(e.getMessage(), e);
            throw new RemoteCouponException(e);
        }
    }

    private void throwCouponException(Response<Void> response) throws IOException, JSONException {
        if (response.errorBody() != null) {
            JSONObject jObjError = new JSONObject(response.errorBody().string());
            JSONArray errors = jObjError.getJSONArray("errors");
            for (int i = 0; i < errors.length(); i++) {
                JSONObject error = errors.getJSONObject(i);
                if (COUPON_BUSINESS_ERROR_STATUS.equals(error.getString("status"))
                        && COUPON_BUDGET_ERROR_CODE.equals(error.getString("code"))) {
                    throw new RemoteCouponBusinessException(error.getString("detail"));
                }
            }
        }

        throw new RemoteCouponException(
                MessageFormat.format("FAIL COUPON (status={0}) ...  detail=[{1}]",
                        response.code(), response.errorBody() != null ? response.errorBody().string() : ""
                ));
    }

    public void cancel(long mid, List<RemoteCouponUse> remoteCouponUseList) {
        log.info("coupon cancel ... mid={}, couponInfos={}", mid, remoteCouponUseList);
        call(remoteCouponApi.cancel(RemoteCouponUseRequest.create(mid, remoteCouponUseList)));
    }

    public List<RemoteCoupon> getCoupons(List<RemoteCouponRequest> requests) {
        if (CollectionUtils.isEmpty(requests)) {
            return Collections.emptyList();
        }
        RemoteResponse<List<RemoteCoupon>> response = call(remoteCouponApi.get(requests));
        return Optional.ofNullable(response.getData()).orElse(Collections.emptyList());
    }

    public Map<String, List<RemoteCoupon>> getProdCoupon(RemoteBenefitRequest request) {
        if (request == null || CollectionUtils.isEmpty(request.getBenefitForOrderByProdSetDtoList())) {
            return Collections.emptyMap();
        }
        RemoteResponse<Map<String, List<RemoteCoupon>>> response = call(remoteCouponApi.getProdCoupon(request));
        return Optional.ofNullable(response.getData()).orElse(Collections.emptyMap());
    }

    public Map<String, RemoteCoupon> getCartCoupons(RemoteBenefitRequest request) {
        if (request == null || CollectionUtils.isEmpty(request.getBenefitForOrderByProdSetDtoList())) {
            return Collections.emptyMap();
        }
        RemoteResponse<Map<String, RemoteCoupon>> response = call(remoteCouponApi.getCartCoupon(request));
        return Optional.ofNullable(response.getData()).orElse(Collections.emptyMap());
    }

    public Map<Long, String> validateProdCoupon(RemoteBenefitValidRequest request) {
        if (request == null) {
            return Collections.emptyMap();
        }
        RemoteResponse<Map<Long, String>> response = call(remoteCouponApi.validateProdCoupon(request));
        return Optional.ofNullable(response.getData()).orElse(Collections.emptyMap());
    }

    public Map<Long, String> validateShipCoupon(RemoteBenefitValidRequest request) {
        if (request == null) {
            return Collections.emptyMap();
        }
        RemoteResponse<Map<Long, String>> response = call(remoteCouponApi.validateShipCoupon(request));
        return Optional.ofNullable(response.getData()).orElse(Collections.emptyMap());
    }

    public Map<Long, String> validateCartCoupon(RemoteBenefitValidRequest request) {
        if (request == null) {
            return Collections.emptyMap();
        }
        RemoteResponse<Map<Long, String>> response = call(remoteCouponApi.validateCartCoupon(request));
        return Optional.ofNullable(response.getData()).orElse(Collections.emptyMap());
    }

    public void firstIssued(long mid, String paymentDt) {
        if (mid == 0 || StringUtils.isEmpty(paymentDt)) {
            return;
        }
        try {
            remoteExceptCouponApi.firstIssued(mid, paymentDt).execute();
        } catch (IOException e) {
            log.warn(e.getMessage(), e);
        }
    }

    public PurchaseResponse validateUserBuyDate(long mid, int nonPurchasePeriod) {
        RemoteResponse<PurchaseResponse> response = call(remoteCouponApi.validateUserBuyDate(mid, nonPurchasePeriod));
        return Optional.ofNullable(response.getData()).orElse(new PurchaseResponse());
    }

    //상품(제휴) 할인 정보 조회
    public Map<String, RemoteDiscount> getProdDiscount(RemoteBenefitRequest request) {
        if (request == null || CollectionUtils.isEmpty(request.getBenefitForOrderByProdSetDtoList())) {
            return Collections.emptyMap();
        }
        RemoteResponse<Map<String, RemoteDiscount>> response = call(remoteCouponApi.getProdDiscount(request));
        return Optional.ofNullable(response.getData()).orElse(Collections.emptyMap());
    }

    //카드사 할인 정보 조회
    public RemoteCardDiscount getCardDiscount(RemoteBenefitRequest request) {
        if (request == null || CollectionUtils.isEmpty(request.getBenefitForOrderByProdSetDtoList())) {
            return null;
        }
        RemoteResponse<RemoteCardDiscount> response = call(remoteCouponApi.getCardDiscount(request));
        return response.getData();
    }

    //상품(배송비, 제휴) 할인 유효성 체크
    public Map<Integer, String> validProdDiscount(RemoteBenefitValidRequest request) {
        if (request == null) {
            return Collections.emptyMap();
        }
        RemoteResponse<Map<Integer, String>> response = call(remoteCouponApi.validProdDiscount(request));
        return Optional.ofNullable(response.getData()).orElse(Collections.emptyMap());
    }

    //카드사 할인 유효성 체크
    public Map<Integer, Object> validCardDiscount(RemoteBenefitValidRequest request) {
        if (request == null) {
            return Collections.emptyMap();
        }
        RemoteResponse<Map<Integer, Object>> response = call(remoteCouponApi.validCardDiscount(request));
        return Optional.ofNullable(response.getData()).orElse(Collections.emptyMap());
    }

    //	할인 정보 조회
    public RemoteDiscount getDiscount(long discountNo) {
        if (discountNo <= 0) {
            return null;
        }
        RemoteResponse<RemoteDiscount> response = call(remoteCouponApi.getDiscount(discountNo));
        return response.getData();
    }

    private <T> T call(Call<T> call) {
        try {
            Response<T> response = call.execute();
            if (response.raw().isSuccessful()) {
                return response.body();
            }
            throw new RemoteCouponException(
                    MessageFormat.format("FAIL COUPON (status={0}) ...  detail=[{1}]",
                            response.code(), response.errorBody() != null ? response.errorBody().string() : ""
                    ));
        } catch (IOException e) {
            throw new RemoteCouponException(e);
        }
    }
}
