package com.wemakeprice.escrow.api.service.order.production;

import com.wemakeprice.escrow.api.util.AppPlatformUtils;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscount;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.order.production.PurchaseMart;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.util.EscrowMathUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.wemakeprice.escrow.common.Constants.CARD_RATE;
import static com.wemakeprice.escrow.common.Constants.SELLER_RATE;
import static com.wemakeprice.escrow.common.Constants.WMP_RATE;

/**
 * Created by we on 2017- 11- 29.
 */
@Service
@Slf4j
public class OrderLogicUtil {

    /**
     * Map에 있는 묶음단위 상품정보를 List형식으로 리턴한다.
     * @param prodMapApi
     * @param orderProdList
     * @return
     */
    public static List<Prod> getProdMapToProdList(Map<Long,Prod> prodMapApi, List<OrderProd> orderProdList) {
        List<Prod> prodList = new ArrayList<>();
        for (OrderProd orderProd : orderProdList) {
            Prod prod = prodMapApi.get(orderProd.getProdNo());
            prodList.add(prod);
        }
        return prodList;
    }


    /**
     * List에서 지정된 상품정보를 찾아서 Prod객체로 리턴한다.
     * @param prodNo
     * @param prodList
     * @return
     */
    public static Prod getProdDefault(long prodNo, List<Prod> prodList) {
        return prodList.stream().filter(prod -> prod.getBasic().getProdNo() == prodNo).findFirst().orElse(null);
    }


    /**
     * bundle별 상품 수량을 리턴한다.
     * @param bundle
     * @return
     */
    public static int selectOrderProdQty(Bundle bundle) {
        int orderProdQty = 0;
        for (OrderProd orderProd : bundle.getOrderProdList()) {
            for (OrderOpt orderOpt : orderProd.getOrderOpt()) {
                orderProdQty += orderOpt.getOptQty();
            }
        }
        return orderProdQty;
    }

    /**
     * 업체별 정수값 과 소수점이하값을 나눠서 리턴한다
     *
     */
    public static Map<String, Integer> rateDivision(long discountPrice, int rate, String rateSupport) {
        Map<String,Integer> rtnMap = new HashMap<>();
        BigDecimal percent = EscrowMathUtils.divide(EscrowMathUtils.intToBigDecimal(rate),EscrowMathUtils.intToBigDecimal(100));
        BigDecimal result = EscrowMathUtils.multiply(EscrowMathUtils.longToBigDecimal(discountPrice),percent);
        String zeroUp = EscrowMathUtils.toBeforeDecimalPointString(result);
        String zeroDown = EscrowMathUtils.toAfterDecimalPointString(result);
        Integer upValue = EscrowMathUtils.stringToBigDecimal(zeroUp).intValue();
        Integer downValue = EscrowMathUtils.stringToBigDecimal(zeroDown).intValue();

        rtnMap.put("UP",upValue);
        rtnMap.put("DOWN",downValue);

        return rtnMap;
    }


    /**
     * 쿠폰 / 할인 분담설정시 나머지 금액 적용대상 업체 리턴
     * 1. 할인율이 동일할경우 우선순위
     * 위메프 > 카드사 > 판매자
     * 2. 할인율이 다를경우는 할인율이 높은곳
     * @param wmpRate
     * @param selRate
     * @param cardRate
     * @return
     */
    public static String rateMaxSupport(int wmpRate, int selRate, int cardRate) {
        String rtnStr;
        if (wmpRate == selRate && cardRate == 0) {
            return WMP_RATE;
        } else if (wmpRate == cardRate && selRate == 0) {
            return WMP_RATE;
        } else if (cardRate == selRate && wmpRate == 0) {
            return CARD_RATE;
        }

        if (wmpRate > selRate ) {
            if (wmpRate > cardRate) {
                rtnStr = WMP_RATE;
            } else {
                rtnStr = CARD_RATE;
            }
        } else if (selRate > cardRate){
            rtnStr = SELLER_RATE;
        } else {
            rtnStr = CARD_RATE;
        }
        return rtnStr;
    }

    /**
     * 차등수량배송비 계산
     * @param originQty
     * @param diffCount
     * @param shipFee
     * @return
     */
    public static long diffShipFee(long originQty, int diffCount, long shipFee) {
        long diffQuota = originQty / diffCount;
        long diffRemain = originQty % diffCount;

        if (diffRemain == 0) {
            return (shipFee * diffQuota);
        } else {
            return shipFee + (shipFee * diffQuota);
        }
    }

    /**
     * 쿠폰 / 즉시할인 분배율에 따른 할인가격을 분배한다.
     * @param discountPrice
     * @param wmpRate
     * @param sellerRate
     * @param cardRate
     * @param orderDiscount
     * @throws Exception
     */
    public static void couponDiscountRateDivision(long discountPrice, int wmpRate, int sellerRate, int cardRate, OrderDiscount orderDiscount) {
        Map<String, Integer> wmpMap = rateDivision(discountPrice, wmpRate, WMP_RATE);
        Map<String, Integer> sellerMap = rateDivision(discountPrice, sellerRate, SELLER_RATE);
        Map<String, Integer> cardMap = rateDivision(discountPrice, cardRate, CARD_RATE);

        int wmpUp = wmpMap.get("UP");
        int wmpDown = wmpMap.get("DOWN");
        int sellerUp = sellerMap.get("UP");
        int sellerDown = sellerMap.get("DOWN");
        int cardUp = cardMap.get("UP");
        int cardDown = cardMap.get("DOWN");

        BigDecimal downSum = EscrowMathUtils.add(EscrowMathUtils.intToBigDecimal(wmpDown),EscrowMathUtils.intToBigDecimal(sellerDown));
        downSum = EscrowMathUtils.add(downSum,EscrowMathUtils.intToBigDecimal(cardDown));
        int lastSum = downSum.intValue() / 100;
        String plusSupport = rateMaxSupport(wmpRate, sellerRate, cardRate);

        switch (plusSupport) {
            case WMP_RATE :
                wmpUp += lastSum;
                break;
            case SELLER_RATE :
                sellerUp += lastSum;
                break;
            case CARD_RATE :
                cardUp += lastSum;
                break;
        }

        orderDiscount.setWmpChargePrice(wmpUp);
        orderDiscount.setSellerChargePrice(sellerUp);
        orderDiscount.setCardChargePrice(cardUp);

    }

    /**
     * 상품에 옵션구매수량 합계
     * OrderProd에 있는 Qty를 사용해도 됨.
     * @param orderOptList
     * @return
     */
    public static int selectOrderOptQty(List<OrderOpt> orderOptList) {
        return orderOptList.stream().mapToInt(OrderOpt::getOptQty).sum();
    }


    /**
     * 위메프 DB용 앱 이름조회
     *
     * @return String
     */
    public static String getAppName() {
        return AppPlatformUtils.getAppPlatform().getSaveDBAppName();
    }

    /**
     * 위메프 DB용 주문 유형
     *
     * @return String
     */
    public static String getOrderType(PurchaseMart purchaseMart) {
        return AppPlatformUtils.getAppPlatform().getOrderType(purchaseMart);
    }

}
