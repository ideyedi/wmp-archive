package com.wemakeprice.escrow.support.coupon;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RemoteResponse<T> {
    private T data;

    public static <T> RemoteResponse<T> create(T data) {
        RemoteResponse<T> result = new RemoteResponse<>();
        result.setData(data);
        return result;
    }
}
