package com.wemakeprice.order;

import net.logstash.logback.marker.Markers;
import org.slf4j.Marker;

public class LogMarker {

    private LogMarker() {}

    private static final String LOG_KEY = "logKey";

    public static final Marker ORDER_SHEET_INFO = Markers.append(LOG_KEY, "ORDER_SHEET_INFO");
    public static final Marker ORDER_CREATE_STEP = Markers.append(LOG_KEY, "ORDER_CREATE_STEP");

    public static final Marker CART = Markers.append(LOG_KEY, "CART");

    public static final Marker V_BANK = Markers.append(LOG_KEY, "V_BANK");

    public static final Marker VALIDATION_FAIL = Markers.append(LOG_KEY, "VALIDATION_FAIL");

    public static final Marker HANDLER_LOG = Markers.append(LOG_KEY, "HANDLER_LOG");

    public static final Marker REAL_TIME_STOCK_PRICE = Markers.append(LOG_KEY, "REAL_TIME_STOCK");
}
