package com.wemakeprice.escrow.support.configuration.gson;

import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.TypeAdapter;
import com.google.gson.TypeAdapterFactory;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import com.wemakeprice.escrow.support.dto.CodeEnum;

import java.io.IOException;
import java.util.Arrays;
import java.util.Map;

public class CodeEnumTypeAdapterFactory implements TypeAdapterFactory {
    @Override
    public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> type) {
        Class<T> rawType = (Class<T>) type.getRawType();

        if(!isCodeEnum(rawType)) {
            return null;
        }

        final Map<String, T> codeEnumConstant = Maps.newHashMap();
        for(T constant : rawType.getEnumConstants()) {
            CodeEnum codeEnum = (CodeEnum) constant;
            codeEnumConstant.put(codeEnum.getCode(), constant);
        }

        return new TypeAdapter<T>() {
            @Override
            public void write(JsonWriter out, T value) throws IOException {
                if(value == null) {
                    out.nullValue();
                } else {
                    CodeEnum codeEnum = (CodeEnum) value;
                    out.value(codeEnum.getCode());
                }
            }

            @Override
            public T read(JsonReader in) throws IOException {
                if(in.peek() == JsonToken.NULL) {
                    in.nextNull();
                    return null;
                } else {
                    return codeEnumConstant.get(in.nextString());
                }
            }
        };
    }

    private boolean isCodeEnum(Class rawType) {
        if (!rawType.isEnum()) {
            return false;
        }
        return Arrays.stream(rawType.getInterfaces())
                .anyMatch(t -> CodeEnum.class == t);

    }
}
