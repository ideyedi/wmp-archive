package com.wemakeprice.escrow.support.shipping;

import com.wemakeprice.escrow.support.CommonResponse;
import com.wemakeprice.escrow.support.ResponseUtils;
import com.wemakeprice.escrow.support.shipping.dto.MonthAchievement;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import retrofit2.Call;
import retrofit2.Response;

import java.io.IOException;
import java.util.Optional;

@Slf4j
@Component
public class ShippingAdaptor {

    @Autowired
    private RemoteShippingApi shippingApi;

    public Optional<MonthAchievement> getMonthlyAchievement(long mid, int purchaseNo) throws IOException {
        if (mid <= 0) {
            return Optional.empty();
        }
        Call<CommonResponse<MonthAchievement>> call = shippingApi.getMonthlyAchievement(mid, purchaseNo);
        Response<CommonResponse<MonthAchievement>> response = call.execute();
        return ResponseUtils.ofOptional(response);
    }
}
