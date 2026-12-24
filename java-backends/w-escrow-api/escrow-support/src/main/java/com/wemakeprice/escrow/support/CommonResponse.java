package com.wemakeprice.escrow.support;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@ToString
public class CommonResponse<T> {
    private T data;
    private List<CommonError> errors;
}
