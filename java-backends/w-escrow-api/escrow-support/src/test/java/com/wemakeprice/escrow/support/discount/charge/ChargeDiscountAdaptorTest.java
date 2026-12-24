package com.wemakeprice.escrow.support.discount.charge;

import com.wemakeprice.escrow.support.AbstractCall;
import com.wemakeprice.escrow.support.discount.charge.dto.CardChargeDiscountInfo;
import com.wemakeprice.escrow.support.discount.charge.dto.ChargeDiscountResponse;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import retrofit2.Response;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class ChargeDiscountAdaptorTest {

    @InjectMocks
    private ChargeDiscountAdaptor chargeDiscountAdaptor;

    @Mock
    private RemoteChargeDiscountApi remoteChargeDiscountApi;

    @Test
    public void getChargeDiscount() throws IOException {

        given(remoteChargeDiscountApi.getChargeDiscount(10000258L, "1000181")).willReturn(new AbstractCall<ChargeDiscountResponse>() {
            @Override
            public Response<ChargeDiscountResponse> execute() {
                return Response.success(aDiscountResponse());
            }
        });

        Optional<List<CardChargeDiscountInfo>> response = chargeDiscountAdaptor.getChargeDiscount(10000258L, "1000181");

        List<CardChargeDiscountInfo> cardChargeDiscountInfoList = response.orElse(null);

        assertThat(cardChargeDiscountInfoList).isNotNull();
        assertThat(cardChargeDiscountInfoList.stream().findFirst().get().getCardCode()).isEqualTo("W010");
    }

    @Test
    public void getChargeDiscount_empty() throws IOException {

        given(remoteChargeDiscountApi.getChargeDiscount(12341234L, "99999")).willReturn(new AbstractCall<ChargeDiscountResponse>() {
            @Override
            public Response<ChargeDiscountResponse> execute() {
                return Response.success(new ChargeDiscountResponse());
            }
        });

        Optional<List<CardChargeDiscountInfo>> response = chargeDiscountAdaptor.getChargeDiscount(12341234L, "99999");

        List<CardChargeDiscountInfo> cardChargeDiscountInfoList = response.orElse(null);

        assertThat(cardChargeDiscountInfoList).isNull();
    }



    private ChargeDiscountResponse aDiscountResponse() {

        ChargeDiscountResponse chargeDiscountResponse = new ChargeDiscountResponse();

        chargeDiscountResponse.setData(
                Arrays.asList(
                        CardChargeDiscountInfo.create("RATE", 100, "W010", "KB국민카드", "INICIS", "wmp0000021", 0, 0)
                )
        );

        return chargeDiscountResponse;
    }
}