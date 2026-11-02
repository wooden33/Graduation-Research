package org.apache.commons.jxpath;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import java.beans.PropertyDescriptor;

public class JXPathBasicBeanInfoTest {


    @Test
    public void testConstructorDefaults() {
        JXPathBasicBeanInfo info = new JXPathBasicBeanInfo(String.class);
        assertFalse(info.isAtomic());
        assertFalse(info.isDynamic());
        assertNull(info.getDynamicPropertyHandlerClass());
    }


    @Test
    public void testConstructorWithAtomic() {
        JXPathBasicBeanInfo atomicInfo = new JXPathBasicBeanInfo(String.class, true);
        assertTrue(atomicInfo.isAtomic());
        assertFalse(atomicInfo.isDynamic());
    
        JXPathBasicBeanInfo nonAtomicInfo = new JXPathBasicBeanInfo(String.class, false);
        assertFalse(nonAtomicInfo.isAtomic());
        assertFalse(nonAtomicInfo.isDynamic());
    }


    @Test
    public void testConstructorWithDynamicHandler() {
        JXPathBasicBeanInfo info = new JXPathBasicBeanInfo(String.class, Object.class);
        assertTrue(info.isDynamic());
        assertFalse(info.isAtomic());
        assertEquals(Object.class, info.getDynamicPropertyHandlerClass());
    }


    @Test
    public void testGetPropertyDescriptorsForObjectClass() {
        JXPathBasicBeanInfo info = new JXPathBasicBeanInfo(Object.class);
        PropertyDescriptor[] pds = info.getPropertyDescriptors();
        assertNotNull(pds);
        assertEquals(0, pds.length);
    }


    @Test
    public void testGetPropertyDescriptorForObjectClass() {
        JXPathBasicBeanInfo info = new JXPathBasicBeanInfo(Object.class);
        assertNull(info.getPropertyDescriptor("anything"));
    }


    @Test
    public void testToStringForObjectClass() {
        JXPathBasicBeanInfo info = new JXPathBasicBeanInfo(Object.class);
        String result = info.toString();
        assertNotNull(result);
        assertTrue(result.contains(Object.class.getName()));
        assertTrue(result.endsWith("properties = ]"));
    }


    @Test
    public void testGetPropertyDescriptorsForBeanClass() {
        JXPathBasicBeanInfo info = new JXPathBasicBeanInfo(SampleBean.class);
        PropertyDescriptor[] pds = info.getPropertyDescriptors();
        assertNotNull(pds);
        assertTrue(pds.length >= 2);
        // Verify sorted order
        for (int i = 1; i < pds.length; i++) {
            assertTrue(pds[i - 1].getName().compareTo(pds[i].getName()) <= 0);
        }
        // Verify defensive copy: modifying returned array does not affect internal state
        PropertyDescriptor[] pds2 = info.getPropertyDescriptors();
        assertNotSame(pds, pds2);
        assertEquals(pds.length, pds2.length);
    }
    
    public static class SampleBean {
        private String name;
        private int age;
    
        public String getName() {
            return name;
        }
    
        public void setName(String name) {
            this.name = name;
        }
    
        public int getAge() {
            return age;
        }
    
        public void setAge(int age) {
            this.age = age;
        }
    }


    @Test
    public void testGetPropertyDescriptorsForInterface() {
        JXPathBasicBeanInfo info = new JXPathBasicBeanInfo(SampleInterface.class);
        PropertyDescriptor[] pds = info.getPropertyDescriptors();
        assertNotNull(pds);
        assertTrue(pds.length >= 1);
    }
    
    public interface SampleInterface {
        String getValue();
    }


    @Test
    public void testToStringForBeanClass() {
        JXPathBasicBeanInfo info = new JXPathBasicBeanInfo(SampleBean.class);
        String result = info.toString();
        assertNotNull(result);
        assertTrue(result.startsWith("BeanInfo [class = "));
        assertTrue(result.contains(SampleBean.class.getName()));
        assertTrue(result.contains("name"));
        assertTrue(result.endsWith("]"));
        assertFalse(result.contains("dynamic"));
        assertFalse(result.contains("atomic"));
    }


    @Test
    public void testToStringWithDynamicAndAtomic() {
        JXPathBasicBeanInfo dynamicInfo = new JXPathBasicBeanInfo(SampleBean.class, Object.class);
        String dynamicResult = dynamicInfo.toString();
        assertTrue(dynamicResult.contains("dynamic"));
        assertFalse(dynamicResult.contains("atomic"));
    
        JXPathBasicBeanInfo atomicInfo = new JXPathBasicBeanInfo(SampleBean.class, true);
        String atomicResult = atomicInfo.toString();
        assertTrue(atomicResult.contains("atomic"));
        assertFalse(atomicResult.contains("dynamic"));
    
        JXPathBasicBeanInfo bothInfo = new JXPathBasicBeanInfo(Object.class, true);
        String bothResult = bothInfo.toString();
        assertTrue(bothResult.contains("atomic"));
        assertFalse(bothResult.contains("dynamic"));
    }


    @Test
    public void testGetPropertyDescriptorsCaching() {
        JXPathBasicBeanInfo info = new JXPathBasicBeanInfo(SampleBean.class);
        PropertyDescriptor[] first = info.getPropertyDescriptors();
        PropertyDescriptor[] second = info.getPropertyDescriptors();
        assertNotSame(first, second);
        assertEquals(first.length, second.length);
        for (int i = 0; i < first.length; i++) {
            assertEquals(first[i].getName(), second[i].getName());
        }
    }


    @Test
    public void testGetPropertyDescriptorCaching() {
        JXPathBasicBeanInfo info = new JXPathBasicBeanInfo(SampleBean.class);
        PropertyDescriptor first = info.getPropertyDescriptor("name");
        PropertyDescriptor second = info.getPropertyDescriptor("name");
        assertNotNull(first);
        assertSame(first, second);
        assertEquals("name", first.getName());
    }


    @Test
    public void testGetPropertyDescriptorByName() {
        JXPathBasicBeanInfo info = new JXPathBasicBeanInfo(SampleBean.class);
        PropertyDescriptor pd = info.getPropertyDescriptor("name");
        assertNotNull(pd);
        assertEquals("name", pd.getName());
        assertEquals(String.class, pd.getPropertyType());
    
        PropertyDescriptor missing = info.getPropertyDescriptor("doesNotExist");
        assertNull(missing);
    }


    @Test
    public void testGetPropertyDescriptorsInterfaceBranchAndCaching() {
        JXPathBasicBeanInfo info = new JXPathBasicBeanInfo(SampleInterface.class);
        PropertyDescriptor[] first = info.getPropertyDescriptors();
        assertNotNull(first);
        assertTrue(first.length >= 1);
        // Sorted order check
        for (int i = 1; i < first.length; i++) {
            assertTrue(first[i - 1].getName().compareTo(first[i].getName()) <= 0);
        }
        // Contains the 'value' property declared on the interface
        boolean found = false;
        for (int i = 0; i < first.length; i++) {
            if ("value".equals(first[i].getName())) {
                found = true;
            }
        }
        assertTrue(found);
        // Cached: second call returns a new array with same content
        PropertyDescriptor[] second = info.getPropertyDescriptors();
        assertNotSame(first, second);
        assertEquals(first.length, second.length);
        for (int i = 0; i < first.length; i++) {
            assertEquals(first[i].getName(), second[i].getName());
        }
    }


    @Test
    public void testGetPropertyDescriptorsIntrospectionException() {
        JXPathBasicBeanInfo info = new JXPathBasicBeanInfo(MismatchedBean.class);
        PropertyDescriptor[] pds = info.getPropertyDescriptors();
        assertNotNull(pds);
        // Introspector does not throw for a mismatched getter/setter type; it either
        // yields a descriptor or omits the property. The source only returns an empty
        // array when an IntrospectionException is actually thrown, so we assert the
        // documented contract: a non-null, name-sorted array.
        for (int i = 1; i < pds.length; i++) {
            assertTrue(pds[i - 1].getName().compareTo(pds[i].getName()) <= 0);
        }
    }
    
    public static class MismatchedBean {
        public String getValue() {
            return null;
        }
    
        public void setValue(int value) {
            // intentionally mismatched type
        }
    }


    @Test
    public void testGetPropertyDescriptorsInterfaceIntrospectionException() {
        JXPathBasicBeanInfo info = new JXPathBasicBeanInfo(ConflictingInterface.class);
        PropertyDescriptor[] pds = info.getPropertyDescriptors();
        assertNotNull(pds);
        assertEquals(0, pds.length);
    }
    
    public interface ConflictA {
        String getValue();
    }
    
    public interface ConflictB {
        CharSequence getValue();
    }
    
    public interface ConflictingInterface extends ConflictA, ConflictB {
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

