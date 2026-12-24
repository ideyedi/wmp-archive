package com.wemakeprice.escrow.support.user;

import com.wemakeprice.escrow.support.AbstractCall;
import com.wemakeprice.escrow.support.user.dto.User;
import com.wemakeprice.escrow.support.user.dto.UserResponse;
import okhttp3.ResponseBody;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import retrofit2.Response;

import java.io.IOException;
import java.util.Optional;

import static org.assertj.core.api.Java6Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class UserAdaptorTest {

    @InjectMocks
    private UserAdaptor userAdaptor;

    @Mock
    private RemoteUserApi userApi;

    @Test
    public void testGetUser() throws IOException {
        long mid = 12321111L;

        User expected = new User();
        given(userApi.getUserDetailV2(mid, "n")).willReturn(new AbstractCall<UserResponse>() {
            @Override
            public Response<UserResponse> execute() throws IOException {
                UserResponse userResponse = getUserResponse(expected);
                return Response.success(userResponse);
            }
        });

        Optional<User> user = userAdaptor.getUser(mid);

        assertThat(user.get()).isEqualTo(expected);
    }


    @Test
    public void testGetUser_slave() throws IOException {
        long mid = 12321111L;

        User expected = new User();
        given(userApi.getUserDetailV2(mid, "n")).willReturn(new AbstractCall<UserResponse>() {
            @Override
            public Response<UserResponse> execute() throws IOException {
                return Response.error(422, mock(ResponseBody.class));
            }
        });

        given(userApi.getUserDetailV2(mid, "n")).willReturn(new AbstractCall<UserResponse>() {
            @Override
            public Response<UserResponse> execute() throws IOException {
                UserResponse userResponse = getUserResponse(expected);
                return Response.success(userResponse);
            }
        });

        Optional<User> user = userAdaptor.getUser(mid);

        assertThat(user.get()).isEqualTo(expected);
    }

    @Test
    public void testGetUser_fail() throws IOException {
        long mid = 12321111L;
        given(userApi.getUserDetailV2(mid, "n")).willReturn(new AbstractCall<UserResponse>() {
            @Override
            public Response<UserResponse> execute() throws IOException {
                return Response.error(400, mock(ResponseBody.class));
            }
        });

        Optional<User> user = userAdaptor.getUser(mid);
        assertThat(user.isPresent()).isFalse();
    }

    @Test
    public void testGetUser_invalidMid() throws IOException {
        assertThat(userAdaptor.getUser(0L).isPresent()).isFalse();

        verify(userApi, never()).getUserDetailV2(any(), any());
    }

    private UserResponse getUserResponse(User expected) {
        UserResponse userResponse = new UserResponse();
        userResponse.setData(new UserResponse.Data());
        userResponse.getData().setUserDto(expected);
        return userResponse;
    }
}