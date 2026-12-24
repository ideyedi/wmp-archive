package com.wemakeprice.escrow.common.util.serialize;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import org.joda.time.DateTime;

import java.io.IOException;

/**
 * Created by hoons on 2017. 2. 2..
 */
public class CustomDateTimeDeserializer extends JsonDeserializer<DateTime>{
    @Override
    public DateTime deserialize(JsonParser jp, DeserializationContext ctxt) throws IOException, JsonProcessingException {
        return new DateTime(jp.getLongValue());
    }
}
