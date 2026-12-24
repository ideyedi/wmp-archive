package com.wemakeprice.escrow.common.util.serialize;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;

import java.io.IOException;

/**
 * Created by hoons on 2017. 3. 23..
 */
public class PaymentTypeSeializer extends JsonSerializer<ParentMethodCd> {
    @Override
    public void serialize(ParentMethodCd value, JsonGenerator gen, SerializerProvider serializers) throws IOException, JsonProcessingException {
        // TODO Auto-generated method stub
        gen.writeNumber(value.getCode());
    }
}