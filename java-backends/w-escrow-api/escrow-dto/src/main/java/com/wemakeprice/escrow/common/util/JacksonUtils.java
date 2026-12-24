package com.wemakeprice.escrow.common.util;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.core.JsonFactory.Feature;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.FilterProvider;
import com.wemakeprice.escrow.common.util.serialize.CustomDateTimeDeserializer;
import com.wemakeprice.escrow.common.util.serialize.CustomDateTimeSerializer;
import org.joda.time.DateTime;

/**
 * Created by hoons on 2017. 2. 2..
 */

public class JacksonUtils {
    private static ObjectMapper objectMapper;

    static {
        SimpleModule dateTimeModule = new SimpleModule();
        dateTimeModule.addSerializer(DateTime.class, new CustomDateTimeSerializer());
        dateTimeModule.addDeserializer(DateTime.class, new CustomDateTimeDeserializer());

        objectMapper = new ObjectMapper();

        objectMapper.getJsonFactory().disable(Feature.CANONICALIZE_FIELD_NAMES);
        objectMapper.getJsonFactory().disable(Feature.INTERN_FIELD_NAMES);
        objectMapper.setSerializationInclusion(Include.NON_NULL);
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        objectMapper.configure(DeserializationFeature.READ_ENUMS_USING_TO_STRING, true);
        objectMapper.configure(SerializationFeature.WRITE_ENUMS_USING_TO_STRING, true);
        objectMapper.registerModule(dateTimeModule);
    }

    public static String toJsonString(Object object, boolean indent) {
        try {
            if (indent) {
                return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(object);
            } else {
                return objectMapper.writeValueAsString(object);
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("wrong obejct: " + object, e);
        }
    }

    public static String toJsonString(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (Exception e) {
            throw new IllegalArgumentException("wrong obejct: " + object, e);
        }
    }

    public static String toJsonString(Object object, Class<?> viewClass) {
        try {
            ObjectWriter writer = objectMapper.writerWithView(viewClass);

            return writer.writeValueAsString(object);
        } catch (Exception e) {
            throw new IllegalArgumentException("wrong obejct: " + object, e);
        }
    }

    public static String toJsonString(Object object, FilterProvider filters) {
        try {
            ObjectWriter writer = objectMapper.writer(filters);

            return writer.writeValueAsString(object);
        } catch (Exception e) {
            throw new IllegalArgumentException("wrong obejct: " + object, e);
        }
    }

    public static <T> T toObject(String jsonString, Class<T> clazz) {
        try {
            return objectMapper.readValue(jsonString, clazz);
        } catch (Exception e) {
            throw new IllegalArgumentException("wrong json string: " + jsonString, e);
        }
    }

    public static <T> T toObject(String jsonString, TypeReference<T> typeReference) {
        try {
            return objectMapper.readValue(jsonString, typeReference);
        } catch (Exception e) {
            throw new IllegalArgumentException("wrong json string: " + jsonString, e);
        }
    }
}

