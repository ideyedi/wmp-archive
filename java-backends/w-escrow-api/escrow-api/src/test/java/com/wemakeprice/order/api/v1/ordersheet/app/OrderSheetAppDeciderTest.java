package com.wemakeprice.order.api.v1.ordersheet.app;

import com.wemakeprice.green.web.client.header.UserDeviceOsType;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;


public class OrderSheetAppDeciderTest {
    @Test
    public void testAOSKitkat() {
        //given
        OrderSheetAppDecider appDecider = new OrderSheetAppDecider(null);
        String major1 = "1";
        String major2 = "2";
        String major3 = "3";
        String major4 = "4";

        //when
        boolean aosKitkat1 = appDecider.underAosKitkat(UserDeviceOsType.ANDROID, major1);
        boolean aosKitkat2 = appDecider.underAosKitkat(UserDeviceOsType.ANDROID, major2);
        boolean aosKitkat3 = appDecider.underAosKitkat(UserDeviceOsType.ANDROID, major3);
        boolean aosKitkat4 = appDecider.underAosKitkat(UserDeviceOsType.ANDROID, major4);

        //then
        assertThat(aosKitkat1).isTrue();
        assertThat(aosKitkat2).isTrue();
        assertThat(aosKitkat3).isTrue();
        assertThat(aosKitkat4).isTrue();
    }

    @Test
    public void testNotAOSKitkat() {
        //given
        OrderSheetAppDecider appDecider = new OrderSheetAppDecider(null);
        String major1 = "5";
        String major2 = "6";
        String major3 = "7";
        String major4 = "8";
        String major5 = "9";
        String major6 = "10";

        //when
        boolean aosKitkat1 = appDecider.underAosKitkat(UserDeviceOsType.ANDROID, major1);
        boolean aosKitkat2 = appDecider.underAosKitkat(UserDeviceOsType.ANDROID, major2);
        boolean aosKitkat3 = appDecider.underAosKitkat(UserDeviceOsType.ANDROID, major3);
        boolean aosKitkat4 = appDecider.underAosKitkat(UserDeviceOsType.ANDROID, major4);
        boolean aosKitkat5 = appDecider.underAosKitkat(UserDeviceOsType.ANDROID, major5);
        boolean aosKitkat6 = appDecider.underAosKitkat(UserDeviceOsType.ANDROID, major6);

        //then
        assertThat(aosKitkat1).isFalse();
        assertThat(aosKitkat2).isFalse();
        assertThat(aosKitkat3).isFalse();
        assertThat(aosKitkat4).isFalse();
        assertThat(aosKitkat5).isFalse();
        assertThat(aosKitkat6).isFalse();
    }

    @Test
    public void testOther() {
        //given
        OrderSheetAppDecider appDecider = new OrderSheetAppDecider(null);
        String major1 = "4";

        //when
        boolean actual1 = appDecider.underAosKitkat(UserDeviceOsType.IOS, major1);
        boolean actual2 = appDecider.underAosKitkat(UserDeviceOsType.WINDOWS, major1);
        boolean actual3 = appDecider.underAosKitkat(UserDeviceOsType.MAC_OS_X, major1);
        boolean actual4 = appDecider.underAosKitkat(UserDeviceOsType.UNKNOWN, major1);

        //then
        assertThat(actual1).isFalse();
        assertThat(actual2).isFalse();
        assertThat(actual3).isFalse();
        assertThat(actual4).isFalse();
    }


    @Test
    public void testNull() {
        //given
        OrderSheetAppDecider appDecider = new OrderSheetAppDecider(null);

        //when
        boolean actual1 = appDecider.underAosKitkat(null, null);
        boolean actual2 = appDecider.underAosKitkat(UserDeviceOsType.ANDROID, null);

        //then
        assertThat(actual1).isFalse();
        assertThat(actual2).isFalse();
    }
}