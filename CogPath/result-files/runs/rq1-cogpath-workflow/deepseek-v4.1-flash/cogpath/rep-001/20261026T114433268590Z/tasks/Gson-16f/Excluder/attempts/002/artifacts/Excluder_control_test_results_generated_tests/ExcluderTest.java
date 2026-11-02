package com.google.gson.internal;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;
import java.lang.reflect.Field;
import com.google.gson.annotations.Since;
import com.google.gson.annotations.Until;
import com.google.gson.Gson;
import com.google.gson.TypeAdapter;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.StringReader;
import java.io.StringWriter;
import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;
import com.google.gson.Gson;
import com.google.gson.TypeAdapter;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.lang.reflect.Field;
import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

public class ExcluderTest {


    @Test
    public void testDefaultExcluderAndCloning() throws Exception {
        Excluder excluder = Excluder.DEFAULT;
        Field field = Sample.class.getDeclaredField("normalField");
        assertFalse(excluder.excludeField(field, true));
        assertFalse(excluder.excludeField(field, false));
    
        Excluder versioned = excluder.withVersion(1.0);
        assertNotSame(excluder, versioned);
        assertFalse(excluder.excludeField(field, true));
    
        Excluder modified = excluder.withModifiers(Modifier.PUBLIC);
        assertNotSame(excluder, modified);
        assertFalse(excluder.excludeField(field, true));
    
        Excluder noInner = excluder.disableInnerClassSerialization();
        assertNotSame(excluder, noInner);
    
        Excluder requireExpose = excluder.excludeFieldsWithoutExposeAnnotation();
        assertNotSame(excluder, requireExpose);
        assertTrue(requireExpose.excludeField(field, true));
    }
    
    private static class Sample {
        public String normalField;
    }


    @Test
    public void testExcludeFieldRequireExpose() throws Exception {
        Excluder excluder = Excluder.DEFAULT.excludeFieldsWithoutExposeAnnotation();
        assertTrue(excluder.excludeField(ExposeSample.class.getDeclaredField("normalField"), true));
        assertTrue(excluder.excludeField(ExposeSample.class.getDeclaredField("normalField"), false));
    
        Field exposed = ExposeSample.class.getDeclaredField("exposedField");
        assertTrue(excluder.excludeField(exposed, true));
        assertFalse(excluder.excludeField(exposed, false));
    
        Field exposedBoth = ExposeSample.class.getDeclaredField("exposedBothField");
        assertFalse(excluder.excludeField(exposedBoth, true));
        assertFalse(excluder.excludeField(exposedBoth, false));
    }
    
    private static class ExposeSample {
        public String normalField;
    
        @com.google.gson.annotations.Expose(serialize = false, deserialize = true)
        public String exposedField;
    
        @com.google.gson.annotations.Expose(serialize = true, deserialize = true)
        public String exposedBothField;
    }


    @Test
    public void testExcludeFieldInnerAndAnonymousClasses() throws Exception {
        Excluder excluder = Excluder.DEFAULT.disableInnerClassSerialization();
        assertTrue(excluder.excludeField(InnerSample.class.getDeclaredField("innerField"), true));
        assertFalse(excluder.excludeField(InnerSample.class.getDeclaredField("staticInnerField"), true));
    
        Excluder defaultExcluder = Excluder.DEFAULT;
        assertFalse(defaultExcluder.excludeField(InnerSample.class.getDeclaredField("innerField"), true));
    
        Object anonymous = new Object() {};
        assertTrue(defaultExcluder.excludeClass(anonymous.getClass(), true));
        assertTrue(defaultExcluder.excludeClass(anonymous.getClass(), false));
    }
    
    private static class InnerSample {
        public Inner innerField;
        public StaticInner staticInnerField;
    }
    
    private class Inner {
    }
    
    private static class StaticInner {
    }


    @Test
    public void testExclusionStrategies() throws Exception {
        ExclusionStrategy skipAll = new ExclusionStrategy() {
            @Override public boolean shouldSkipField(FieldAttributes f) {
                return f.getName().equals("normalField");
            }
            @Override public boolean shouldSkipClass(Class<?> clazz) {
                return clazz == Sample.class;
            }
        };
    
        Excluder serOnly = Excluder.DEFAULT.withExclusionStrategy(skipAll, true, false);
        assertTrue(serOnly.excludeField(Sample.class.getDeclaredField("normalField"), true));
        assertFalse(serOnly.excludeField(Sample.class.getDeclaredField("normalField"), false));
        assertTrue(serOnly.excludeClass(Sample.class, true));
        assertFalse(serOnly.excludeClass(Sample.class, false));
    
        Excluder deserOnly = Excluder.DEFAULT.withExclusionStrategy(skipAll, false, true);
        assertFalse(deserOnly.excludeField(Sample.class.getDeclaredField("normalField"), true));
        assertTrue(deserOnly.excludeField(Sample.class.getDeclaredField("normalField"), false));
        assertFalse(deserOnly.excludeClass(Sample.class, true));
        assertTrue(deserOnly.excludeClass(Sample.class, false));
    
        Excluder both = Excluder.DEFAULT.withExclusionStrategy(skipAll, true, true);
        assertTrue(both.excludeField(Sample.class.getDeclaredField("normalField"), true));
        assertTrue(both.excludeField(Sample.class.getDeclaredField("normalField"), false));
        assertTrue(both.excludeClass(Sample.class, true));
        assertTrue(both.excludeClass(Sample.class, false));
    }


    @Test
    public void testExcludeClassVersionAndInner() {
        Excluder excluder = Excluder.DEFAULT;
        assertFalse(excluder.excludeClass(Sample.class, true));
    
        Excluder versioned = excluder.withVersion(1.0);
        assertTrue(versioned.excludeClass(SinceClass.class, true));
        assertFalse(versioned.excludeClass(UntilClass.class, true));
    
        Excluder noInner = excluder.disableInnerClassSerialization();
        assertTrue(noInner.excludeClass(InnerClass.class, true));
        assertFalse(noInner.excludeClass(StaticInnerClass.class, true));
    
        assertFalse(excluder.excludeClass(SampleEnum.class, true));
    }
    
    @Since(2.0)
    private static class SinceClass {
    }
    
    @Until(2.0)
    private static class UntilClass {
    }
    
    private class InnerClass {
    }
    
    private static class StaticInnerClass {
    }
    
    private enum SampleEnum {
        A, B
    }


    @Test
    public void testCreateAdapter() throws Exception {
        Gson gson = new Gson();
        Excluder excluder = Excluder.DEFAULT;
        assertNull(excluder.create(gson, TypeToken.get(Sample.class)));
    
        Excluder versioned = excluder.withVersion(1.0);
        TypeAdapter<SinceClass> adapter = versioned.create(gson, TypeToken.get(SinceClass.class));
        assertNotNull(adapter);
    
        StringWriter writer = new StringWriter();
        JsonWriter jsonWriter = new JsonWriter(writer);
        adapter.write(jsonWriter, new SinceClass());
        jsonWriter.close();
        assertEquals("null", writer.toString());
    
        JsonReader jsonReader = new JsonReader(new StringReader("{\"a\":1}"));
        assertNull(adapter.read(jsonReader));
    }


    @Test
    public void testCreateAdapterDelegation() throws Exception {
        Gson gson = new Gson();
        ExclusionStrategy skipClass = new ExclusionStrategy() {
            @Override public boolean shouldSkipField(FieldAttributes f) { return false; }
            @Override public boolean shouldSkipClass(Class<?> clazz) { return clazz == Sample.class; }
        };
        Excluder excluder = Excluder.DEFAULT.withExclusionStrategy(skipClass, true, false);
        TypeAdapter<Sample> adapter = excluder.create(gson, TypeToken.get(Sample.class));
        assertNotNull(adapter);
    
        StringWriter writer = new StringWriter();
        JsonWriter jsonWriter = new JsonWriter(writer);
        adapter.write(jsonWriter, new Sample());
        jsonWriter.close();
        assertEquals("null", writer.toString());
    
        JsonReader jsonReader = new JsonReader(new StringReader("{\"normalField\":\"x\"}"));
        Sample result = adapter.read(jsonReader);
        assertNotNull(result);
        assertEquals("x", result.normalField);
    }


    @Test
    public void testExcludeFieldModifiersVersionAndSynthetic() throws Exception {
        Excluder excluder = Excluder.DEFAULT;
        assertTrue(excluder.excludeField(ModifierSample.class.getDeclaredField("transientField"), true));
        assertTrue(excluder.excludeField(ModifierSample.class.getDeclaredField("staticField"), true));
    
        Excluder versioned = excluder.withVersion(1.0);
        assertTrue(versioned.excludeField(ModifierSample.class.getDeclaredField("sinceField"), true));
        assertFalse(versioned.excludeField(ModifierSample.class.getDeclaredField("untilField"), true));
        assertFalse(versioned.excludeField(ModifierSample.class.getDeclaredField("normalField"), true));
    
        Excluder versioned2 = excluder.withVersion(2.0);
        assertFalse(versioned2.excludeField(ModifierSample.class.getDeclaredField("sinceField"), true));
        assertTrue(versioned2.excludeField(ModifierSample.class.getDeclaredField("untilField"), true));
    }
    
    private static class ModifierSample {
        public String normalField;
        public transient String transientField;
        public static String staticField;
        @Since(2.0) public String sinceField;
        @Until(2.0) public String untilField;
    }


    @Test
    public void testExcludeFieldStrategyDoesNotSkipReturnsFalse() throws Exception {
        ExclusionStrategy neverSkip = new ExclusionStrategy() {
            @Override public boolean shouldSkipField(FieldAttributes f) { return false; }
            @Override public boolean shouldSkipClass(Class<?> clazz) { return false; }
        };
        Excluder excluder = Excluder.DEFAULT.withExclusionStrategy(neverSkip, true, true);
        Field field = Sample.class.getDeclaredField("normalField");
        assertFalse(excluder.excludeField(field, true));
        assertFalse(excluder.excludeField(field, false));
    }


    @Test
    public void testExcludeFieldRequireExposeMissingAnnotation() throws Exception {
        Excluder excluder = Excluder.DEFAULT.excludeFieldsWithoutExposeAnnotation();
        Field field = ExposeSample.class.getDeclaredField("normalField");
        assertTrue(excluder.excludeField(field, true));
        assertTrue(excluder.excludeField(field, false));
    }


    @Test
    public void testExcludeClassStrategySkipsClass() {
        ExclusionStrategy skipSample = new ExclusionStrategy() {
            @Override public boolean shouldSkipField(FieldAttributes f) { return false; }
            @Override public boolean shouldSkipClass(Class<?> clazz) { return clazz == Sample.class; }
        };
        Excluder excluder = Excluder.DEFAULT.withExclusionStrategy(skipSample, true, true);
        assertTrue(excluder.excludeClass(Sample.class, true));
        assertTrue(excluder.excludeClass(Sample.class, false));
    }


    @Test
    public void testCreateReturnsNullWhenNotExcluded() {
        Gson gson = new Gson();
        Excluder excluder = Excluder.DEFAULT;
        assertNull(excluder.create(gson, TypeToken.get(Sample.class)));
    }


    @Test
    public void testExcludeFieldLocalClassTypeReturnsTrue() throws Exception {
        class LocalType {
        }
        class LocalHolder {
            public LocalType localField;
        }
        Excluder excluder = Excluder.DEFAULT;
        Field field = LocalHolder.class.getDeclaredField("localField");
        assertTrue(excluder.excludeField(field, true));
        assertTrue(excluder.excludeField(field, false));
    }


    @Test
    public void testExcludeFieldNonEmptyStrategyListNoSkipReturnsFalse() throws Exception {
        ExclusionStrategy neverSkip = new ExclusionStrategy() {
            @Override public boolean shouldSkipField(FieldAttributes f) { return false; }
            @Override public boolean shouldSkipClass(Class<?> clazz) { return false; }
        };
        Excluder excluder = Excluder.DEFAULT.withExclusionStrategy(neverSkip, true, true);
        Field field = Sample.class.getDeclaredField("normalField");
        assertFalse(excluder.excludeField(field, true));
        assertFalse(excluder.excludeField(field, false));
    }


    @Test
    public void testExcludeClassNonEmptyStrategyListNoSkipReturnsFalse() {
        ExclusionStrategy neverSkip = new ExclusionStrategy() {
            @Override public boolean shouldSkipField(FieldAttributes f) { return false; }
            @Override public boolean shouldSkipClass(Class<?> clazz) { return false; }
        };
        Excluder excluder = Excluder.DEFAULT.withExclusionStrategy(neverSkip, true, true);
        assertFalse(excluder.excludeClass(Sample.class, true));
        assertFalse(excluder.excludeClass(Sample.class, false));
    }


    @Test
    public void testCreateReturnsAdapterWhenOnlySerializeExcluded() {
        Gson gson = new Gson();
        ExclusionStrategy skipClass = new ExclusionStrategy() {
            @Override public boolean shouldSkipField(FieldAttributes f) { return false; }
            @Override public boolean shouldSkipClass(Class<?> clazz) { return clazz == Sample.class; }
        };
        Excluder excluder = Excluder.DEFAULT.withExclusionStrategy(skipClass, true, false);
        TypeAdapter<Sample> adapter = excluder.create(gson, TypeToken.get(Sample.class));
        assertNotNull(adapter);
    }


    @Test
    public void testExcludeFieldExposedInnerClassTypeExcluded() throws Exception {
        Excluder excluder = Excluder.DEFAULT
            .excludeFieldsWithoutExposeAnnotation()
            .disableInnerClassSerialization();
        Field field = ExposedInnerHolder.class.getDeclaredField("exposedInnerField");
        assertTrue(excluder.excludeField(field, true));
        assertTrue(excluder.excludeField(field, false));
    }
    
    private static class ExposedInnerHolder {
        @com.google.gson.annotations.Expose(serialize = true, deserialize = true)
        public Inner exposedInnerField;
    }


    @Test
    public void testExcludeFieldStrategySkipsFieldReturnsTrue() throws Exception {
        ExclusionStrategy skipNormalField = new ExclusionStrategy() {
            @Override public boolean shouldSkipField(FieldAttributes f) {
                return f.getName().equals("normalField");
            }
            @Override public boolean shouldSkipClass(Class<?> clazz) { return false; }
        };
        Excluder excluder = Excluder.DEFAULT.withExclusionStrategy(skipNormalField, true, true);
        Field field = Sample.class.getDeclaredField("normalField");
        assertTrue(excluder.excludeField(field, true));
        assertTrue(excluder.excludeField(field, false));
    }


    @Test
    public void testCreateReturnsNullWhenNeitherDirectionExcluded() {
        Gson gson = new Gson();
        Excluder excluder = Excluder.DEFAULT;
        assertNull(excluder.create(gson, TypeToken.get(Sample.class)));
    }


    @Test
    public void testExcludeFieldRequireExposeMissingAnnotationReturnsTrue() throws Exception {
        Excluder excluder = Excluder.DEFAULT.excludeFieldsWithoutExposeAnnotation();
        Field field = Sample.class.getDeclaredField("normalField");
        assertTrue(excluder.excludeField(field, true));
        assertTrue(excluder.excludeField(field, false));
    }


    @Test
    public void testExcludeFieldDefaultReturnsFalse() throws Exception {
        Excluder excluder = Excluder.DEFAULT;
        Field field = Sample.class.getDeclaredField("normalField");
        assertFalse(excluder.excludeField(field, true));
        assertFalse(excluder.excludeField(field, false));
    }


    @Test
    public void testCreateReturnsAdapterWhenClassExcluded() {
        Gson gson = new Gson();
        Excluder excluder = Excluder.DEFAULT.withVersion(1.0);
        TypeAdapter<SinceClass> adapter = excluder.create(gson, TypeToken.get(SinceClass.class));
        assertNotNull(adapter);
    }


    @Test
    public void testCreateReturnsNullWhenNeitherDirectionExcludedUnique() {
        Gson gson = new Gson();
        Excluder excluder = Excluder.DEFAULT;
        assertNull(excluder.create(gson, TypeToken.get(Sample.class)));
    }


    @Test
    public void testExcludeFieldSyntheticFieldExcluded() throws Exception {
        Excluder excluder = Excluder.DEFAULT;
        Field syntheticField = null;
        for (Field f : Inner.class.getDeclaredFields()) {
            if (f.isSynthetic()) {
                syntheticField = f;
                break;
            }
        }
        assertNotNull("Expected a synthetic field in non-static inner class", syntheticField);
        assertTrue(excluder.excludeField(syntheticField, true));
        assertTrue(excluder.excludeField(syntheticField, false));
    }


    @Test
    public void testExcludeFieldExposePassesButInnerClassTypeExcluded() throws Exception {
        Excluder excluder = Excluder.DEFAULT
            .excludeFieldsWithoutExposeAnnotation()
            .disableInnerClassSerialization();
        Field field = ExposedInnerHolderUnique.class.getDeclaredField("exposedInnerField");
        // modifiers check false, version ignored, not synthetic, requireExpose true,
        // Expose present and serialize=true -> passes, then inner-class type -> excluded
        assertTrue(excluder.excludeField(field, true));
    }
    
    private static class ExposedInnerHolderUnique {
        @com.google.gson.annotations.Expose(serialize = true, deserialize = true)
        public Inner exposedInnerField;
    }


    @Test
    public void testExcludeFieldRequireExposeNoAnnotationReturnsTrue() throws Exception {
        Excluder excluder = Excluder.DEFAULT.excludeFieldsWithoutExposeAnnotation();
        Field field = Sample.class.getDeclaredField("normalField");
        assertTrue(excluder.excludeField(field, true));
        assertTrue(excluder.excludeField(field, false));
    }


    @Test
    public void testCreateOnlySerializeExcludedReturnsAdapter() throws Exception {
        Gson gson = new Gson();
        ExclusionStrategy skipClassOnSerialize = new ExclusionStrategy() {
            @Override public boolean shouldSkipField(FieldAttributes f) { return false; }
            @Override public boolean shouldSkipClass(Class<?> clazz) { return clazz == Sample.class; }
        };
        Excluder excluder = Excluder.DEFAULT.withExclusionStrategy(skipClassOnSerialize, true, false);
        TypeAdapter<Sample> adapter = excluder.create(gson, TypeToken.get(Sample.class));
        assertNotNull(adapter);
    
        StringWriter writer = new StringWriter();
        JsonWriter jsonWriter = new JsonWriter(writer);
        adapter.write(jsonWriter, new Sample());
        jsonWriter.close();
        assertEquals("null", writer.toString());
    
        JsonReader jsonReader = new JsonReader(new StringReader("{\"normalField\":\"x\"}"));
        Sample result = adapter.read(jsonReader);
        assertNotNull(result);
        assertEquals("x", result.normalField);
    }


    @Test
    public void testExcludeFieldRequireExposeNullAnnotationBranch() throws Exception {
        Excluder excluder = Excluder.DEFAULT.excludeFieldsWithoutExposeAnnotation();
        Field field = Sample.class.getDeclaredField("normalField");
        assertNull(field.getAnnotation(com.google.gson.annotations.Expose.class));
        assertTrue(excluder.excludeField(field, true));
        assertTrue(excluder.excludeField(field, false));
    }


    @Test
    public void testExcludeFieldExposePassesThenInnerClassTypeExcluded() throws Exception {
        Excluder excluder = Excluder.DEFAULT
            .excludeFieldsWithoutExposeAnnotation()
            .disableInnerClassSerialization();
        Field field = ExposedInnerHolder.class.getDeclaredField("exposedInnerField");
        assertNotNull(field.getAnnotation(com.google.gson.annotations.Expose.class));
        assertTrue(excluder.excludeField(field, true));
    }


    @Test
    public void testCreateReturnsAdapterWhenClassExcludedByVersion() {
        Gson gson = new Gson();
        Excluder excluder = Excluder.DEFAULT.withVersion(1.0);
        TypeAdapter<SinceClass> adapter = excluder.create(gson, TypeToken.get(SinceClass.class));
        assertNotNull(adapter);
    }


    @Test
    public void testCreateReturnsNullWhenNeitherDirectionExcludedForSample() {
        Gson gson = new Gson();
        Excluder excluder = Excluder.DEFAULT;
        assertNull(excluder.create(gson, TypeToken.get(Sample.class)));
    }


    @Test
    public void testExcludeFieldRequireExposeNoAnnotationReturnsTruePath() throws Exception {
        Excluder excluder = Excluder.DEFAULT.excludeFieldsWithoutExposeAnnotation();
        Field field = Sample.class.getDeclaredField("normalField");
        assertNull(field.getAnnotation(com.google.gson.annotations.Expose.class));
        assertTrue(excluder.excludeField(field, true));
        assertTrue(excluder.excludeField(field, false));
    }


    @Test
    public void testExcludeFieldRequireExposeSerializeFalseReturnsTruePath() throws Exception {
        Excluder excluder = Excluder.DEFAULT.excludeFieldsWithoutExposeAnnotation();
        Field field = ExposeSample.class.getDeclaredField("exposedField");
        assertNotNull(field.getAnnotation(com.google.gson.annotations.Expose.class));
        assertTrue(excluder.excludeField(field, true));
        assertFalse(excluder.excludeField(field, false));
    }


    @Test
    public void testExcludeFieldExposePassesThenInnerClassTypeExcludedPath() throws Exception {
        Excluder excluder = Excluder.DEFAULT
            .excludeFieldsWithoutExposeAnnotation()
            .disableInnerClassSerialization();
        Field field = ExposedInnerHolder.class.getDeclaredField("exposedInnerField");
        assertNotNull(field.getAnnotation(com.google.gson.annotations.Expose.class));
        assertTrue(excluder.excludeField(field, true));
    }


    @Test
    public void testCreateReturnsAdapterWhenSerializeExcludedPath() {
        Gson gson = new Gson();
        Excluder excluder = Excluder.DEFAULT.withVersion(1.0);
        TypeAdapter<SinceClass> adapter = excluder.create(gson, TypeToken.get(SinceClass.class));
        assertNotNull(adapter);
    }


    @Test
    public void testCreateReturnsNullWhenNeitherDirectionExcludedPath() {
        Gson gson = new Gson();
        Excluder excluder = Excluder.DEFAULT;
        assertNull(excluder.create(gson, TypeToken.get(Sample.class)));
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

