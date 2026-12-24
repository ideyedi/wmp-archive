package com.wemakeprice.escrow.support.discount.charge;

import com.wemakeprice.escrow.support.discount.charge.dto.CardChargeDiscountInfo;
import com.wemakeprice.escrow.support.discount.charge.dto.ChargeDiscountResponse;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.IfProfileValue;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import retrofit2.Call;
import retrofit2.Response;

import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Java6Assertions.assertThat;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = {RemoteChargeDiscountApi.class})
@Import(ChargeDiscountConfiguration.class)
@ActiveProfiles("support")
@IfProfileValue(name = "spring.profiles.active", values = {"local"})
public class RemoteChargeDiscountApiTest {

    @Autowired
    private RemoteChargeDiscountApi remoteChargeDiscountApi;

    @Test
    public void getChargeDiscount() throws IOException {

        Call<ChargeDiscountResponse> responseCall = remoteChargeDiscountApi.getChargeDiscount(10000258L, "1000181");

        Response<ChargeDiscountResponse> execute = responseCall.execute();
        assertThat(execute.isSuccessful()).isTrue();

        ChargeDiscountResponse response = execute.body();
        List<CardChargeDiscountInfo> cardChargeDiscountInfoList = response.getData();

        assertThat(cardChargeDiscountInfoList).isNotEmpty();
//        assertThat(cardChargeDiscountInfoList.stream().findFirst().get().getCardCode()).isEqualTo("W160");
    }

    @Test
    public void getChargeDiscount_empty() throws IOException {

        Call<ChargeDiscountResponse> responseCall = remoteChargeDiscountApi.getChargeDiscount(123412351L, "1000181");

        Response<ChargeDiscountResponse> execute = responseCall.execute();
        assertThat(execute.isSuccessful()).isTrue();

        ChargeDiscountResponse response = execute.body();
        List<CardChargeDiscountInfo> cardChargeDiscountInfoList = response.getData();

        assertThat(cardChargeDiscountInfoList).isEmpty();
    }
}