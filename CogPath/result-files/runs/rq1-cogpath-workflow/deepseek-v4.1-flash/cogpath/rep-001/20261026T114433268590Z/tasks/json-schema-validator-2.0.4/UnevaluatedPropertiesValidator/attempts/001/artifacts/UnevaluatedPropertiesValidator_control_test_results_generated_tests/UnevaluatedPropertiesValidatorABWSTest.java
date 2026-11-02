package com.networknt.schema.keyword;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.networknt.schema.SchemaLocation;

public class UnevaluatedPropertiesValidatorABWSTest {


    @Test
    void testConstructorThrowsForInvalidSchemaNode() {
        JsonNode schemaNode = JsonNodeFactory.instance.arrayNode();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            new UnevaluatedPropertiesValidator(SchemaLocation.of("https://example.com/schema"),
                    schemaNode, null, null);
        });
        assertEquals("The value of 'unevaluatedProperties' MUST be a valid JSON Schema.", ex.getMessage());
    }

    @Test
    void testPlaceHolder() {
        assertTrue(true);
    }
}
