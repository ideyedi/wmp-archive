package com.wemakeprice.escrow.common.util;

import java.text.ParseException;

/**
 * Created by hoons on 2017. 2. 28..
 */
public class DateParseException extends RuntimeException {
    public DateParseException(String date, ParseException exception) {
        super(date + " is invalid date.", exception);
    }
}