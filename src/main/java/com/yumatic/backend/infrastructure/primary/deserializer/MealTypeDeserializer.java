package com.yumatic.backend.infrastructure.primary.deserializer;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.yumatic.backend.domain.enums.MealType;

import java.io.IOException;

/**
 * Custom deserializer for the {@link MealType} enum.
 * This class handles the conversion of JSON string values into {@link MealType} enum constants,
 * performing necessary transformations such as uppercasing and replacing spaces or hyphens with underscores.
 */
public class MealTypeDeserializer extends JsonDeserializer<MealType> {

    /**
     * @throws IOException if an input/output error occurs during parsing.
     * @throws JacksonException if the input does not match any valid {@link MealType} value.
     */
    @Override
    public MealType deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException, JacksonException {
        // Uppercase the JSON string, then replace spaces and hyphens with underscores.
        String value = jsonParser.getText().toUpperCase().replace(" ", "_").replace("-", "_");

        return MealType.valueOf(value);
    }

}
