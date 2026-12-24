package com.wemakeprice.escrow.api.controller;

import com.wemakeprice.escrow.common.dto.response.EscrowApiResponse;
import com.wemakeprice.escrow.common.dto.response.EscrowSuccessResponse;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.nio.charset.Charset;

/**
 * Created by hoons on 2017. 3. 3..
 */
public class EscrowApiResponseHelper {

    private EscrowApiResponseHelper() {}

    public static <T> ResponseEntity<EscrowApiResponse<T>> responseApi(T body, HttpStatus status) {
        EscrowApiResponse<T> response = new EscrowSuccessResponse<>(body);
        return response(response, status, MediaType.APPLICATION_JSON);
    }

    private static <T> ResponseEntity<T> response(T body, HttpStatus status, MediaType mediaType) {
        return ResponseEntity.status(status)
            .headers(getCommonHttpHeaders(mediaType))
            .body(body);
    }

    private static HttpHeaders getCommonHttpHeaders(MediaType mediaType) {
        HttpHeaders httpHeaders = new HttpHeaders();
        Charset utf8 = StandardCharsets.UTF_8;
        httpHeaders.setContentType(new MediaType(mediaType, utf8));
        return httpHeaders;
    }
}
