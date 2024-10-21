package com.recipy.backend.infrastructure.primary.deserializer;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.recipy.backend.domain.enums.DietType;

import java.io.IOException;

public class DietTypeDeserializer extends JsonDeserializer<DietType> {

    @Override
    public DietType deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException, JacksonException {
        String value = jsonParser.getText().toUpperCase().replace(" ", "_").replace("-", "_");
        return DietType.valueOf(value);
    }

}
