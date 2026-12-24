package com.wemakeprice.escrow.api.service.order.production;

import com.google.common.collect.ImmutableList;
import com.wemakeprice.escrow.api.service.order.product.DataProcessService;
import com.wemakeprice.escrow.common.dto.order.BusinessDay;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.wemakeprice.escrow.common.Constants.N;
import static com.wemakeprice.escrow.common.Constants.Y;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_PROD_TYPE_E;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_PROD_TYPE_L;

@Slf4j
@Service
public class OrderDateProcess {

    @Autowired
    public DataProcessService dataProcessService;

    private static final List<String> NO_SHIPPING_PROD_TYPES = ImmutableList.of(ORDER_PROD_PROD_TYPE_E, ORDER_PROD_PROD_TYPE_L);

    public String getOriginShipDt(Bundle bundle) {
        // 모객진행중 은 발송기한 일자를 넣지 않는다. && 티켓상품이 아닌경우
        boolean containTicket = bundle.getOrderProdList().stream().anyMatch(p -> NO_SHIPPING_PROD_TYPES.contains(p.getProdType()));
        if (containTicket) {
            return null;
        }
        // 발송일자 업데이트
        int releaseTime = bundle.getReleaseTime() != null ? bundle.getReleaseTime() : 0;

        String wasOrderDt = DateTimeUtils.getToday();
        return selectOriginShipDt(bundle.getReleaseDay(), releaseTime, bundle.getHolidayExceptionYn(), wasOrderDt);
    }

    /**
     * 상품별 발송기한 일자 조회
     * 출고기한이 1일일경우는 출고시간이 해당 was시간보다 이후일경우는 +1일을 한다.
     * 영업일 function에서는 시간 개념은 없음
     *
     * @param releaseDay
     * @param releaseTime
     * @param holidayExceptionYn
     * @return
     */
    public String selectOriginShipDt(int releaseDay, int releaseTime, String holidayExceptionYn, String wasOrderDt) {
        String holidayYn = N;       //주말공휴일제외(Y:제외,N:포함)
        String deliveryYn = N;      //출고불가제외여부(Y:제외,N:포함)
        String accountYn = N;       //정상불가제외여부(Y:제외,N:포함) 주문에서는 미사용 항상 N임.
        String ignorePrevYn = N;    //전일제외여부(Y:제외,N:포함)
        String originShipDt = "";
        //출고일이 미정(-1)일 경우 배송예정일을 빈값으로 둔다
        if (releaseDay >= 0) {
            //출고기한이 1일일경우 출고시간이 지날경우 출고기한을 +1일 한다.
            if (releaseDay == 1) {
                //상품API에서 시간개념이 1~24시로 되어 있음 24시는 00시임.
                if (releaseTime == 24) {
                    releaseTime = 0;
                }
                int nowReleaseTime = Integer.parseInt(DateTimeUtils.parseDate(DateTimeUtils.parseDate(wasOrderDt, DateTimeUtils.LONG_DATE_TIME), DateTimeUtils.HOUR_TIME));
                if (nowReleaseTime >= releaseTime) {
                    releaseDay++;
                }
            }
            //주말,공휴일제외
            if (holidayExceptionYn.equals(Y)) {
                holidayYn = Y;
                deliveryYn = Y;
                //주말,공휴일제외 및 전일제외
            } else if (holidayExceptionYn.equals("A")) {
                holidayYn = Y;
                deliveryYn = Y;
                ignorePrevYn = Y;
            }
            //영업일계산 function은 0을 당일로 하고, 상품API는 1일을 당일로 하고 있음.
            releaseDay--;
            // 배송예정일 로직
            originShipDt = getOrderShipDate(DateTimeUtils.getTodayBasicFormat(), releaseDay, holidayYn, deliveryYn, accountYn, ignorePrevYn);
        } else {
            originShipDt = null;
        }

        return originShipDt;
    }

    /**
     * 배송예정일, 영업일 조회
     * - 비영업일을 조회하여 해당 일자가 영업일인지 확인한다.
     * - 추가 일자가 음수, 0, 양수일 경우를 모두 고려하여 계산한다.
     *
     * @param today
     * @param releaseDay
     * @param holidayYn
     * @param nonDeliveryYn
     * @param nonSettleYn
     * @param ignorePrevYn
     * @return
     */
    public String getOrderShipDate(String today, int releaseDay, String holidayYn, String nonDeliveryYn, String nonSettleYn, String ignorePrevYn) {
        List<BusinessDay> businessDayList = dataProcessService.selectBusinessDayList(today, releaseDay);

        // 유형에 따라 필터링하여 비영업일을 구한다.
        BusinessDayPredicate predicate = BusinessDayType.of(holidayYn + nonDeliveryYn + nonSettleYn).getBusinessDayPredicate();
        Set<LocalDate> nonBusinessDays = findNonBusinessDays(businessDayList, predicate);

        LocalDate shipDate = calculateShipDate(nonBusinessDays, today, releaseDay);

        // 마이너스 일자의 경우 전일 제외를 계산하지 않는다.
        if("Y".equalsIgnoreCase(ignorePrevYn) && releaseDay >= 0){
            shipDate = calculateShipDateForIgnorePrevDay(nonBusinessDays, shipDate);
        }

        // TODO 모니터링 후 이상 없을 시 전환: 관련 코드 제거
        String shipDateStr = shipDate.toString() + " 23:59:59.0";
        String shipDateTmp = dataProcessService.selectDelayShipDate(today, releaseDay, holidayYn, nonDeliveryYn, nonSettleYn, ignorePrevYn);
        if(!shipDateStr.equals(shipDateTmp)){
            StringBuilder sb = new StringBuilder();
            sb.append(today).append(", ").append(releaseDay).append(", ").append(holidayYn).append(nonDeliveryYn).append(nonSettleYn).append(ignorePrevYn);
            log.warn("배송예정일이 다릅니다. old : {}, new : {}, 조건 : {}", shipDateTmp, shipDateStr, sb.toString());
            shipDateStr = shipDateTmp;
        }

        return shipDateStr;
    }

    /**
     * 배송 예정일을 계산
     *
     * @param nonBusinessDays
     * @param today
     * @param releaseDay
     * @return
     */
    public LocalDate calculateShipDate(Set<LocalDate> nonBusinessDays, String today, int releaseDay){
        // date format  yyyyMMdd
        today = today.replaceAll("-","");
        LocalDate baseDate = LocalDate.parse(today, DateTimeFormatter.ofPattern("yyyyMMdd"));
        LocalDate shipDate;

        int increment = (releaseDay < 0) ? -1 : 1;
        int addDays = (releaseDay == 0) ? 0 : increment;
        releaseDay = (releaseDay == 0) ? 1 : Math.abs(releaseDay);

        do {
            shipDate = baseDate.plusDays(addDays);

            if (!nonBusinessDays.contains(shipDate)) {
                releaseDay--;
            }

            addDays += increment;
        } while (releaseDay > 0);

        return shipDate;
    }

    /**
     * 전일 제외일 때 배송일 다음 일자가 비영업일인지 확인
     *
     * @param nonBusinessDays
     * @param shipDate
     * @return
     */
    public LocalDate calculateShipDateForIgnorePrevDay(Set<LocalDate> nonBusinessDays, LocalDate shipDate){
        LocalDate nextDay = shipDate.plusDays(1);

        if(nonBusinessDays.contains(nextDay)){
            while (nonBusinessDays.contains(shipDate) || nonBusinessDays.contains(nextDay)){
                shipDate = nextDay;
                nextDay = shipDate.plusDays(1);
            }
        }
        return shipDate;
    }

    public Set<LocalDate> findNonBusinessDays(List<BusinessDay> businessDayList, BusinessDayPredicate predicate){
        return businessDayList.stream()
                .filter(b -> predicate.isNonBusinessDay(b.getHolidayYn(), b.getNonDeliveryYn(), b.getNonSettleYn()))
                .map(BusinessDay::getBusinessDay)
                .map(LocalDate::parse)
                .collect(Collectors.toSet());
    }
}