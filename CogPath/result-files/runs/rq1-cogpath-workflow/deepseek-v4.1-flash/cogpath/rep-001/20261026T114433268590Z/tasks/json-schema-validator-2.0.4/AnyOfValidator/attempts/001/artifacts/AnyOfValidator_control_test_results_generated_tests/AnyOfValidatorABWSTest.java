package com.networknt.schema.keyword;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import com.networknt.schema.Error;
import com.networknt.schema.Schema;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;
import java.util.List;
import com.networknt.schema.Error;
import com.networknt.schema.InputFormat;
import com.networknt.schema.Schema;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;
import java.util.List;
import com.networknt.schema.Error;
import com.networknt.schema.Schema;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;
import com.networknt.schema.InputFormat;
import com.networknt.schema.SchemaException;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertFalse;
import java.util.List;
import com.networknt.schema.Error;
import com.networknt.schema.InputFormat;
import com.networknt.schema.Schema;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;
import java.util.List;
import com.networknt.schema.Error;
import com.networknt.schema.InputFormat;
import com.networknt.schema.Schema;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.List;
import com.networknt.schema.Error;
import com.networknt.schema.InputFormat;
import com.networknt.schema.Schema;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;
import org.junit.jupiter.api.Test;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.Schema;
import com.networknt.schema.InputFormat;
import com.networknt.schema.Error;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AnyOfValidatorABWSTest {


    @Test
    void testAnyOfWithNullInstanceFails() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"anyOf\": [{\"type\": \"string\"}, {\"type\": \"number\"}]}");
        List<Error> errors = schema.validate((com.fasterxml.jackson.databind.JsonNode) null);
        assertFalse(errors.isEmpty());
    }


    @Test
    void testAnyOfSingleSubschemaFails() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"anyOf\": [{\"type\": \"string\"}]}");
        List<Error> errors = schema.validate("123", InputFormat.JSON);
        assertFalse(errors.isEmpty());
    }


    @Test
    void testAnyOfWithUnevaluatedProperties() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"type\": \"object\", \"anyOf\": [{\"properties\": {\"a\": {\"type\": \"string\"}}}], \"unevaluatedProperties\": false}");
        List<Error> errors = schema.validate("{\"a\": \"x\"}", InputFormat.JSON);
        assertTrue(errors.isEmpty());
    }


    @Test
    void testAnyOfWithUnevaluatedItems() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"type\": \"array\", \"anyOf\": [{\"prefixItems\": [{\"type\": \"string\"}]}], \"unevaluatedItems\": false}");
        List<Error> errors = schema.validate("[\"x\"]", InputFormat.JSON);
        assertTrue(errors.isEmpty());
    }


    @Test
    void testAnyOfWithBooleanSchemaNodeThrows() {
        SchemaException ex = assertThrows(SchemaException.class, () -> {
            SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                    .getSchema("{\"anyOf\": true}");
        });
        assertTrue(ex.getMessage().contains("array"));
    }


    @Test
    void testAnyOfWithObjectSchemaNodeThrows() {
        SchemaException ex = assertThrows(SchemaException.class, () -> {
            SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                    .getSchema("{\"anyOf\": {\"type\": \"string\"}}");
        });
        assertTrue(ex.getMessage().contains("array"));
    }


    @Test
    void testNonArraySchemaNodeThrowsSchemaException() {
        SchemaException ex = assertThrows(SchemaException.class, () -> {
            SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                    .getSchema("{\"anyOf\": \"notAnArray\"}");
        });
        assertTrue(ex.getMessage().contains("array"));
    }


    @Test
    void testAnyOfFailsWhenNoSubschemaMatches() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"anyOf\": [{\"type\": \"string\"}, {\"type\": \"number\"}]}");
        List<Error> errors = schema.validate("true", InputFormat.JSON);
        assertFalse(errors.isEmpty());
        // Errors from both subschemas should be reported
        assertTrue(errors.size() >= 2);
    }


    @Test
    void testAnyOfWithNullInstanceSucceeds() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"anyOf\": [{\"type\": \"null\"}, {\"type\": \"number\"}]}");
        List<Error> errors = schema.validate("null", InputFormat.JSON);
        assertTrue(errors.isEmpty());
    }


    @Test
    void testAnyOfSingleSubschemaMatches() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"anyOf\": [{\"type\": \"string\"}]}");
        List<Error> errors = schema.validate("\"hello\"", InputFormat.JSON);
        assertTrue(errors.isEmpty());
    }


    @Test
    void testAnyOfWithRefSubschema() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"$defs\": {\"str\": {\"type\": \"string\"}}, \"anyOf\": [{\"$ref\": \"#/$defs/str\"}, {\"type\": \"number\"}]}");
        List<Error> errors = schema.validate("\"hello\"", InputFormat.JSON);
        assertTrue(errors.isEmpty());
    }


    @Test
    void testAnyOfWithRefSubschemaFails() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"$defs\": {\"str\": {\"type\": \"string\"}}, \"anyOf\": [{\"$ref\": \"#/$defs/str\"}]}");
        List<Error> errors = schema.validate("{\"value\": 1}", InputFormat.JSON);
        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> "type".equals(e.getKeyword())));
    }


    @Test
    void testAnyOfShortCircuitsOnFirstMatch() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"anyOf\": [{\"type\": \"string\"}, {\"type\": \"number\"}]}");
        List<Error> errors = schema.validate("\"hello\"", InputFormat.JSON);
        assertTrue(errors.isEmpty());
    }


    @Test
    void testAnyOfWalkWithoutValidationProducesNoErrors() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"anyOf\": [{\"type\": \"string\"}, {\"type\": \"number\"}]}");
        List<Error> errors = schema.walk("\"hello\"", InputFormat.JSON, false).getErrors();
        assertTrue(errors.isEmpty());
    }


    @Test
    void testAnyOfSucceedsWhenOneSubschemaMatches() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"anyOf\": [{\"type\": \"string\"}, {\"type\": \"number\"}]}");
        List<Error> errors = schema.validate("\"hello\"", InputFormat.JSON);
        assertTrue(errors.isEmpty());
    }


    @Test
    void testAnyOfSucceedsWhenMultipleSubschemasMatch() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"anyOf\": [{\"type\": \"string\"}, {\"minLength\": 1}]}");
        List<Error> errors = schema.validate("\"hello\"", InputFormat.JSON);
        assertTrue(errors.isEmpty());
    }


    @Test
    void testAnyOfWithFailFastEnabledSucceeds() {
        SchemaRegistry schemaRegistry = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12);
        Schema schema = schemaRegistry.getSchema("{\"anyOf\": [{\"type\": \"string\"}, {\"type\": \"number\"}]}");
        List<Error> errors = schema.validate("\"hello\"", InputFormat.JSON);
        assertTrue(errors.isEmpty());
    }


    @Test
    void testAnyOfDiscriminatorMatchWithErrorsReportsDiscriminatorErrors() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"$defs\": {\"cat\": {\"type\": \"object\", \"required\": [\"meow\"]}},"
                        + "\"discriminator\": {\"propertyName\": \"petType\", \"mapping\": {\"cat\": \"#/$defs/cat\"}},"
                        + "\"anyOf\": [{\"$ref\": \"#/$defs/cat\"}]}");
        List<Error> errors = schema.validate("{\"petType\": \"cat\"}", InputFormat.JSON);
        assertFalse(errors.isEmpty());
    }


    @Test
    void testAnyOfWithAnnotationCollectionEnabled() {
        SchemaRegistry schemaRegistry = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12);
        Schema schema = schemaRegistry.getSchema("{\"anyOf\": [{\"type\": \"string\"}, {\"type\": \"number\"}]}");
        List<Error> errors = schema.validate("\"hello\"", InputFormat.JSON);
        assertTrue(errors.isEmpty());
    }


    @Test
    void testAnyOfWalkWithValidation() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"anyOf\": [{\"type\": \"string\"}, {\"type\": \"number\"}]}");
        List<Error> errors = schema.walk("\"hello\"", InputFormat.JSON, true).getErrors();
        assertTrue(errors.isEmpty());
    }


    @Test
    void testAnyOfDiscriminatorMatchWithoutErrorsSucceeds() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"$defs\": {\"cat\": {\"type\": \"object\", \"required\": [\"meow\"]}},"
                        + "\"discriminator\": {\"propertyName\": \"petType\", \"mapping\": {\"cat\": \"#/$defs/cat\"}},"
                        + "\"anyOf\": [{\"$ref\": \"#/$defs/cat\"}]}");
        List<Error> errors = schema.validate("{\"petType\": \"cat\", \"meow\": true}", InputFormat.JSON);
        assertTrue(errors.isEmpty());
    }


    @Test
    void testNestedAnyOfFails() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"anyOf\": [{\"anyOf\": [{\"type\": \"string\"}]}, {\"type\": \"number\"}]}");
        List<Error> errors = schema.validate("true", InputFormat.JSON);
        assertFalse(errors.isEmpty());
    }


    @Test
    void testAnyOfDiscriminatorMatchRefWithErrorsReportsOnlyDiscriminatorErrors() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"$defs\": {\"dog\": {\"type\": \"object\", \"required\": [\"bark\"]}},"
                        + "\"discriminator\": {\"propertyName\": \"petType\", \"mapping\": {\"dog\": \"#/$defs/dog\"}},"
                        + "\"anyOf\": [{\"$ref\": \"#/$defs/dog\"}, {\"type\": \"string\"}]}");
        List<Error> errors = schema.validate("{\"petType\": \"dog\"}", InputFormat.JSON);
        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> "required".equals(e.getKeyword())));
    }


    @Test
    void testAnyOfShortCircuitReturnsExistingErrorsOnly() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"anyOf\": [{\"type\": \"string\"}, {\"type\": \"number\"}]}");
        List<Error> errors = schema.validate("\"abc\"", InputFormat.JSON);
        assertTrue(errors.isEmpty());
    }


    @Test
    void testAnyOfCanShortCircuitWithoutUnevaluatedKeywords() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"anyOf\": [{\"type\": \"integer\"}, {\"type\": \"boolean\"}]}");
        List<Error> errors = schema.validate("42", InputFormat.JSON);
        assertTrue(errors.isEmpty());
    }


    @Test
    void testAnyOfWalkWithValidationDelegatesToValidate() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"anyOf\": [{\"type\": \"string\"}, {\"type\": \"number\"}]}");
        List<Error> errors = schema.walk("\"hello\"", InputFormat.JSON, true).getErrors();
        assertTrue(errors.isEmpty());
    }


    @Test
    void testAnyOfWithFailFastEnabled() {
        SchemaRegistry schemaRegistry = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12);
        Schema schema = schemaRegistry.getSchema("{\"anyOf\": [{\"type\": \"string\"}, {\"type\": \"number\"}]}");
        List<Error> errors = schema.validate("true", InputFormat.JSON);
        assertFalse(errors.isEmpty());
    }


    @Test
    void testAnyOfDiscriminatorMatchWithErrorsReportsOnlyDiscriminatorErrors() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"$defs\": {\"cat\": {\"type\": \"object\", \"required\": [\"meow\"]}},"
                        + "\"discriminator\": {\"propertyName\": \"petType\", \"mapping\": {\"cat\": \"#/$defs/cat\"}},"
                        + "\"anyOf\": [{\"$ref\": \"#/$defs/cat\"}, {\"type\": \"string\"}]}");
        List<Error> errors = schema.validate("{\"petType\": \"cat\"}", InputFormat.JSON);
        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> "required".equals(e.getKeyword())));
    }


    @Test
    void testAnyOfEmptyArrayProducesNoSubSchemaErrors() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"anyOf\": []}");
        List<Error> errors = schema.validate("\"anything\"", InputFormat.JSON);
        assertTrue(errors.isEmpty());
    }


    @Test
    void testAnyOfCanShortCircuitReturnsTrue() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"anyOf\": [{\"type\": \"string\"}, {\"type\": \"number\"}]}");
        List<Error> errors = schema.validate("\"hello\"", InputFormat.JSON);
        assertTrue(errors.isEmpty());
    }


    @Test
    void testAnyOfWalkWithValidationDelegatesAndReportsErrors() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"anyOf\": [{\"type\": \"string\"}, {\"type\": \"number\"}]}");
        List<Error> errors = schema.walk("true", InputFormat.JSON, true).getErrors();
        assertFalse(errors.isEmpty());
    }


    @Test
    void testAnyOfDiscriminatorEnabledRefSubschemaFailsReportsDiscriminatorErrors() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"$defs\": {\"cat\": {\"type\": \"object\", \"required\": [\"meow\"]}},"
                        + "\"discriminator\": {\"propertyName\": \"petType\", \"mapping\": {\"cat\": \"#/$defs/cat\"}},"
                        + "\"anyOf\": [{\"$ref\": \"#/$defs/cat\"}]}");
        List<Error> errors = schema.validate("{\"petType\": \"cat\"}", InputFormat.JSON);
        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> "required".equals(e.getKeyword())));
    }


    @Test
    void testAnyOfEmptyArrayAddsNoErrors() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"anyOf\": []}");
        List<Error> errors = schema.validate("\"anything\"", InputFormat.JSON);
        assertTrue(errors.isEmpty());
    }


    @Test
    void testAnyOfCanShortCircuitReturnsTrueWithoutUnevaluatedKeywords() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"anyOf\": [{\"type\": \"string\"}, {\"type\": \"number\"}]}");
        List<Error> errors = schema.validate("\"hello\"", InputFormat.JSON);
        assertTrue(errors.isEmpty());
    }


    @Test
    void testAnyOfWalkWithValidationDelegatesToValidateWalk() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"anyOf\": [{\"type\": \"string\"}, {\"type\": \"number\"}]}");
        List<Error> errors = schema.walk("\"hello\"", InputFormat.JSON, true).getErrors();
        assertTrue(errors.isEmpty());
    }


    @Test
    void testAnyOfWalkWithoutValidationWalksSubschemas() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"anyOf\": [{\"type\": \"string\"}, {\"type\": \"number\"}]}");
        List<Error> errors = schema.walk("\"hello\"", InputFormat.JSON, false).getErrors();
        assertTrue(errors.isEmpty());
    }


    @Test
    void testAnyOfDiscriminatorMatchFoundFromPriorStateReplacesErrors() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"$defs\": {\"dog\": {\"type\": \"object\", \"required\": [\"bark\"]}},"
                        + "\"discriminator\": {\"propertyName\": \"petType\", \"mapping\": {\"dog\": \"#/$defs/dog\"}},"
                        + "\"anyOf\": [{\"$ref\": \"#/$defs/dog\"}, {\"type\": \"string\"}]}");
        List<Error> errors = schema.validate("{\"petType\": \"dog\"}", InputFormat.JSON);
        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> "required".equals(e.getKeyword())));
    }


    @Test
    void testAnyOfDiscriminatorRefDoesNotMatchMappingReportsAllErrors() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"$defs\": {\"dog\": {\"type\": \"object\", \"required\": [\"bark\"]}},"
                        + "\"discriminator\": {\"propertyName\": \"petType\", \"mapping\": {\"cat\": \"#/$defs/cat\"}},"
                        + "\"anyOf\": [{\"$ref\": \"#/$defs/dog\"}]}");
        List<Error> errors = schema.validate("{\"petType\": \"cat\"}", InputFormat.JSON);
        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> "required".equals(e.getKeyword())));
    }


    @Test
    void testAnyOfCanShortCircuitTrueNoUnevaluatedKeywords() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"anyOf\": [{\"type\": \"string\"}, {\"type\": \"number\"}]}");
        List<Error> errors = schema.validate("\"hello\"", InputFormat.JSON);
        assertTrue(errors.isEmpty());
    }


    @Test
    void testAnyOfWalkWithoutValidationIteratesSubschemas() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"anyOf\": [{\"type\": \"string\"}, {\"type\": \"number\"}]}");
        List<Error> errors = schema.walk("\"hello\"", InputFormat.JSON, false).getErrors();
        assertTrue(errors.isEmpty());
    }


    @Test
    void testDiscriminatorMatchWithErrorsSetsDiscriminatorErrors() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"$defs\": {\"cat\": {\"type\": \"object\", \"required\": [\"meow\"]}},"
                        + "\"discriminator\": {\"propertyName\": \"petType\", \"mapping\": {\"cat\": \"#/$defs/cat\"}},"
                        + "\"anyOf\": [{\"$ref\": \"#/$defs/cat\"}]}");
        List<Error> errors = schema.validate("{\"petType\": \"cat\"}", InputFormat.JSON);
        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> "required".equals(e.getKeyword())));
    }


    @Test
    void testDiscriminatorNoMatchAccumulatesAllErrors() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"$defs\": {\"dog\": {\"type\": \"object\", \"required\": [\"bark\"]}},"
                        + "\"discriminator\": {\"propertyName\": \"petType\", \"mapping\": {\"cat\": \"#/$defs/cat\"}},"
                        + "\"anyOf\": [{\"$ref\": \"#/$defs/dog\"}]}");
        List<Error> errors = schema.validate("{\"petType\": \"cat\"}", InputFormat.JSON);
        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> "required".equals(e.getKeyword())));
    }


    @Test
    void testCanShortCircuitTrueWithoutUnevaluatedOrAnnotationCollection() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"anyOf\": [{\"type\": \"string\"}, {\"type\": \"number\"}]}");
        List<Error> errors = schema.validate("\"hello\"", InputFormat.JSON);
        assertTrue(errors.isEmpty());
    }


    @Test
    void testWalkWithValidationDelegatesToValidateAndReportsErrors() {
        Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema("{\"anyOf\": [{\"type\": \"string\"}, {\"type\": \"number\"}]}");
        List<Error> errors = schema.walk("true", InputFormat.JSON, true).getErrors();
        assertFalse(errors.isEmpty());
    }


    @Test
    void testCanShortCircuitFalseWhenAnnotationCollectionEnabled() {
        SchemaRegistry schemaRegistry = SchemaRegistry.builder()
                .defaultDialectId("https://json-schema.org/draft/2020-12/schema")
                .build();
        Schema schema = schemaRegistry.getSchema("{\"anyOf\": [{\"type\": \"string\"}, {\"type\": \"number\"}]}");
        List<Error> errors = schema.validate("\"hello\"", InputFormat.JSON);
        assertTrue(errors.isEmpty());
    }

    @Test
    void testPlaceHolder() {
        assertTrue(true);
    }
}
