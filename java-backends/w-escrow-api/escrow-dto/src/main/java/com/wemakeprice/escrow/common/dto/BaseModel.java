package com.wemakeprice.escrow.common.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.wemakeprice.escrow.common.util.JacksonUtils;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.io.Serializable;

/**
 * Created by hoons on 2017. 2. 2..
 */

@SuppressWarnings("serial")
public abstract class BaseModel implements Serializable {

    @JsonIgnore
    private Class<?> viewSelector;

    public Class<?> getViewSelector() {
        return viewSelector;
    }

    public void setViewSelector(Class<?> viewSelector) {
        this.viewSelector = viewSelector;
    }

    public String toString() {
        return ToStringBuilder.reflectionToString(this, ToStringStyle.SHORT_PREFIX_STYLE);
    }

    public String toJsonString() {
        return JacksonUtils.toJsonString(this);
    }

    public String toJsonString(Class<?> viewSelector) {
        return JacksonUtils.toJsonString(this, viewSelector);
    }
}
