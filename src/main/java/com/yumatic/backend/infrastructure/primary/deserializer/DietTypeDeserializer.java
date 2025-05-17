package com.yumatic.backend.infrastructure.primary.deserializer;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.yumatic.backend.domain.enums.DietType;

import java.io.IOException;

/**
 * Custom deserializer for the {@link DietType} enum.
 * This class handles the conversion of JSON string values into {@link DietType} enum constants,
 * performing necessary transformations such as uppercasing and replacing spaces or hyphens with underscores.
 */
public class DietTypeDeserializer extends JsonDeserializer<DietType> {

    /**
     * Deserializes a JSON string into a {@link DietType} enum.
     * The method first converts the input string to uppercase, then replaces spaces and hyphens with underscores
     * to match the enum naming conventions.
     *
     * @param jsonParser the {@link JsonParser} instance used to read the JSON content.
     * @param deserializationContext the context for the deserialization process.
     * @return the corresponding {@link DietType} enum constant.
     * @throws IOException if an input/output error occurs during parsing.
     * @throws JacksonException if the input does not match any valid {@@link DietType} value.
     */
    @Override
    public DietType deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException, JacksonException {
        String value = jsonParser.getText().toUpperCase().replace(" ", "_").replace("-", "_");
        return DietType.valueOf(value);
    }

}
