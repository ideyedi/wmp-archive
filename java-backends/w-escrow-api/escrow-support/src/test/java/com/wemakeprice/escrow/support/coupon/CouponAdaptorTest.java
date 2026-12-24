package com.wemakeprice.escrow.support.coupon;

import com.wemakeprice.escrow.support.AbstractCall;
import okhttp3.MediaType;
import okhttp3.ResponseBody;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import retrofit2.Response;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class CouponAdaptorTest {
    @InjectMocks
    private CouponAdaptor couponAdaptor;

    @Mock
    private RemoteCouponApi remoteCouponApi;

    @Mock
    private RemoteExceptCouponApi remoteExceptCouponApi;

    private final long mid = 12;
    private final RemoteCouponUse remoteCouponUse = new RemoteCouponUse(0, 0L, 330L);

    @Test
    public void testUse() {
        given(remoteCouponApi.use(RemoteCouponUseRequest.create(mid, Lists.newArrayList(remoteCouponUse))))
                .willReturn(new AbstractCall<Void>() {
                    @Override
                    public Response<Void> execute() {
                        return Response.success(null);
                    }
                });

        couponAdaptor.use(mid, Lists.newArrayList(remoteCouponUse));

        verify(remoteCouponApi).use(any());
    }

    @Test
    public void testUse_fail() {
        given(remoteCouponApi.use(RemoteCouponUseRequest.create(mid, Lists.newArrayList(remoteCouponUse))))
                .willReturn(new AbstractCall<Void>() {
                    @Override
                    public Response<Void> execute() {
                        ResponseBody responseBody = ResponseBody.create(MediaType.parse("application/json"), "{\"errors\":[]}");
                        return Response.error(421, responseBody);
                    }
                });

        assertThatThrownBy(() -> couponAdaptor.use(mid, Lists.newArrayList(remoteCouponUse)))
                .isInstanceOf(RemoteCouponException.class)
                .hasNoCause();
    }

    @Test
    public void testUse_throw_IOException() {
        given(remoteCouponApi.use(RemoteCouponUseRequest.create(mid, Lists.newArrayList(remoteCouponUse))))
                .willReturn(new AbstractCall<Void>() {
                    @Override
                    public Response<Void> execute() throws IOException {
                        throw new IOException("IO");
                    }
                });

        assertThatThrownBy(() -> couponAdaptor.use(mid, Lists.newArrayList(remoteCouponUse)))
                .isInstanceOf(RemoteCouponException.class)
                .hasCauseInstanceOf(IOException.class);
    }

    @Test
    public void testCancel() {
        given(remoteCouponApi.cancel(RemoteCouponUseRequest.create(mid, Lists.newArrayList(remoteCouponUse))))
                .willReturn(new AbstractCall<Void>() {
                    @Override
                    public Response<Void> execute() {
                        return Response.success(null);
                    }
                });

        couponAdaptor.cancel(mid, Lists.newArrayList(remoteCouponUse));

        verify(remoteCouponApi).cancel(any());
    }

    @Test
    public void testGetCoupon() {
        List<RemoteCouponRequest> requests = Lists.newArrayList(new RemoteCouponRequest(2, 3L));
        List<RemoteCoupon> expectedResult = Lists.newArrayList(new RemoteCoupon());
        given(remoteCouponApi.get(requests))
                .willReturn(new AbstractCall<RemoteResponse<List<RemoteCoupon>>>() {
                    @Override
                    public Response<RemoteResponse<List<RemoteCoupon>>> execute() {
                        return Response.success(RemoteResponse.create(expectedResult));
                    }
                });

        assertThat(couponAdaptor.getCoupons(requests)).isEqualTo(expectedResult);
    }

    @Test
    public void testGetCoupon_emptyRequest() {
        List<RemoteCouponRequest> requests = Collections.emptyList();

        assertThat(couponAdaptor.getCoupons(requests)).isEmpty();

        verify(remoteCouponApi, never()).get(anyList());
    }

    @Test
    public void testFirstIssued() {
        long mid = 123;
        String paymentDt = "2020-11-06";

        given(remoteExceptCouponApi.firstIssued(mid, paymentDt)).willReturn(new AbstractCall<Void>() {
            @Override
            public Response<Void> execute() {
                return Response.success(null);
            }
        });

        couponAdaptor.firstIssued(mid, paymentDt);
        verify(remoteExceptCouponApi, timeout(5000)).firstIssued(mid, paymentDt);
    }
}