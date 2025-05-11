package com.yumatic.backend.infrastructure.primary.deserializer;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.yumatic.backend.domain.enums.MealType;

import java.io.IOException;

/**
 * Custom deserializer for the MealType enum.
 * This class handles the conversion of JSON string values into MealType enum constants,
 * transforming the input string by uppercasing and replacing spaces or hyphens with underscores
 * to match the enum naming convention.
 */
public class MealTypeDeserializer extends JsonDeserializer<MealType> {

    /**
     * Deserializes a JSON string into a MealType enum.
     * The method first converts the input string to uppercase, replaces spaces and hyphens with underscores,
     * and returns the corresponding MealType enum constant.
     *
     * @param jsonParser The JsonParser instance used to read the JSON content.
     * @param deserializationContext The context for the deserialization process.
     * @return The corresponding MealType enum constant.
     * @throws IOException If an input/output error occurs during parsing.
     * @throws JacksonException If the input does not match any valid MealType.
     */
    @Override
    public MealType deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException, JacksonException {
        String value = jsonParser.getText().toUpperCase().replace(" ", "_").replace("-", "_");
        return MealType.valueOf(value);
    }

}
