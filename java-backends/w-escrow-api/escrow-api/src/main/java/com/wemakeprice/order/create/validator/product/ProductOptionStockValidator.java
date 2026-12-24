package com.wemakeprice.order.create.validator.product;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.mapper.order.CartMapper;
import com.wemakeprice.escrow.api.service.order.product.DataProcessService;
import com.wemakeprice.escrow.api.service.order.production.OrderCreateParamSet;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.api.service.stock.item.StockStatus;
import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.dto.stock.StockBuy;
import com.wemakeprice.escrow.common.dto.stock.StockSell;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@AllArgsConstructor
public class ProductOptionStockValidator {

    private DataProcessService dataProcessService;
    private CartMapper cartMapper;
    private OrderCreateParamSet orderCreateParamSet;

    public void validateAndInsert(OrderRequest orderRequest) {
        for (OrderProd orderProd : orderRequest.getOrderProds()) {
            Prod prod = orderRequest.getProduct(orderProd.getProdNo());
            this.validateAndInsert(orderProd, prod);
        }
    }

    private void validateAndInsert(OrderProd orderProd, Prod prod) {
        if (prod.isMartProduct()) {
            return;
        }
        for (OrderOpt orderOpt : orderProd.getOrderOpt()) {
            this.validateAndInsert(orderOpt, orderProd);
        }
    }

    /**
     * 재고확인
     */
    private void validateAndInsert(OrderOpt orderOpt, OrderProd orderProd) {
        long prodNo = orderProd.getProdNo();
        StockSell stockSell = dataProcessService.stockCheck(prodNo, orderOpt.getOptNo());
        orderOpt.setStockSell(stockSell);

        /** 재고조회정보가 없을경우 Exception처리 **/
        if (stockSell == null || stockSell.getSellQty() < 1) {
            log.info("stockSell empty or stockSell.getSellQty zero.");
            throw InvalidRequestParameterException.create(EscrowApiResult.NOT_SALE);
        }

        /** 최초재고 < 구매수량 작을경우 Exception처리 **/
        if (stockSell.getSellQty() < orderOpt.getOptQty()) {
            this.cartQtyChange(orderOpt.getCartNo(), orderOpt.getCartSeq(), stockSell.getRemainQty());
            log.info("stockSell.getSellQty: {}, buyQty: {}", stockSell.getSellQty(), orderOpt.getOptQty());
            throw InvalidRequestParameterException.create(EscrowApiResult.NOT_REMAIN_AMOUNT);
        }
        // 기존구매한재고수량 + 현재구매수량 > 전체판매재고수량보다 많을경우 Exception처리
        /**
         *  2018.02.07
         * 성능테스트 안정화를 위하여 stock_buy Table sum하는 쿼리를 주석 처리 하고
         *  stock_sell Table에 있는 remain_qty로 구매재고를 구하게 변경한다.
         *  2018.11.09
         *  재고체크방식을 SUM방식으로 다시 변경함.
         *  재고부족으로 구매불가시 장바구니수량 변경 로직 삭제
         */
        int sumBuy = dataProcessService.selectStockBuySumCount(stockSell.getStockSellNo());
        if ((sumBuy + orderOpt.getOptQty()) > stockSell.getSellQty()) {
            throw InvalidRequestParameterException.create(EscrowApiResult.NOT_REMAIN_AMOUNT);
        }

        StockBuy stockBuy = orderCreateParamSet.createStockBuy(stockSell.getStockSellNo(), orderOpt.getOptQty(), StockStatus.INIT.getCode()
            , "Y", DateTimeUtils.getToday(), DateTimeUtils.getToday());
        orderOpt.setStockBuy(stockBuy);
        orderOpt.setSumBuyQty(sumBuy);

        dataProcessService.createStockBuy(orderOpt.getStockBuy());
        //가차감재고 생성 후 stock_buy_no Key값을 해당 Option에 저장
        orderOpt.setStockBuyNo(orderOpt.getStockBuy().getStockBuyNo());
    }


    /**
     * 장바구니 구매 수량을 남은 재고수량을 변경처리 한다.
     */
    private void cartQtyChange(long cartNo, long cartSeq, int remainQty) {
        // 남은 재고수량으로 장바구니 수량을 변경처리 한다.
        CartOptionSave cartOptionSave = new CartOptionSave();
        cartOptionSave.setCartSeq(cartSeq);
        cartMapper.updateCartStockCount(cartNo, cartOptionSave, remainQty);
    }
}
