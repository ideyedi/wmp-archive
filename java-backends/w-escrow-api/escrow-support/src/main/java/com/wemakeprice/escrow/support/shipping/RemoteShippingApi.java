package com.wemakeprice.escrow.support.shipping;

import com.wemakeprice.escrow.support.CommonResponse;
import com.wemakeprice.escrow.support.shipping.dto.MonthAchievement;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface RemoteShippingApi {
    @GET("/order/month/achievement/{mid}")
    Call<CommonResponse<MonthAchievement>> getMonthlyAchievement(@Path("mid") Long mid, @Query("purchaseNo") int purchaseNo);
}