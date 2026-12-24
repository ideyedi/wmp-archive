package com.wemakeprice.escrow.api.service.api;

import com.wemakeprice.escrow.api.config.api.DealApiConfig;
import com.wemakeprice.escrow.api.service.benefit.order.ResponseResult;
import com.wemakeprice.escrow.common.dto.order.ResponseDto;
import com.wemakeprice.escrow.common.dto.stock.ProdSalesSumSetDto;
import com.wemakeprice.green.web.client.ResourceRouteConfigure;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.IfProfileValue;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import retrofit2.Call;

import static org.assertj.core.api.Assertions.assertThat;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = {DealApi.class})
@Import({DealApiConfig.class, ResourceRouteConfigure.class})
@EnableAutoConfiguration
@ActiveProfiles(profiles = {"local"})
@IfProfileValue(name = "spring.profiles.active", values = {"dev", "local", "test"})
public class DealApiTest {

    @Autowired
    private DealApi dealApi;

    @Test
    public void testDealApi() throws Exception {
        Call<ResponseDto<ResponseResult>> result = dealApi.setProdSalesSum(ProdSalesSumSetDto.create(1234567890, 5));
        ResponseResult responseResult = ResponseDto.toResponse(result.execute());

        assertThat(responseResult.getReturnCode()).isEqualTo("0");
        assertThat(responseResult.getReturnMsg()).isEqualTo("상품 총 판매된 수량 연동 성공!");
    }
}