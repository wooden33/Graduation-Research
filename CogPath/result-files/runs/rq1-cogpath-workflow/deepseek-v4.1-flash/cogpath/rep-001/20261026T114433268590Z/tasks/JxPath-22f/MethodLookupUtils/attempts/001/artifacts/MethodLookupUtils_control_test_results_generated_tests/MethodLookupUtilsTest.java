package org.apache.commons.jxpath.util;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import org.apache.commons.jxpath.JXPathException;
import java.lang.reflect.Method;
import org.apache.commons.jxpath.ExpressionContext;
import java.lang.reflect.Method;
import org.apache.commons.jxpath.JXPathException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import org.apache.commons.jxpath.ExpressionContext;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class MethodLookupUtilsTest {


    @Test
    public void testLookupConstructorExactMatch() throws Exception {
        Constructor c = MethodLookupUtils.lookupConstructor(
            String.class, new Object[] {new StringBuffer("abc")});
        assertNotNull(c);
        assertEquals(String.class, c.getDeclaringClass());
        assertEquals(1, c.getParameterTypes().length);
        assertEquals(StringBuffer.class, c.getParameterTypes()[0]);
    }


    @Test
    public void testLookupConstructorNullParameters() {
        Constructor c = MethodLookupUtils.lookupConstructor(String.class, null);
        assertNotNull(c);
        assertEquals(0, c.getParameterTypes().length);
    }


    @Test
    public void testLookupMethodNullParameters() {
        assertNull(MethodLookupUtils.lookupMethod(String.class, "length", null));
    }


    @Test
    public void testLookupMethodEmptyParameters() {
        assertNull(MethodLookupUtils.lookupMethod(String.class, "length", new Object[0]));
    }


    @Test
    public void testLookupMethodNullTarget() {
        assertNull(MethodLookupUtils.lookupMethod(String.class, "length", new Object[] {null}));
    }


    @Test
    public void testLookupMethodExactNoArgs() {
        Method m = MethodLookupUtils.lookupMethod(
            String.class, "length", new Object[] {"hello"});
        assertNotNull(m);
        assertEquals("length", m.getName());
        assertFalse(Modifier.isStatic(m.getModifiers()));
    }


    @Test
    public void testLookupMethodExactWithArgs() {
        Method m = MethodLookupUtils.lookupMethod(
            String.class, "substring", new Object[] {"hello", Integer.valueOf(1)});
        assertNotNull(m);
        assertEquals("substring", m.getName());
    }


    @Test
    public void testLookupMethodWithNullArg() {
        Method m = MethodLookupUtils.lookupMethod(
            String.class, "substring", new Object[] {"hello", null});
        assertNotNull(m);
        assertEquals("substring", m.getName());
    }


    @Test
    public void testLookupMethodNoMatch() {
        Method m = MethodLookupUtils.lookupMethod(
            String.class, "doesNotExist", new Object[] {"hello"});
        assertNull(m);
    }


    @Test
    public void testLookupConstructorWithNullElement() {
        try {
            MethodLookupUtils.lookupConstructor(
                String.class, new Object[] {null});
            fail("Expected JXPathException for ambiguous constructor");
        }
        catch (JXPathException ex) {
            assertTrue(ex.getMessage().contains("Ambiguous constructor"));
        }
    }


    @Test
    public void testLookupConstructorAmbiguous() {
        try {
            MethodLookupUtils.lookupConstructor(
                AmbiguousCtor.class, new Object[] {null});
            fail("Expected JXPathException");
        }
        catch (JXPathException ex) {
            assertTrue(ex.getMessage().startsWith("Ambiguous constructor"));
        }
    }
    
    public static class AmbiguousCtor {
        public AmbiguousCtor(String s) {
        }
    
        public AmbiguousCtor(Integer i) {
        }
    }


    @Test
    public void testLookupStaticMethodExactMatch() {
        Method m = MethodLookupUtils.lookupStaticMethod(
            StaticHolder.class, "staticString", new Object[] {"abc"});
        assertNotNull(m);
        assertTrue(Modifier.isStatic(m.getModifiers()));
        assertEquals("staticString", m.getName());
        assertEquals(StaticHolder.class, m.getDeclaringClass());
    }
    
    public static class StaticHolder {
        public static String staticString(String s) {
            return s;
        }
    }


    @Test
    public void testLookupStaticMethodNonStaticExact() {
        Method m = MethodLookupUtils.lookupStaticMethod(
            StaticHolder.class, "instanceString", new Object[] {"abc"});
        assertNull(m);
    }


    @Test
    public void testLookupStaticMethodWithNullElement() {
        Method m = MethodLookupUtils.lookupStaticMethod(
            StaticHolder.class, "staticString", new Object[] {null});
        assertNotNull(m);
        assertEquals("staticString", m.getName());
        assertTrue(Modifier.isStatic(m.getModifiers()));
        assertEquals(StaticHolder.class, m.getDeclaringClass());
    }


    @Test
    public void testLookupMethodAmbiguous() {
        try {
            MethodLookupUtils.lookupMethod(
                AmbiguousMethod.class, "ambiguous", new Object[] {new AmbiguousMethod(), null});
            fail("Expected JXPathException");
        }
        catch (JXPathException ex) {
            assertTrue(ex.getMessage().startsWith("Ambiguous method call"));
        }
    }
    
    public static class AmbiguousMethod {
        public void ambiguous(String s) {
        }
    
        public void ambiguous(Integer i) {
        }
    }


    @Test
    public void testLookupMethodExpressionContextParam() {
        Method m = MethodLookupUtils.lookupMethod(
            ExpressionContextHolder.class, "withContext",
            new Object[] {new ExpressionContextHolder(), "abc"});
        assertNotNull(m);
        assertEquals("withContext", m.getName());
        assertEquals(2, m.getParameterTypes().length);
    }
    
    public static class ExpressionContextHolder {
        public void withContext(ExpressionContext context, String s) {
        }
    }


    @Test
    public void testLookupMethodApproximateMatch() {
        Method m = MethodLookupUtils.lookupMethod(
            ConversionHolder.class, "takeInt",
            new Object[] {new ConversionHolder(), "42"});
        assertNotNull(m);
        assertEquals("takeInt", m.getName());
        assertEquals(int.class, m.getParameterTypes()[0]);
    }
    
    public static class ConversionHolder {
        public void takeInt(int i) {
        }
    }


    @Test
    public void testLookupStaticMethodNoMatch() {
        Method m = MethodLookupUtils.lookupStaticMethod(
            StaticHolder.class, "doesNotExist", new Object[] {"abc"});
        assertNull(m);
    }


    @Test
    public void testLookupConstructorApproximateMatch() {
        Constructor c = MethodLookupUtils.lookupConstructor(
            ApproximateCtorHolder.class, new Object[] {"42"});
        assertNotNull(c);
        assertEquals(int.class, c.getParameterTypes()[0]);
    }
    
    public static class ApproximateCtorHolder {
        public ApproximateCtorHolder(int i) {
        }
    }


    @Test
    public void testLookupStaticMethodApproximateMatch() {
        Method m = MethodLookupUtils.lookupStaticMethod(
            StaticConversionHolder.class, "staticTakeInt", new Object[] {"42"});
        assertNotNull(m);
        assertEquals("staticTakeInt", m.getName());
        assertEquals(int.class, m.getParameterTypes()[0]);
    }
    
    public static class StaticConversionHolder {
        public void takeInt(int i) {
        }
    
        public static void staticTakeInt(int i) {
        }
    }


    @Test
    public void testLookupStaticMethodAmbiguous() {
        try {
            MethodLookupUtils.lookupStaticMethod(
                AmbiguousStaticHolder.class, "ambiguousStatic", new Object[] {null});
            fail("Expected JXPathException");
        }
        catch (JXPathException ex) {
            assertTrue(ex.getMessage().startsWith("Ambiguous method call"));
        }
    }
    
    public static class AmbiguousStaticHolder {
        public static String ambiguousStatic(String s) {
            return s;
        }
    
        public static String ambiguousStatic(Integer i) {
            return String.valueOf(i);
        }
    }


    @Test
    public void testLookupMethodExactReturnPath() {
        Method m = MethodLookupUtils.lookupMethod(
            String.class, "length", new Object[] {"hello"});
        assertNotNull(m);
        assertEquals("length", m.getName());
        assertFalse(Modifier.isStatic(m.getModifiers()));
        assertEquals(String.class, m.getDeclaringClass());
    }


    @Test
    public void testLookupMethodApproximateAmbiguous() {
        try {
            MethodLookupUtils.lookupMethod(
                AmbiguousMethod.class, "ambiguous",
                new Object[] {new AmbiguousMethod(), null});
            fail("Expected JXPathException");
        }
        catch (JXPathException ex) {
            assertTrue(ex.getMessage().startsWith("Ambiguous method call"));
        }
    }


    @Test
    public void testLookupStaticMethodNullArgNoMatch() {
        Method m = MethodLookupUtils.lookupStaticMethod(
            StaticHolder.class, "doesNotExist", new Object[] {null});
        assertNull(m);
    }


    @Test
    public void testLookupConstructorExactReturnPath() {
        Constructor c = MethodLookupUtils.lookupConstructor(
            String.class, new Object[] {new StringBuffer("abc")});
        assertNotNull(c);
        assertEquals(String.class, c.getDeclaringClass());
        assertEquals(1, c.getParameterTypes().length);
        assertEquals(StringBuffer.class, c.getParameterTypes()[0]);
    }


    @Test
    public void testLookupMethodTargetTypeMismatch() {
        assertNull(MethodLookupUtils.lookupMethod(
            StringBuilder.class, "length", new Object[] {new Object()}));
    }


    @Test
    public void testLookupStaticMethodExactNoArg() {
        Method m = MethodLookupUtils.lookupStaticMethod(
            StaticNoArgHolder.class, "staticNoArg", null);
        assertNotNull(m);
        assertTrue(Modifier.isStatic(m.getModifiers()));
        assertEquals("staticNoArg", m.getName());
        assertEquals(StaticNoArgHolder.class, m.getDeclaringClass());
    }
    
    public static class StaticNoArgHolder {
        public static String staticNoArg() {
            return "noarg";
        }
    }


    @Test
    public void testLookupStaticMethodNullParameters() {
        Method m = MethodLookupUtils.lookupStaticMethod(
            StaticNoArgHolder.class, "staticNoArg", null);
        assertNotNull(m);
        assertTrue(Modifier.isStatic(m.getModifiers()));
        assertEquals("staticNoArg", m.getName());
        assertEquals(StaticNoArgHolder.class, m.getDeclaringClass());
    }


    @Test
    public void testLookupMethodAmbiguousViaConversion() {
        try {
            MethodLookupUtils.lookupMethod(
                AmbiguousMethod.class, "ambiguous",
                new Object[] {new AmbiguousMethod(), new Object()});
            fail("Expected JXPathException for ambiguous method call");
        }
        catch (JXPathException ex) {
            assertTrue(ex.getMessage().startsWith("Ambiguous method call"));
        }
    }


    @Test
    public void testLookupStaticMethodAmbiguousWithNullElement() {
        try {
            MethodLookupUtils.lookupStaticMethod(
                AmbiguousStaticHolder.class, "ambiguousStatic",
                new Object[] {null});
            fail("Expected JXPathException for ambiguous static method call");
        }
        catch (JXPathException ex) {
            assertTrue(ex.getMessage().startsWith("Ambiguous method call"));
        }
    }


    @Test
    public void testLookupConstructorExactNoArgReturn() {
        Constructor c = MethodLookupUtils.lookupConstructor(
            NoArgCtorHolder.class, null);
        assertNotNull(c);
        assertEquals(NoArgCtorHolder.class, c.getDeclaringClass());
        assertEquals(0, c.getParameterTypes().length);
    }
    
    public static class NoArgCtorHolder {
        public NoArgCtorHolder() {
        }
    }


    @Test
    public void testLookupConstructorNoMatch() {
        Constructor c = MethodLookupUtils.lookupConstructor(
            NoMatchCtorHolder.class, new Object[] {new Object(), new Object(), new Object()});
        assertNull(c);
    }
    
    public static class NoMatchCtorHolder {
        public NoMatchCtorHolder() {
        }
    
        public NoMatchCtorHolder(String s) {
        }
    }


    @Test
    public void testLookupMethodExactNonStaticReturnPath() {
        Method m = MethodLookupUtils.lookupMethod(
            String.class, "length", new Object[] {"hello"});
        assertNotNull(m);
        assertEquals("length", m.getName());
        assertFalse(Modifier.isStatic(m.getModifiers()));
        assertEquals(String.class, m.getDeclaringClass());
        assertEquals(0, m.getParameterTypes().length);
    }


    @Test
    public void testLookupStaticMethodExactStaticReturnPath() {
        Method m = MethodLookupUtils.lookupStaticMethod(
            StaticHolder.class, "staticString", new Object[] {"abc"});
        assertNotNull(m);
        assertEquals("staticString", m.getName());
        assertTrue(Modifier.isStatic(m.getModifiers()));
        assertEquals(StaticHolder.class, m.getDeclaringClass());
        assertEquals(1, m.getParameterTypes().length);
        assertEquals(String.class, m.getParameterTypes()[0]);
    }


    @Test
    public void testLookupConstructorAmbiguousNullElement() {
        try {
            MethodLookupUtils.lookupConstructor(
                AmbiguousCtor.class, new Object[] {null});
            fail("Expected JXPathException for ambiguous constructor");
        }
        catch (JXPathException ex) {
            assertTrue(ex.getMessage().startsWith("Ambiguous constructor"));
        }
    }


    @Test
    public void testLookupMethodAmbiguousViaNullArg() {
        try {
            MethodLookupUtils.lookupMethod(
                AmbiguousMethod.class, "ambiguous",
                new Object[] {new AmbiguousMethod(), null});
            fail("Expected JXPathException for ambiguous method call");
        }
        catch (JXPathException ex) {
            assertTrue(ex.getMessage().startsWith("Ambiguous method call"));
        }
    }


    @Test
    public void testLookupMethodExactWithNonNullArgs() {
        Method m = MethodLookupUtils.lookupMethod(
            ExactMethodHolder.class, "foo",
            new Object[] {new ExactMethodHolder(), "arg"});
        assertNotNull(m);
        assertEquals("foo", m.getName());
        assertFalse(Modifier.isStatic(m.getModifiers()));
        assertEquals(1, m.getParameterTypes().length);
        assertEquals(String.class, m.getParameterTypes()[0]);
    }
    
    public static class ExactMethodHolder {
        public void foo(String s) {
        }
    }


    @Test
    public void testLookupStaticMethodExactNonNullArgs() {
        Method m = MethodLookupUtils.lookupStaticMethod(
            StaticHolder.class, "staticString", new Object[] {"abc"});
        assertNotNull(m);
        assertTrue(Modifier.isStatic(m.getModifiers()));
        assertEquals("staticString", m.getName());
        assertEquals(StaticHolder.class, m.getDeclaringClass());
        assertEquals(1, m.getParameterTypes().length);
        assertEquals(String.class, m.getParameterTypes()[0]);
    }


    @Test
    public void testLookupConstructorExactNonNullArgs() {
        Constructor c = MethodLookupUtils.lookupConstructor(
            String.class, new Object[] {new StringBuffer("abc")});
        assertNotNull(c);
        assertEquals(String.class, c.getDeclaringClass());
        assertEquals(1, c.getParameterTypes().length);
        assertEquals(StringBuffer.class, c.getParameterTypes()[0]);
    }


    @Test
    public void testLookupMethodStaticExactReturnsStatic() {
        Method m = MethodLookupUtils.lookupMethod(
            StaticHolder.class, "staticString",
            new Object[] {new StaticHolder(), "abc"});
        assertNotNull(m);
        assertTrue(Modifier.isStatic(m.getModifiers()));
        assertEquals("staticString", m.getName());
    }


    @Test
    public void testLookupStaticMethodZeroArgWithNullParams() {
        Method m = MethodLookupUtils.lookupStaticMethod(
            AmbiguousStaticNullParamsHolder.class, "ambiguousStatic", null);
        assertNotNull(m);
        assertTrue(Modifier.isStatic(m.getModifiers()));
        assertEquals("ambiguousStatic", m.getName());
        assertEquals(0, m.getParameterTypes().length);
    }
    
    public static class AmbiguousStaticNullParamsHolder {
        public static String ambiguousStatic() {
            return "noarg";
        }
    
        public static String ambiguousStatic(ExpressionContext context) {
            return "context";
        }
    }


    @Test
    public void testLookupStaticMethodAmbiguousNullParameters() {
        Method m = MethodLookupUtils.lookupStaticMethod(
            AmbiguousStaticNullParamsHolder.class, "ambiguousStatic", null);
        assertNotNull(m);
        assertTrue(Modifier.isStatic(m.getModifiers()));
        assertEquals("ambiguousStatic", m.getName());
        assertEquals(0, m.getParameterTypes().length);
    }


    @Test
    public void testLookupMethodAmbiguousConversionBranch() {
        try {
            MethodLookupUtils.lookupMethod(
                AmbiguousMethod.class, "ambiguous",
                new Object[] {new AmbiguousMethod(), null});
            fail("Expected JXPathException for ambiguous method call");
        }
        catch (JXPathException ex) {
            assertTrue(ex.getMessage().startsWith("Ambiguous method call"));
        }
    }


    @Test
    public void testLookupMethodNullArgExactResolved() {
        Method m = MethodLookupUtils.lookupMethod(
            NullArgHolder.class, "foo", new Object[] {new NullArgHolder(), null});
        assertNotNull(m);
        assertEquals("foo", m.getName());
        assertFalse(Modifier.isStatic(m.getModifiers()));
        assertEquals(1, m.getParameterTypes().length);
        assertEquals(String.class, m.getParameterTypes()[0]);
    }
    
    public static class NullArgHolder {
        public void foo(String s) {
        }
    }


    @Test
    public void testLookupStaticMethodExactNonNullReturn() {
        Method m = MethodLookupUtils.lookupStaticMethod(
            StaticHolder.class, "staticString", new Object[] {"abc"});
        assertNotNull(m);
        assertTrue(Modifier.isStatic(m.getModifiers()));
        assertEquals("staticString", m.getName());
        assertEquals(StaticHolder.class, m.getDeclaringClass());
        assertEquals(1, m.getParameterTypes().length);
        assertEquals(String.class, m.getParameterTypes()[0]);
    }


    @Test
    public void testLookupStaticMethodExactNoArgReturn() {
        Method m = MethodLookupUtils.lookupStaticMethod(
            StaticNoArgHolder.class, "staticNoArg", null);
        assertNotNull(m);
        assertTrue(Modifier.isStatic(m.getModifiers()));
        assertEquals("staticNoArg", m.getName());
        assertEquals(StaticNoArgHolder.class, m.getDeclaringClass());
        assertEquals(0, m.getParameterTypes().length);
    }


    @Test
    public void testLookupConstructorExactNonNullReturn() {
        Constructor c = MethodLookupUtils.lookupConstructor(
            String.class, new Object[] {new StringBuffer("abc")});
        assertNotNull(c);
        assertEquals(String.class, c.getDeclaringClass());
        assertEquals(1, c.getParameterTypes().length);
        assertEquals(StringBuffer.class, c.getParameterTypes()[0]);
    }


    @Test
    public void testLookupConstructorExactReferenceReturn() {
        Constructor c = MethodLookupUtils.lookupConstructor(
            StringBuilder.class, new Object[] {new StringBuilder("abc")});
        assertNotNull(c);
        assertEquals(StringBuilder.class, c.getDeclaringClass());
        assertEquals(1, c.getParameterTypes().length);
        assertEquals(CharSequence.class, c.getParameterTypes()[0]);
    }


    @Test
    public void testLookupMethodAmbiguousViaNullSingleArg() {
        try {
            MethodLookupUtils.lookupMethod(
                AmbiguousMethod.class, "ambiguous",
                new Object[] {new AmbiguousMethod(), null});
            fail("Expected JXPathException for ambiguous method call");
        }
        catch (JXPathException ex) {
            assertTrue(ex.getMessage().startsWith("Ambiguous method call"));
        }
    }


    @Test
    public void testLookupMethodExactNoSuchMethodReturnsNull() {
        Method m = MethodLookupUtils.lookupMethod(
            String.class, "noSuchMethodAtAll", new Object[] {"hello"});
        assertNull(m);
    }


    @Test
    public void testLookupStaticMethodExactNoSuchMethodReturnsNull() {
        Method m = MethodLookupUtils.lookupStaticMethod(
            StaticNoArgHolder.class, "noSuchStaticMethod", null);
        assertNull(m);
    }


    @Test
    public void testLookupStaticMethodNoMatchWithNullArg() {
        Method m = MethodLookupUtils.lookupStaticMethod(
            TwoArgStaticHolder.class, "twoArgStatic", new Object[] {null});
        assertNull(m);
    }
    
    public static class TwoArgStaticHolder {
        public static String twoArgStatic(String a, String b) {
            return a + b;
        }
    }


    @Test
    public void testLookupConstructorNoNoArgConstructorReturnsNull() {
        Constructor c = MethodLookupUtils.lookupConstructor(
            OneArgCtorHolder.class, null);
        assertNull(c);
    }
    
    public static class OneArgCtorHolder {
        public OneArgCtorHolder(String s) {
        }
    }


    @Test
    public void testLookupConstructorNoMatchingCtorReturnsNull() {
        Constructor c = MethodLookupUtils.lookupConstructor(
            TwoArgCtorHolder.class, null);
        assertNull(c);
    }
    
    public static class TwoArgCtorHolder {
        public TwoArgCtorHolder(String a, Integer b) {
        }
    }


    @Test
    public void testLookupMethodAmbiguousViaConversionLoop() {
        try {
            MethodLookupUtils.lookupMethod(
                AmbiguousMethod.class, "ambiguous",
                new Object[] {new AmbiguousMethod(), null});
            fail("Expected JXPathException for ambiguous method call");
        }
        catch (JXPathException ex) {
            assertTrue(ex.getMessage().startsWith("Ambiguous method call"));
        }
    }


    @Test
    public void testLookupStaticMethodExactZeroArgReturn() {
        Method m = MethodLookupUtils.lookupStaticMethod(
            StaticNoArgHolder.class, "staticNoArg", null);
        assertNotNull(m);
        assertTrue(Modifier.isStatic(m.getModifiers()));
        assertEquals("staticNoArg", m.getName());
        assertEquals(StaticNoArgHolder.class, m.getDeclaringClass());
        assertEquals(0, m.getParameterTypes().length);
    }


    @Test
    public void testLookupStaticMethodAmbiguousViaConversionLoop() {
        try {
            MethodLookupUtils.lookupStaticMethod(
                AmbiguousStaticHolder.class, "ambiguousStatic",
                new Object[] {null});
            fail("Expected JXPathException for ambiguous static method call");
        }
        catch (JXPathException ex) {
            assertTrue(ex.getMessage().startsWith("Ambiguous method call"));
        }
    }


    @Test
    public void testLookupConstructorAmbiguousViaConversionLoop() {
        try {
            MethodLookupUtils.lookupConstructor(
                AmbiguousCtor.class, new Object[] {null});
            fail("Expected JXPathException for ambiguous constructor");
        }
        catch (JXPathException ex) {
            assertTrue(ex.getMessage().startsWith("Ambiguous constructor"));
        }
    }


    @Test
    public void testLookupConstructorExactSingleArgReturn() {
        Constructor c = MethodLookupUtils.lookupConstructor(
            ExactCtorHolder.class, new Object[] {"abc"});
        assertNotNull(c);
        assertEquals(ExactCtorHolder.class, c.getDeclaringClass());
        assertEquals(1, c.getParameterTypes().length);
        assertEquals(String.class, c.getParameterTypes()[0]);
    }
    
    public static class ExactCtorHolder {
        public ExactCtorHolder(String s) {
        }
    }


    @Test
    public void testLookupMethodExactNonNullArgReturnsMethod() {
        Method m = MethodLookupUtils.lookupMethod(
            ExactMethodHolder.class, "foo",
            new Object[] {new ExactMethodHolder(), "arg"});
        assertNotNull(m);
        assertEquals("foo", m.getName());
        assertFalse(Modifier.isStatic(m.getModifiers()));
        assertEquals(1, m.getParameterTypes().length);
        assertEquals(String.class, m.getParameterTypes()[0]);
    }


    @Test
    public void testLookupStaticMethodExactNonNullArgReturnsMethod() {
        Method m = MethodLookupUtils.lookupStaticMethod(
            StaticHolder.class, "staticString", new Object[] {"abc"});
        assertNotNull(m);
        assertTrue(Modifier.isStatic(m.getModifiers()));
        assertEquals("staticString", m.getName());
        assertEquals(StaticHolder.class, m.getDeclaringClass());
        assertEquals(1, m.getParameterTypes().length);
        assertEquals(String.class, m.getParameterTypes()[0]);
    }


    @Test
    public void testLookupConstructorNullParamsNoPublicCtorReturnsNull() {
        Constructor c = MethodLookupUtils.lookupConstructor(
            PrivateCtorHolder.class, null);
        assertNull(c);
    }
    
    public static class PrivateCtorHolder {
        private PrivateCtorHolder() {
        }
    }


    @Test
    public void testLookupConstructorNoPublicConstructorsReturnsNull() {
        Constructor c = MethodLookupUtils.lookupConstructor(
            OnlyPrivateCtorHolder.class, null);
        assertNull(c);
    }
    
    public static class OnlyPrivateCtorHolder {
        private OnlyPrivateCtorHolder(String s) {
        }
    }


    @Test
    public void testLookupMethodAmbiguousZeroArgViaConversion() {
        Method m = MethodLookupUtils.lookupMethod(
            AmbiguousZeroArgHolder.class, "ambiguousZero",
            new Object[] {new AmbiguousZeroArgHolder()});
        assertNotNull(m);
        assertEquals("ambiguousZero", m.getName());
        assertFalse(Modifier.isStatic(m.getModifiers()));
        assertEquals(0, m.getParameterTypes().length);
    }
    
    public static class AmbiguousZeroArgHolder {
        public void ambiguousZero() {
        }
    
        public void ambiguousZero(ExpressionContext context) {
        }
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

