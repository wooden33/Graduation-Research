package org.apache.commons.collections4.functors;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import org.apache.commons.collections4.Factory;
import org.apache.commons.collections4.Factory;
import org.apache.commons.collections4.FunctorException;

public class PrototypeFactoryTest {


    @Test
    public void testNullPrototypeReturnsNullConstantFactory() {
        final Factory<Object> factory = PrototypeFactory.prototypeFactory(null);
        assertNotNull(factory);
        assertNull(factory.create());
        assertNull(factory.create());
    }


    @Test
    public void testCloneablePrototypeUsesCloneMethod() {
        final CloneablePrototype prototype = new CloneablePrototype("value");
        final Factory<CloneablePrototype> factory = PrototypeFactory.prototypeFactory(prototype);
        assertNotNull(factory);
        assertTrue(factory instanceof PrototypeFactory.PrototypeCloneFactory);
        final CloneablePrototype first = factory.create();
        final CloneablePrototype second = factory.create();
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second);
        assertNotSame(prototype, first);
        assertEquals("value", first.getValue());
        assertEquals("value", second.getValue());
    }
    
    /**
     * Helper prototype type exposing a public clone method.
     */
    public static class CloneablePrototype implements Cloneable {
        private final String value;
    
        public CloneablePrototype(final String value) {
            this.value = value;
        }
    
        public String getValue() {
            return value;
        }
    
        @Override
        public CloneablePrototype clone() {
            return new CloneablePrototype(value);
        }
    }


    @Test
    public void testCopyConstructorPrototypeUsesInstantiateFactory() {
        final CopyConstructorPrototype prototype = new CopyConstructorPrototype("value");
        final Factory<CopyConstructorPrototype> factory = PrototypeFactory.prototypeFactory(prototype);
        assertNotNull(factory);
        assertTrue(factory instanceof InstantiateFactory);
        final CopyConstructorPrototype first = factory.create();
        final CopyConstructorPrototype second = factory.create();
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second);
        assertNotSame(prototype, first);
        assertEquals("value", first.getValue());
        assertEquals("value", second.getValue());
    }
    
    /**
     * Helper prototype type exposing a public copy constructor (no public clone method).
     */
    public static class CopyConstructorPrototype {
        private final String value;
    
        public CopyConstructorPrototype(final String value) {
            this.value = value;
        }
    
        public CopyConstructorPrototype(final CopyConstructorPrototype other) {
            this.value = other.value;
        }
    
        public String getValue() {
            return value;
        }
    }


    @Test
    public void testSerializablePrototypeUsesSerializationFactory() {
        final SerializablePrototype prototype = new SerializablePrototype("value");
        final Factory<SerializablePrototype> factory = PrototypeFactory.prototypeFactory(prototype);
        assertNotNull(factory);
        assertTrue(factory instanceof PrototypeFactory.PrototypeSerializationFactory);
        final SerializablePrototype first = factory.create();
        final SerializablePrototype second = factory.create();
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second);
        assertNotSame(prototype, first);
        assertEquals("value", first.getValue());
        assertEquals("value", second.getValue());
    }
    
    /**
     * Helper prototype type that is serializable but exposes no public clone method
     * and no copy constructor, forcing the serialization-based cloning strategy.
     */
    public static class SerializablePrototype implements java.io.Serializable {
        private static final long serialVersionUID = 1L;
    
        private final String value;
    
        public SerializablePrototype(final String value) {
            this.value = value;
        }
    
        public String getValue() {
            return value;
        }
    }


    @Test(expected = IllegalArgumentException.class)
    public void testNonCloneablePrototypeThrowsIllegalArgumentException() {
        PrototypeFactory.prototypeFactory(new NonCloneablePrototype("value"));
    }
    
    /**
     * Helper prototype type that is neither cloneable, nor has a copy constructor,
     * nor is serializable, forcing prototypeFactory to reject it.
     */
    public static class NonCloneablePrototype {
        private final String value;
    
        public NonCloneablePrototype(final String value) {
            this.value = value;
        }
    
        public String getValue() {
            return value;
        }
    }


    @Test
    public void testCloneFactoryThrowsFunctorExceptionOnInvocationTargetException() {
        final ThrowingClonePrototype prototype = new ThrowingClonePrototype();
        final Factory<ThrowingClonePrototype> factory = PrototypeFactory.prototypeFactory(prototype);
        assertNotNull(factory);
        try {
            factory.create();
            fail("Expected FunctorException");
        } catch (final FunctorException ex) {
            assertNotNull(ex.getCause());
            assertTrue(ex.getCause() instanceof java.lang.reflect.InvocationTargetException);
        }
    }
    
    /**
     * Helper prototype type exposing a public clone method that always throws.
     */
    public static class ThrowingClonePrototype implements Cloneable {
        @Override
        public ThrowingClonePrototype clone() {
            throw new IllegalStateException("clone failed");
        }
    }


    @Test
    public void testSerializationFactoryThrowsFunctorExceptionOnIOException() {
        final NonSerializableFieldPrototype prototype = new NonSerializableFieldPrototype();
        final Factory<NonSerializableFieldPrototype> factory = PrototypeFactory.prototypeFactory(prototype);
        assertNotNull(factory);
        assertTrue(factory instanceof PrototypeFactory.PrototypeSerializationFactory);
        try {
            factory.create();
            fail("Expected FunctorException");
        } catch (final FunctorException ex) {
            assertNotNull(ex.getCause());
            assertTrue(ex.getCause() instanceof java.io.IOException);
        }
    }
    
    /**
     * Helper prototype type that is serializable but holds a non-serializable field,
     * forcing serialization to fail with an IOException.
     */
    public static class NonSerializableFieldPrototype implements java.io.Serializable {
        private static final long serialVersionUID = 1L;
    
        private final Object nonSerializableField = new Object();
    }


    @Test
    public void testCloneFactoryFindCloneMethodThrowsWhenMissing() throws Exception {
        final CloneablePrototype prototype = new CloneablePrototype("value");
        final Factory<CloneablePrototype> factory = PrototypeFactory.prototypeFactory(prototype);
        assertTrue(factory instanceof PrototypeFactory.PrototypeCloneFactory);
    
        // Simulate the post-deserialization state where the transient clone method is null
        final java.lang.reflect.Field cloneMethodField =
            factory.getClass().getDeclaredField("iCloneMethod");
        cloneMethodField.setAccessible(true);
        cloneMethodField.set(factory, null);
    
        // Replace the prototype with one whose class has no public clone method
        final java.lang.reflect.Field prototypeField =
            factory.getClass().getDeclaredField("iPrototype");
        prototypeField.setAccessible(true);
        prototypeField.set(factory, new NonCloneablePrototype("value"));
    
        try {
            factory.create();
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException ex) {
            assertTrue(ex.getMessage().contains("clone method must exist and be public"));
        }
    }


    @Test
    public void testCloneFactoryRefindsCloneMethodAfterSerialization() throws Exception {
        final CloneablePrototype prototype = new CloneablePrototype("value");
        final Factory<CloneablePrototype> factory = PrototypeFactory.prototypeFactory(prototype);
        assertTrue(factory instanceof PrototypeFactory.PrototypeCloneFactory);
    
        // PrototypeCloneFactory is intentionally not serializable (COLLECTIONS-580),
        // so serialization must fail with NotSerializableException.
        final java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        final java.io.ObjectOutputStream oos = new java.io.ObjectOutputStream(baos);
        try {
            oos.writeObject(factory);
            fail("Expected NotSerializableException");
        } catch (final java.io.NotSerializableException ex) {
            assertTrue(ex.getMessage().contains("PrototypeCloneFactory"));
        } finally {
            oos.close();
        }
    
        // The transient clone method refinding logic is still exercised directly:
        // simulate the post-deserialization state where iCloneMethod is null.
        final java.lang.reflect.Field cloneMethodField =
            factory.getClass().getDeclaredField("iCloneMethod");
        cloneMethodField.setAccessible(true);
        cloneMethodField.set(factory, null);
    
        final CloneablePrototype created = factory.create();
        assertNotNull(created);
        assertNotSame(prototype, created);
        assertEquals("value", created.getValue());
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

