package com.wemakeprice.order.adaptor.v1.ordersheet;

import com.wemakeprice.order.adaptor.v1.SupplierWithException;
import retrofit2.Response;

import java.io.IOException;

public class OrderAdaptorUtil {

    private OrderAdaptorUtil() {
    }

    public static <T> T toResponse(Response<T> response) {
        if (response.isSuccessful()) {
            return toResponse(response.body());
        }
        throw new OrderApiException(response);
    }

    public static <T> T toResponse(T response) {
        if (response == null) {
            throw new OrderApiException("response is null");
        }
        return response;
    }

    public static <T> T tryWithException(SupplierWithException<T> supplier) {
        try {
            return supplier.get();
        } catch (OrderApiException e) {
            throw e;
        } catch (IOException e) {
            throw new OrderApiIOException(e);
        } catch (Exception e) {
            throw new OrderApiException(e);
        }
    }
}
