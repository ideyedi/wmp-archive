package com.wemakeprice.escrow.common.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.util.CollectionUtils;

@Getter
@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class ResponseObject<T> {

    // 실제 리턴될 데이터 Single Object : a single model object, a single model identifier object, or null
    // 실제 리턴될 데이터 Array Object : an array of model objects, an array of model identifier objects, or an empty array
    // 해당 데이터는 NULL인 경우가 아니면 생략하지 않음
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private T data;

    // 에러관련 객체배열 : Error objects provide additional information about problems encountered while performing an operation
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<ResponseError> errors;

    public static <T> ResponseObject<T> successBody(T data) {
        return new ResponseObject<>(data, null);
    }

    public static <T> ResponseObject<T> errorBody(List<ResponseError> errors) {
        return new ResponseObject<>(null, errors);
    }

    public boolean isFail() {
        return this.data == null || !CollectionUtils.isEmpty(errors);
    }
}
