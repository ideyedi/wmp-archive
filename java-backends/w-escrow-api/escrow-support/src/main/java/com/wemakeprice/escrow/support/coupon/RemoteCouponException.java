package com.wemakeprice.escrow.support.coupon;

public class RemoteCouponException extends RuntimeException {
    public RemoteCouponException(Exception e) {
        super(e);
    }

    public RemoteCouponException(String message) {
        super(message);
    }

}
