package com.wemakeprice.escrow.support.vertical.benefit;

import com.wemakeprice.escrow.support.coupon.RemoteBenefitValidRequest;
import com.wemakeprice.escrow.support.coupon.RemoteCouponBusinessException;
import com.wemakeprice.escrow.support.coupon.RemoteCouponException;
import com.wemakeprice.escrow.support.coupon.RemoteCouponUse;
import com.wemakeprice.escrow.support.coupon.RemoteCouponUseRequest;
import com.wemakeprice.escrow.support.coupon.RemoteResponse;
import com.wemakeprice.escrow.support.vertical.RemoteVerticalException;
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
import retrofit2.Call;
import retrofit2.Response;

@Slf4j
@RequiredArgsConstructor
@Component
public class VBenefitAdaptor {

    private final RemoteVBenefitApi remoteVBenefitApi;

    private static final String COUPON_BUSINESS_ERROR_STATUS = "422";
    private static final String COUPON_BUDGET_ERROR_CODE = "5019";

    public void use(long mid, List<RemoteCouponUse> remoteCouponUseList) {
        log.info("v-coupon use ... mid={}, couponInfos={}", mid, remoteCouponUseList);
        Call<Void> call = remoteVBenefitApi.use(RemoteCouponUseRequest.create(mid, remoteCouponUseList));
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
            MessageFormat.format("FAIL V-COUPON (status={0}) ...  detail=[{1}]",
                response.code(), response.errorBody() != null ? response.errorBody().string() : ""
            ));
    }

    public void cancel(long mid, List<RemoteCouponUse> remoteCouponUseList) {
        log.info("v-coupon cancel ... mid={}, couponInfos={}", mid, remoteCouponUseList);
        call(remoteVBenefitApi.cancel(RemoteCouponUseRequest.create(mid, remoteCouponUseList)));
    }

    public Map<Long, String> validateProdCoupon(RemoteBenefitValidRequest request) {
        if (request == null) {
            return Collections.emptyMap();
        }
        RemoteResponse<Map<Long, String>> response = call(remoteVBenefitApi.validateProdCoupon(request));
        return Optional.ofNullable(response.getData()).orElse(Collections.emptyMap());
    }

    public Map<Long, String> validateShipCoupon(RemoteBenefitValidRequest request) {
        if (request == null) {
            return Collections.emptyMap();
        }
        RemoteResponse<Map<Long, String>> response = call(remoteVBenefitApi.validateShipCoupon(request));
        return Optional.ofNullable(response.getData()).orElse(Collections.emptyMap());
    }

    public Map<Long, String> validateCartCoupon(RemoteBenefitValidRequest request) {
        if (request == null) {
            return Collections.emptyMap();
        }
        RemoteResponse<Map<Long, String>> response = call(remoteVBenefitApi.validateCartCoupon(request));
        return Optional.ofNullable(response.getData()).orElse(Collections.emptyMap());
    }

    private <T> T call(Call<T> call) {
        try {
            Response<T> response = call.execute();
            if (response.raw().isSuccessful()) {
                return response.body();
            }

            throw new RemoteVerticalException(
                MessageFormat.format("FAIL V-COUPON (status={0}) ...  detail=[{1}]",
                    response.code(), response.errorBody() != null ? response.errorBody().string() : ""
                ));
        } catch (IOException e) {
            log.error(e.getMessage(), e);
            throw new RemoteVerticalException(e);
        }
    }
}
