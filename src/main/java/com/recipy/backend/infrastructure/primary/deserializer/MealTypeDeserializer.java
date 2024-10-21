package com.recipy.backend.infrastructure.primary.deserializer;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.recipy.backend.domain.enums.MealType;

import java.io.IOException;

public class MealTypeDeserializer extends JsonDeserializer<MealType> {

    @Override
    public MealType deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException, JacksonException {
        String value = jsonParser.getText().toUpperCase().replace(" ", "_").replace("-", "_");
        return MealType.valueOf(value);
    }

}
