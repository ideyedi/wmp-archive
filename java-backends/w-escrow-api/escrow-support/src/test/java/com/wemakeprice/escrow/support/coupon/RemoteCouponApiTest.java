package com.wemakeprice.escrow.support.coupon;


import com.google.common.collect.Lists;
import com.wemakeprice.escrow.support.discount.RemoteDiscount;
import com.wemakeprice.escrow.support.dto.PurchaseResponse;
import com.wemakeprice.green.web.client.header.UserAgentType;
import org.assertj.core.api.Assertions;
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
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.assertj.core.api.Java6Assertions.assertThat;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = {RemoteCouponApi.class})
@Import(RemoteCouponConfiguration.class)
@ActiveProfiles("support")
@IfProfileValue(name = "spring.profiles.active", values = {"local"})
public class RemoteCouponApiTest {

    @Autowired
    private RemoteCouponApi remoteCouponApi;

    @Test
    public void getCoupons() throws IOException {
        Call<RemoteResponse<Map<String, List<RemoteCoupon>>>> call = remoteCouponApi.getProdCoupon(aBenefit());
        RemoteResponse<Map<String, List<RemoteCoupon>>> response = call.execute().body();
        assertThat(response).isNotNull();
        assertThat(response.getData().size()).isNotZero();
    }

    @Test
    public void getCartCoupon() throws IOException {
        Call<RemoteResponse<Map<String, RemoteCoupon>>> call = remoteCouponApi.getCartCoupon(aBenefit());
        RemoteResponse<Map<String, RemoteCoupon>> response = call.execute().body();
        assertThat(response).isNotNull();
        assertThat(response.getData().size()).isNotZero();
    }

    @Test
    public void validateProdCoupon() throws IOException {
        Call<RemoteResponse<Map<String, List<RemoteCoupon>>>> prodCall = remoteCouponApi.getProdCoupon(aBenefit());
        RemoteResponse<Map<String, List<RemoteCoupon>>> remoteResponse = prodCall.execute().body();

        RemoteBenefitValidRequest validRequest = new RemoteBenefitValidRequest();

        List<RemoteBenefitRequest> benefitRequests = remoteResponse.getData().get("100111391").stream()
                .filter(coupon -> RemoteCouponType.PRODUCT == coupon.getCouponType())
                .map(c -> {
                    RemoteBenefitRequest benefitRequest = aBenefit();

                    RemoteBenefitRequest request = new RemoteBenefitRequest();
                    request.setCouponNo(c.getCouponNo());
                    request.setMid(benefitRequest.getMid());
                    request.setIssueNo(c.getIssueNo());

                    request.setBenefitForOrderByProdSetDtoList(benefitRequest.getBenefitForOrderByProdSetDtoList());

                    return request;
                }).collect(Collectors.toList());

        validRequest.setBenefitForOrderSetDtoList(Lists.newArrayList(benefitRequests.stream().findFirst().get()));
        validRequest.setValidDtYn("N");
        validRequest.setMid(2017);
        validRequest.setAgentType(UserAgentType.PC);

        Call<RemoteResponse<Map<Long, String>>> validCall = remoteCouponApi.validateProdCoupon(validRequest);
        RemoteResponse<Map<Long, String>> response = validCall.execute().body();

        assertThat(response).isNotNull();
        assertThat("Y".equals(response.getData().get(0L))).isTrue();
    }

    @Test
    public void validateUserBuyDate() throws IOException {
        Call<RemoteResponse<PurchaseResponse>> call = remoteCouponApi.validateUserBuyDate(2017, 0);

        RemoteResponse<PurchaseResponse> response = call.execute().body();

        assertThat(response.getData()).isNotNull();
        assertThat(response.getData().getReturnCode()).isEqualTo("6602");
    }

    @Test
    public void getDiscountByDiscountNo() throws IOException {
        Call<RemoteResponse<RemoteDiscount>> call = remoteCouponApi.getDiscount(1);
        RemoteResponse<RemoteDiscount> response = call.execute().body();

        RemoteDiscount discount = response.getData();

        Assertions.assertThat(discount).isNotNull();
    }

    @Test
    public void getDiscount() throws IOException {
        Call<RemoteResponse<Map<String, RemoteDiscount>>> call = remoteCouponApi.getProdDiscount(aBenefit());
        RemoteResponse<Map<String, RemoteDiscount>> response = call.execute().body();
        assertThat(response).isNotNull();
        assertThat(response.getData().size()).isNotZero();
    }

    private RemoteBenefitRequest aBenefit() {
        RemoteBenefitRequest benefit = new RemoteBenefitRequest();
        benefit.setMid(2017);
        benefit.setAgentType(UserAgentType.PC);

        RemoteBenefitProd benefitProd = new RemoteBenefitProd();

        benefitProd.setProdNo(100111391);
        benefitProd.setLcate(1100063);
        benefitProd.setMcate(2000788);
        benefitProd.setScate(3007129);
        benefitProd.setDcate(4013178);

        benefit.setBenefitForOrderByProdSetDtoList(Arrays.asList(benefitProd));
        return benefit;
    }
}
