package com.wemakeprice.escrow.common.util.serialize;


import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;

import java.io.IOException;

/**
 * Created by hoons on 2017. 3. 23..
 */
public class PaymentTypeDeseializer extends JsonDeserializer<ParentMethodCd> {

    @Override
    public ParentMethodCd deserialize(JsonParser parser, DeserializationContext ctxt) throws IOException, JsonProcessingException {
        // TODO Auto-generated method stub
        return ParentMethodCd.getPaymentMethod(parser.getIntValue());
    }
}

