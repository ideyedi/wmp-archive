package com.wemakeprice.escrow.api.service.api;

import com.wemakeprice.escrow.api.service.benefit.order.ResponseResult;
import com.wemakeprice.escrow.common.dto.order.ResponseDto;
import com.wemakeprice.escrow.common.dto.stock.ProdSalesSumSetDto;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface DealApi {

    /**
     * 상품 판매된 수량 연동
     * - 마트상품 적용
     */
    @POST("/product/linkage/setProdSalesSum")
    Call<ResponseDto<ResponseResult>> setProdSalesSum(@Body ProdSalesSumSetDto prodSalesSumSetDto);
}
