package com.wemakeprice.escrow.support.discount.charge;

import com.wemakeprice.escrow.support.discount.charge.dto.CardChargeDiscountInfo;
import com.wemakeprice.escrow.support.discount.charge.dto.ChargeDiscountResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import retrofit2.Call;
import retrofit2.Response;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Slf4j
@Component
@AllArgsConstructor
public class ChargeDiscountAdaptor {

    private RemoteChargeDiscountApi discountApi;

    public Optional<List<CardChargeDiscountInfo>> getChargeDiscount(long prodNo, String channelId) throws IOException {
        if (prodNo <= 0 || StringUtils.isBlank(channelId)) {
            return Optional.empty();
        }

        Call<ChargeDiscountResponse> call = discountApi.getChargeDiscount(prodNo, channelId);
        Response<ChargeDiscountResponse> response = call.execute();
        if (response.raw().isSuccessful()) {
            return Optional.ofNullable(response.body().getData());
        }
        return Optional.empty();
    }
}
