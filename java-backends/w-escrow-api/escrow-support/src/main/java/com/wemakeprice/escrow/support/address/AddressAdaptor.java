package com.wemakeprice.escrow.support.address;

import com.wemakeprice.escrow.support.exception.SupportException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import retrofit2.Call;
import retrofit2.Response;

import java.io.IOException;

@Slf4j
@Component
@AllArgsConstructor
public class AddressAdaptor {

    public final RemoteAddressApi addressApi;

    public SearchAddressResponse searchAddress(SearchAddressRequest request) throws IOException {
        Call<SearchAddressResponse> call = addressApi.searchAddress(request.getIndex(), request.getPageSize(), request.getQuery(), request.getPlatform());
        Response<SearchAddressResponse> response = call.execute();
        log.info("search address: [{}]{}", request.getPlatform(), request.toString());
        if (response.raw().isSuccessful() && response.body() != null) {
            return response.body();
        }
        log.warn("주소 조회 실패 error = {}", response.raw());
        throw SupportException.create(AddressError.SERVER_ERROR);
    }
}
