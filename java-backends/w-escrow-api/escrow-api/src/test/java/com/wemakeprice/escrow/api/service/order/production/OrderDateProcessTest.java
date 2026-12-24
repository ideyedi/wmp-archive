package com.wemakeprice.escrow.api.service.order.production;

import com.wemakeprice.escrow.common.dto.order.BusinessDay;
import org.jetbrains.annotations.NotNull;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.runners.MockitoJUnitRunner;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@RunWith(MockitoJUnitRunner.class)
public class OrderDateProcessTest {

    @InjectMocks
    private OrderDateProcess orderDateProcess;

    @NotNull
    public List<BusinessDay> getBusinessDayList(){
        List<BusinessDay> businessDayList = new ArrayList<>();
        businessDayList.add(new BusinessDay("2018-03-03","Y","Y","Y"));
        businessDayList.add(new BusinessDay("2018-03-04","Y","Y","Y"));
        businessDayList.add(new BusinessDay("2018-03-05","N","Y","N"));
        businessDayList.add(new BusinessDay("2018-03-06","N","Y","N"));
        businessDayList.add(new BusinessDay("2018-03-07","N","Y","Y"));
        businessDayList.add(new BusinessDay("2018-03-08","N","N","Y"));
        businessDayList.add(new BusinessDay("2018-03-09","Y","Y","Y"));
        businessDayList.add(new BusinessDay("2018-03-10","Y","Y","Y"));
        businessDayList.add(new BusinessDay("2018-03-11","Y","Y","Y"));

        return businessDayList;
    }

    @Test
    public void 배송일계산_영업일기준_휴일제외_추가일자_없을때(){
        //given
        BusinessDayType businessDayType = BusinessDayType.YNN;
        BusinessDayPredicate predicate = businessDayType.getBusinessDayPredicate();
        List<BusinessDay> businessDayList = getBusinessDayList();
        Set<LocalDate> nonBusinessDays = orderDateProcess.findNonBusinessDays(businessDayList, predicate);

        //when
        LocalDate shipDate = orderDateProcess.calculateShipDate(nonBusinessDays, "20180302", 0);

        //then
        assertThat(shipDate.toString()).isEqualTo("2018-03-02");
    }

    @Test
    public void 배송일계산_영업일기준_휴일제외_추가일자_있을때(){
        //given
        BusinessDayType businessDayType = BusinessDayType.YNN;
        BusinessDayPredicate predicate = businessDayType.getBusinessDayPredicate();
        List<BusinessDay> businessDayList = getBusinessDayList();
        Set<LocalDate> nonBusinessDays = orderDateProcess.findNonBusinessDays(businessDayList, predicate);

        //when
        LocalDate shipDate = orderDateProcess.calculateShipDate(nonBusinessDays, "20180302", 1);

        //then
        assertThat(shipDate.toString()).isEqualTo("2018-03-05");
    }

    @Test
    public void 배송일계산_비영업일기준_휴일제외_추가일자_없을때(){
        //given
        BusinessDayType businessDayType = BusinessDayType.YNN;
        BusinessDayPredicate predicate = businessDayType.getBusinessDayPredicate();
        List<BusinessDay> businessDayList = getBusinessDayList();
        Set<LocalDate> nonBusinessDays = orderDateProcess.findNonBusinessDays(businessDayList, predicate);

        //when
        LocalDate shipDate = orderDateProcess.calculateShipDate(nonBusinessDays, "20180303", 0);

        //then
        assertThat(shipDate.toString()).isEqualTo("2018-03-05");
    }

    @Test
    public void 배송일계산_비영업일기준_휴일제외_추가일자_있을때(){
        //given
        BusinessDayType businessDayType = BusinessDayType.YNN;
        BusinessDayPredicate predicate = businessDayType.getBusinessDayPredicate();
        List<BusinessDay> businessDayList = getBusinessDayList();
        Set<LocalDate> nonBusinessDays = orderDateProcess.findNonBusinessDays(businessDayList, predicate);

        //when
        LocalDate shipDate = orderDateProcess.calculateShipDate(nonBusinessDays, "20180303", 1);

        //then
        assertThat(shipDate.toString()).isEqualTo("2018-03-05");
    }

    @Test
    public void 배송일계산_출고불가제외(){
        //given
        BusinessDayType businessDayType = BusinessDayType.NYN;
        BusinessDayPredicate predicate = businessDayType.getBusinessDayPredicate();
        List<BusinessDay> businessDayList = getBusinessDayList();
        Set<LocalDate> nonBusinessDays = orderDateProcess.findNonBusinessDays(businessDayList, predicate);

        //when
        LocalDate shipDate = orderDateProcess.calculateShipDate(nonBusinessDays, "20180305", 1);

        //then
        assertThat(shipDate.toString()).isEqualTo("2018-03-07");
    }

    @Test
    public void 배송일계산_정산불가제외(){
        //given
        BusinessDayType businessDayType = BusinessDayType.NNY;
        BusinessDayPredicate predicate = businessDayType.getBusinessDayPredicate();
        List<BusinessDay> businessDayList = getBusinessDayList();
        Set<LocalDate> nonBusinessDays = orderDateProcess.findNonBusinessDays(businessDayList, predicate);

        //when
        LocalDate shipDate = orderDateProcess.calculateShipDate(nonBusinessDays, "20180308", 1);

        //then
        assertThat(shipDate.toString()).isEqualTo("2018-03-09");
    }

    @Test
    public void 배송일계산_출고정산불가제외(){
        //given
        BusinessDayType businessDayType = BusinessDayType.NYY;
        BusinessDayPredicate predicate = businessDayType.getBusinessDayPredicate();
        List<BusinessDay> businessDayList = getBusinessDayList();
        Set<LocalDate> nonBusinessDays = orderDateProcess.findNonBusinessDays(businessDayList, predicate);

        //when
        LocalDate shipDate = orderDateProcess.calculateShipDate(nonBusinessDays, "20180306", 1);

        //then
        assertThat(shipDate.toString()).isEqualTo("2018-03-08");
    }

    @Test
    public void 배송일계산_휴일출고불가제외(){
        //given
        BusinessDayType businessDayType = BusinessDayType.YYN;
        BusinessDayPredicate predicate = businessDayType.getBusinessDayPredicate();
        List<BusinessDay> businessDayList = getBusinessDayList();
        Set<LocalDate> nonBusinessDays = orderDateProcess.findNonBusinessDays(businessDayList, predicate);

        //when
        LocalDate shipDate = orderDateProcess.calculateShipDate(nonBusinessDays, "20180303", 1);

        //then
        assertThat(shipDate.toString()).isEqualTo("2018-03-08");
    }

    @Test
    public void 배송일계산_모두제외(){
        //given
        BusinessDayType businessDayType = BusinessDayType.YYY;
        BusinessDayPredicate predicate = businessDayType.getBusinessDayPredicate();
        List<BusinessDay> businessDayList = getBusinessDayList();
        Set<LocalDate> nonBusinessDays = orderDateProcess.findNonBusinessDays(businessDayList, predicate);

        //when
        LocalDate shipDate = orderDateProcess.calculateShipDate(nonBusinessDays, "20180303", 1);

        //then
        assertThat(shipDate.toString()).isEqualTo("2018-03-12");
    }

    @Test
    public void 배송일계산_비영업일제외안함(){
        //given
        BusinessDayType businessDayType = BusinessDayType.NNN;
        BusinessDayPredicate predicate = businessDayType.getBusinessDayPredicate();
        List<BusinessDay> businessDayList = getBusinessDayList();
        Set<LocalDate> nonBusinessDays = orderDateProcess.findNonBusinessDays(businessDayList, predicate);

        //when
        LocalDate shipDate = orderDateProcess.calculateShipDate(nonBusinessDays, "20180303", 1);

        //then
        assertThat(shipDate.toString()).isEqualTo("2018-03-04");
    }

    @Test
    public void 배송일계산_휴일_전일제외(){
        //given
        BusinessDayType businessDayType = BusinessDayType.YNN;
        BusinessDayPredicate predicate = businessDayType.getBusinessDayPredicate();
        List<BusinessDay> businessDayList = getBusinessDayList();
        Set<LocalDate> nonBusinessDays = orderDateProcess.findNonBusinessDays(businessDayList, predicate);

        LocalDate shipDate = LocalDate.parse("2018-03-02");

        //when
        shipDate = orderDateProcess.calculateShipDateForIgnorePrevDay(nonBusinessDays, shipDate);

        //then
        assertThat(shipDate.toString()).isEqualTo("2018-03-05");
    }

    @Test
    public void 배송일계산_휴일출고불가_전일제외(){
        //given
        BusinessDayType businessDayType = BusinessDayType.YYN;
        BusinessDayPredicate predicate = businessDayType.getBusinessDayPredicate();
        List<BusinessDay> businessDayList = getBusinessDayList();
        Set<LocalDate> nonBusinessDays = orderDateProcess.findNonBusinessDays(businessDayList, predicate);

        LocalDate shipDate = LocalDate.parse("2018-03-02");

        //when
        shipDate = orderDateProcess.calculateShipDateForIgnorePrevDay(nonBusinessDays, shipDate);

        //then
        assertThat(shipDate.toString()).isEqualTo("2018-03-12");
    }
}