package com.wemakeprice.escrow.support.configuration.gson;

import com.google.gson.TypeAdapter;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonWriter;
import com.wemakeprice.escrow.support.coupon.RemoteCoupon;
import com.wemakeprice.escrow.support.coupon.RemoteUseRestrictionType;
import com.wemakeprice.escrow.support.dto.BooleanType;
import org.junit.Test;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class CodeEnumTypeAdapterFactoryTest {
    private CodeEnumTypeAdapterFactory factory = new CodeEnumTypeAdapterFactory();

    @Test
    public void testCreate() {
        TypeAdapter typeAdapter = createTypeAdapter(RemoteUseRestrictionType.class);
        assertThat(typeAdapter).isNotNull();
    }

    @Test
    public void testCreate_not_Enum() {
        TypeAdapter typeAdapter = createTypeAdapter(RemoteCoupon.class);
        assertThat(typeAdapter).isNull();
    }

    @Test
    public void testWrite() throws IOException {
        JsonWriter writer = mock(JsonWriter.class);
        TypeAdapter<BooleanType> typeAdapter = createTypeAdapter(BooleanType.class);

        typeAdapter.write(writer, BooleanType.Y);

        verify(writer).value(BooleanType.Y.getCode());
    }

    @Test
    public void testWrite_nullValue() throws IOException {
        JsonWriter writer = mock(JsonWriter.class);
        TypeAdapter<BooleanType> typeAdapter = createTypeAdapter(BooleanType.class);

        typeAdapter.write(writer, null);

        verify(writer).nullValue();
    }

    private TypeAdapter createTypeAdapter(Class clazz) {
        TypeToken typeToken = mock(TypeToken.class);
        given(typeToken.getRawType()).willReturn(clazz);

        return factory.create(null, typeToken);
    }
}