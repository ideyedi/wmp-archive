package com.wemakeprice.escrow.support.user;

import com.wemakeprice.escrow.support.user.dto.User;
import com.wemakeprice.escrow.support.user.dto.UserResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import retrofit2.Call;
import retrofit2.Response;

import java.io.IOException;
import java.util.Optional;

@Slf4j
@Component
public class UserAdaptor {
    private static final String DEFAULT_MASKING = "n";

    @Autowired
    public RemoteUserApi userApi;

    public Optional<User> getUser(long mid) throws IOException {
        if (mid <= 0) {
            return Optional.empty();
        }
        return getUser(mid, DEFAULT_MASKING);
    }

    /**
     * 고객정보 조회
     */
    private Optional<User> getUser(long mid, String masking) throws IOException {

        Call<UserResponse> call = userApi.getUserDetailV2(mid, masking);
        Response<UserResponse> response = call.execute();
        if (response.raw().isSuccessful()) {
            return Optional.of(response.body().getUser());
        }

        return Optional.empty();
    }
}
