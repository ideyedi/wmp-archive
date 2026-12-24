package com.wemakeprice.escrow.api.service.stock;

import com.google.common.collect.Lists;
import com.wemakeprice.escrow.api.mapper.order.MqMapper;
import com.wemakeprice.escrow.api.service.api.DealApi;
import com.wemakeprice.escrow.api.service.benefit.order.ResponseResult;
import com.wemakeprice.escrow.common.dto.claim.ClaimOrderCancelParam;
import com.wemakeprice.escrow.common.dto.order.ResponseDto;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.stock.ProdSalesSumSetDto;
import com.wemakeprice.escrow.common.dto.stock.PurchaseStock;
import com.wemakeprice.escrow.common.dto.stock.StockCancelRequest;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;
import retrofit2.Call;
import retrofit2.Response;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@AllArgsConstructor
public class StockServiceMartProduct implements StockService {

    private MqMapper mqMapper;
    private DealApi dealApi;

    @Override
    public boolean restore(StockCancelRequest stockCancelRequest) {
        List<Long> prodNoList = Lists.newArrayList();
        stockCancelRequest.getOrderProdList().forEach(
                orderProd -> {
                    List<OrderOpt> orderOptList = orderProd.getOrderOpt();
                    orderOptList.forEach(
                            orderOpt ->
                                    mqMapper.insertPurchaseStock(PurchaseStock.create(orderProd.getProdNo(), orderOpt.getOptNo(), orderOpt.getOptQty()), "-")
                    );
                    prodNoList.add(orderProd.getProdNo());
                });

        this.setProdSalesSum(prodNoList);
        return true;
    }

    @Override
    public boolean claimRestore(ClaimOrderCancelParam claimOrderCancelParam) {
        mqMapper.insertPurchaseStock(PurchaseStock.create(claimOrderCancelParam.getProdNo(), claimOrderCancelParam.getOptNo(), claimOrderCancelParam.getCancelQty()), "-");
        this.setProdSalesSum(Lists.newArrayList(claimOrderCancelParam.getProdNo()));

        return true;
    }

    @Override
    public boolean use(PaymentOrder paymentOrder) {
        List<Bundle> bundleList = paymentOrder.getBundleList();
        List<Long> prodNoList = Lists.newArrayList();
        bundleList.stream().flatMap(bundle -> bundle.getOrderProdList().stream()).forEach(
                orderProd -> {
                    orderProd.getOrderOpt().forEach(
                            orderOpt ->
                                    mqMapper.insertPurchaseStock(PurchaseStock.create(orderProd.getProdNo(), orderOpt.getOptNo(), orderOpt.getOptQty()), "+")
                    );
                    prodNoList.add(orderProd.getProdNo());

                });
        this.setProdSalesSum(prodNoList);
        return true;
    }

    private void setProdSalesSum(List<Long> prodNoList) {
        try {
            List<PurchaseStock> purchaseStockList = mqMapper.selectPurchaseStock(prodNoList);

            List<ProdSalesSumSetDto> prodSalesSumSetDtoList = purchaseStockList.stream()
                    .map(purchaseStock -> ProdSalesSumSetDto.create(purchaseStock.getProdNo(), purchaseStock.getPurchaseQty() < 1 ? 0 : purchaseStock.getPurchaseQty()))
                    .collect(Collectors.toList());

            for (ProdSalesSumSetDto prodSalesSumSetDto : prodSalesSumSetDtoList) {
                this.callProdSalesSum(prodSalesSumSetDto);
            }
        } catch (Exception e) {
            log.warn("setProdSalesSum fail", e);
        }
    }

    private void callProdSalesSum(ProdSalesSumSetDto prodSalesSumSetDto) {
        try {
            Call<ResponseDto<ResponseResult>> responseObjectCall = dealApi.setProdSalesSum(prodSalesSumSetDto);
            ResponseResult responseResult = execute(responseObjectCall);
            log.info("setProdSalesSum result [{}]", responseResult);
        } catch (Exception e) {
            log.warn("setProdSalesSum error [{}]", prodSalesSumSetDto);
        }
    }

    private static <T> T execute(@NotNull Call<ResponseDto<T>> call) throws IOException {
        Response<ResponseDto<T>> response = call.execute();
        return ResponseDto.toResponse(response);
    }
}
