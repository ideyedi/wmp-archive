package com.wemakeprice.escrow.support.user;

import com.wemakeprice.escrow.support.user.dto.UserResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface RemoteUserApi {
    @GET("/common/find/user/detail/{mid}/ship")
    Call<UserResponse> getUserDetailV2(@Path("mid") Long mid, @Query("masking") String masking);
}