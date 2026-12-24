package com.wemakeprice.escrow.common.dto.order;


import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.springframework.util.ObjectUtils;
import retrofit2.Response;

@Getter
public class ResponseDto<T> {
    private String code;
    private String msg;
    private T data;

    public static <T> T toResponse(@NotNull Response<ResponseDto<T>> response){
        if (response.isSuccessful()) {
            if (ObjectUtils.isEmpty(response.body())) {
                throw new IllegalStateException("ResponseDTO body is empty");
            } else {
                return response.body().getData();
            }
        }
        throw new IllegalStateException("ResponseDTO toResponse is error");
    }
}
