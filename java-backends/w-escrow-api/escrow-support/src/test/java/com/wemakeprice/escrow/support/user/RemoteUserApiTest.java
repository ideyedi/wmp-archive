package com.wemakeprice.escrow.support.user;

import com.wemakeprice.escrow.support.user.dto.UserResponse;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.IfProfileValue;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import retrofit2.Call;

import java.io.IOException;

import static org.assertj.core.api.Java6Assertions.assertThat;


@RunWith(SpringRunner.class)
@SpringBootTest(classes = {RemoteUserApi.class})
@Import(UserConfiguration.class)
@ActiveProfiles("support")
@IfProfileValue(name = "spring.profiles.active", values = {"local"})
public class RemoteUserApiTest {

    @Autowired
    private RemoteUserApi remoteUserApi;

    @Test
    public void testGetUser() throws IOException {
        Call<UserResponse> call = remoteUserApi.getUserDetailV2(2004L, "n");
        UserResponse result = call.execute().body();
        assertThat(result).isNotNull();
        assertThat(result.getUser().getMid()).isEqualTo(2004L);
    }
}