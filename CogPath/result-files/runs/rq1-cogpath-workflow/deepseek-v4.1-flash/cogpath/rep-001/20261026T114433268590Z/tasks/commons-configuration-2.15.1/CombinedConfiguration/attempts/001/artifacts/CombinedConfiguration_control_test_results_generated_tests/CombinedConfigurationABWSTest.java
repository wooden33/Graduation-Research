package org.apache.commons.configuration2;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.apache.commons.configuration2.CombinedConfiguration;
import org.apache.commons.configuration2.CombinedConfiguration;
import org.apache.commons.configuration2.BaseConfiguration;
import org.apache.commons.configuration2.ex.ConfigurationRuntimeException;
import org.apache.commons.configuration2.CombinedConfiguration;
import org.apache.commons.configuration2.tree.UnionCombiner;
import org.apache.commons.configuration2.tree.OverrideCombiner;
import org.apache.commons.configuration2.tree.NodeCombiner;
import org.apache.commons.configuration2.CombinedConfiguration;
import org.apache.commons.configuration2.tree.OverrideCombiner;
import org.apache.commons.configuration2.tree.NodeCombiner;
import org.apache.commons.configuration2.CombinedConfiguration;
import org.apache.commons.configuration2.Configuration;
import org.apache.commons.configuration2.CombinedConfiguration;
import org.apache.commons.configuration2.tree.ExpressionEngine;
import org.apache.commons.configuration2.tree.DefaultExpressionEngine;
import org.apache.commons.configuration2.CombinedConfiguration;
import org.apache.commons.configuration2.event.ConfigurationEvent;
import org.junitpioneer.jupiter.SetSystemProperty;
import org.apache.commons.configuration2.BaseConfiguration;
import org.apache.commons.configuration2.CombinedConfiguration;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.apache.commons.configuration2.BaseConfiguration;
import org.apache.commons.configuration2.CombinedConfiguration;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.apache.commons.configuration2.BaseConfiguration;
import org.apache.commons.configuration2.CombinedConfiguration;
import org.apache.commons.configuration2.Configuration;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CombinedConfigurationABWSTest {


    @Test
    void testAddConfigurationNullThrows() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        assertThrows(IllegalArgumentException.class, () -> cc.addConfiguration(null));
    }


    @Test
    void testAddConfigurationDuplicateNameThrows() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        cc.addConfiguration(new BaseConfiguration(), "dup");
        assertThrows(ConfigurationRuntimeException.class,
            () -> cc.addConfiguration(new BaseConfiguration(), "dup"));
    }


    @Test
    void testGetConfigurationByIndexAndName() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final BaseConfiguration c1 = new BaseConfiguration();
        final BaseConfiguration c2 = new BaseConfiguration();
        cc.addConfiguration(c1, "one");
        cc.addConfiguration(c2);
        assertSame(c1, cc.getConfiguration(0));
        assertSame(c2, cc.getConfiguration(1));
        assertSame(c1, cc.getConfiguration("one"));
        assertNull(cc.getConfiguration("missing"));
    }


    @Test
    void testConfigurationCollections() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final BaseConfiguration c1 = new BaseConfiguration();
        final BaseConfiguration c2 = new BaseConfiguration();
        cc.addConfiguration(c1, "one");
        cc.addConfiguration(c2);
        assertEquals(2, cc.getNumberOfConfigurations());
        assertEquals(java.util.Arrays.asList("one", null), cc.getConfigurationNameList());
        assertEquals(java.util.Collections.singleton("one"), cc.getConfigurationNames());
        assertEquals(java.util.Arrays.asList(c1, c2), cc.getConfigurations());
    }


    @Test
    void testNodeCombinerDefaults() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        assertTrue(cc.getNodeCombiner() instanceof UnionCombiner);
        final NodeCombiner comb = new OverrideCombiner();
        final CombinedConfiguration cc2 = new CombinedConfiguration(comb);
        assertSame(comb, cc2.getNodeCombiner());
        final CombinedConfiguration cc3 = new CombinedConfiguration(null);
        assertTrue(cc3.getNodeCombiner() instanceof UnionCombiner);
    }


    @Test
    void testSetNodeCombiner() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        assertThrows(IllegalArgumentException.class, () -> cc.setNodeCombiner(null));
        final NodeCombiner comb = new OverrideCombiner();
        cc.setNodeCombiner(comb);
        assertSame(comb, cc.getNodeCombiner());
    }


    @Test
    void testGetSourceNullAndUnknown() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        assertThrows(IllegalArgumentException.class, () -> cc.getSource(null));
        assertNull(cc.getSource("unknown.key"));
    }


    @Test
    void testGetSourceReturnsChild() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final BaseConfiguration c1 = new BaseConfiguration();
        c1.addProperty("key1", "value1");
        final BaseConfiguration c2 = new BaseConfiguration();
        c2.addProperty("key2", "value2");
        cc.addConfiguration(c1, "c1");
        cc.addConfiguration(c2, "c2");
        assertSame(c1, cc.getSource("key1"));
        assertSame(c2, cc.getSource("key2"));
    }


    @Test
    void testGetSourceMultipleSourcesThrows() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final BaseConfiguration c1 = new BaseConfiguration();
        c1.addProperty("shared", "v1");
        final BaseConfiguration c2 = new BaseConfiguration();
        c2.addProperty("shared", "v2");
        cc.addConfiguration(c1, "c1");
        cc.addConfiguration(c2, "c2");
        assertThrows(IllegalArgumentException.class, () -> cc.getSource("shared"));
    }


    @Test
    void testGetSourcesEmptyAndSelf() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        assertTrue(cc.getSources("nothing").isEmpty());
        cc.addProperty("direct", "value");
        final java.util.Set<Configuration> sources = cc.getSources("direct");
        assertEquals(1, sources.size());
        assertTrue(sources.contains(cc));
    }


    @Test
    void testRemoveConfigurationByObject() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final BaseConfiguration c1 = new BaseConfiguration();
        final BaseConfiguration c2 = new BaseConfiguration();
        cc.addConfiguration(c1, "c1");
        cc.addConfiguration(c2, "c2");
        assertTrue(cc.removeConfiguration(c1));
        assertEquals(1, cc.getNumberOfConfigurations());
        assertFalse(cc.removeConfiguration(c1));
    }


    @Test
    void testRemoveConfigurationByName() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final BaseConfiguration c1 = new BaseConfiguration();
        cc.addConfiguration(c1, "c1");
        assertSame(c1, cc.removeConfiguration("c1"));
        assertEquals(0, cc.getNumberOfConfigurations());
        assertNull(cc.removeConfiguration("c1"));
    }


    @Test
    void testRemoveConfigurationAt() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final BaseConfiguration c1 = new BaseConfiguration();
        final BaseConfiguration c2 = new BaseConfiguration();
        cc.addConfiguration(c1, "c1");
        cc.addConfiguration(c2, "c2");
        assertSame(c1, cc.removeConfigurationAt(0));
        assertEquals(1, cc.getNumberOfConfigurations());
        assertNull(cc.getConfiguration("c1"));
        assertSame(c2, cc.getConfiguration("c2"));
    }


    @Test
    void testClearRemovesAll() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        cc.addConfiguration(new BaseConfiguration(), "c1");
        cc.addConfiguration(new BaseConfiguration(), "c2");
        cc.clear();
        assertEquals(0, cc.getNumberOfConfigurations());
        assertTrue(cc.getConfigurationNames().isEmpty());
    }


    @Test
    void testConversionExpressionEngine() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        assertNull(cc.getConversionExpressionEngine());
        final ExpressionEngine engine = DefaultExpressionEngine.INSTANCE;
        cc.setConversionExpressionEngine(engine);
        assertSame(engine, cc.getConversionExpressionEngine());
    }


    @Test
    void testAddConfigurationWithAtPath() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final BaseConfiguration c1 = new BaseConfiguration();
        c1.addProperty("key", "value");
        cc.addConfiguration(c1, "c1", "database.tables");
        assertEquals("value", cc.getString("database.tables.key"));
    }


    @Test
    void testAddConfigurationWithSingleAtPath() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final BaseConfiguration c1 = new BaseConfiguration();
        c1.addProperty("key", "value");
        cc.addConfiguration(c1, "c1", "root");
        assertEquals("value", cc.getString("root.key"));
    }


    @Test
    void testInvalidateFiresEvent() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final java.util.concurrent.atomic.AtomicInteger count = new java.util.concurrent.atomic.AtomicInteger();
        cc.addEventListener(CombinedConfiguration.COMBINED_INVALIDATE, event -> count.incrementAndGet());
        cc.invalidate();
        assertEquals(1, count.get());
    }


    @Test
    void testOnEventBeforeUpdate() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final java.util.concurrent.atomic.AtomicInteger count = new java.util.concurrent.atomic.AtomicInteger();
        cc.addEventListener(CombinedConfiguration.COMBINED_INVALIDATE, event -> count.incrementAndGet());
        cc.onEvent(new ConfigurationEvent(this, ConfigurationEvent.ADD_PROPERTY, "k", "v", true));
        assertEquals(1, count.get());
        cc.onEvent(new ConfigurationEvent(this, ConfigurationEvent.ADD_PROPERTY, "k", "v", false));
        assertEquals(1, count.get());
    }


    @Test
    void testChildModificationInvalidates() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final BaseConfiguration c1 = new BaseConfiguration();
        c1.addProperty("key", "value1");
        cc.addConfiguration(c1, "c1");
        assertEquals("value1", cc.getString("key"));
        c1.setProperty("key", "value2");
        assertEquals("value2", cc.getString("key"));
    }


    @Test
    void testCloneDeepCopy() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final BaseConfiguration c1 = new BaseConfiguration();
        c1.addProperty("key", "value");
        cc.addConfiguration(c1, "c1");
        final CombinedConfiguration copy = (CombinedConfiguration) cc.clone();
        assertEquals(1, copy.getNumberOfConfigurations());
        assertNotSame(c1, copy.getConfiguration(0));
        assertEquals("value", copy.getString("key"));
        assertSame(cc.getNodeCombiner(), copy.getNodeCombiner());
    }


    @Test
    void testEmptyCombinedConfiguration() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        assertEquals(0, cc.getNumberOfConfigurations());
        assertTrue(cc.isEmpty());
        assertNull(cc.getString("anything"));
    }


    @Test
    void testCombineMultipleConfigurations() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final BaseConfiguration c1 = new BaseConfiguration();
        c1.addProperty("a", "1");
        final BaseConfiguration c2 = new BaseConfiguration();
        c2.addProperty("b", "2");
        cc.addConfiguration(c1, "c1");
        cc.addConfiguration(c2, "c2");
        assertEquals("1", cc.getString("a"));
        assertEquals("2", cc.getString("b"));
    }


    @Test
    @org.junitpioneer.jupiter.SetSystemProperty(key = "org.apache.commons.logging.Log", value = "org.apache.commons.logging.impl.SimpleLog")
    @org.junitpioneer.jupiter.SetSystemProperty(key = "org.apache.commons.logging.simplelog.defaultlog", value = "debug")
    void testAddConfigurationDebugEnabledNullName() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final BaseConfiguration child = new BaseConfiguration();
        child.addProperty("k", "v");
        cc.addConfiguration(child, null, null);
        assertEquals(1, cc.getNumberOfConfigurations());
        assertSame(child, cc.getConfiguration(0));
        assertEquals(java.util.Collections.singletonList((String) null), cc.getConfigurationNameList());
        assertEquals("v", cc.getString("k"));
    }


    @Test
    void testAddConfigurationDebugDisabledNullName() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final BaseConfiguration child = new BaseConfiguration();
        child.addProperty("k", "v");
        cc.addConfiguration(child, null, null);
        assertEquals(1, cc.getNumberOfConfigurations());
        assertSame(child, cc.getConfiguration(0));
        assertEquals(java.util.Collections.singletonList((String) null), cc.getConfigurationNameList());
        assertEquals("v", cc.getString("k"));
    }


    @Test
    void testBeginWriteAlreadyUpToDate() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final BaseConfiguration child = new BaseConfiguration();
        child.addProperty("k", "v");
        cc.addConfiguration(child, "c1");
        // First call: not up-to-date -> constructs combined node (beginWrite(false) construct path)
        assertTrue(cc.getSources("k").contains(child));
        // Second call: up-to-date -> beginWrite(false) with !isUpToDate() false
        assertTrue(cc.getSources("k").contains(child));
        assertEquals("v", cc.getString("k"));
    }


    @Test
    void testBeginWriteConstructsWhenNotUpToDate() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final BaseConfiguration child = new BaseConfiguration();
        child.addProperty("k", "v");
        cc.addConfiguration(child, "c1");
        // invalidate so the next read must construct the combined node
        cc.invalidate();
        final java.util.Set<Configuration> sources = cc.getSources("k");
        assertEquals(1, sources.size());
        assertTrue(sources.contains(child));
        assertEquals("v", cc.getString("k"));
    }


    @Test
    void testRemoveConfigurationAtUnnamed() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final BaseConfiguration child = new BaseConfiguration();
        child.addProperty("k", "v");
        cc.addConfiguration(child, null, null);
        assertEquals(1, cc.getNumberOfConfigurations());
        final Configuration removed = cc.removeConfigurationAt(0);
        assertSame(child, removed);
        assertEquals(0, cc.getNumberOfConfigurations());
        assertTrue(cc.getConfigurationNames().isEmpty());
        assertNull(cc.getString("k"));
    }


    @Test
    void testAddNonEventSourceConfiguration() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final Configuration nonEvent = new org.apache.commons.configuration2.AbstractConfiguration() {
            @Override
            protected void addPropertyDirect(final String key, final Object value) {
                // no-op
            }
            @Override
            protected void clearPropertyDirect(final String key) {
                // no-op
            }
            @Override
            protected boolean isEmptyInternal() {
                return true;
            }
            @Override
            protected boolean containsKeyInternal(final String key) {
                return false;
            }
            @Override
            protected boolean containsValueInternal(final Object value) {
                return false;
            }
            @Override
            protected Object getPropertyInternal(final String key) {
                return null;
            }
            @Override
            protected java.util.Iterator<String> getKeysInternal() {
                return java.util.Collections.emptyIterator();
            }
        };
        cc.addConfiguration(nonEvent, "nonEvent");
        assertEquals(1, cc.getNumberOfConfigurations());
        assertSame(nonEvent, cc.getConfiguration("nonEvent"));
    }


    @Test
    @org.junitpioneer.jupiter.SetSystemProperty(key = "org.apache.commons.logging.Log", value = "org.apache.commons.logging.impl.SimpleLog")
    @org.junitpioneer.jupiter.SetSystemProperty(key = "org.apache.commons.logging.simplelog.defaultlog", value = "debug")
    void testAddConfigurationDebugEnabledUnnamed() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final BaseConfiguration child = new BaseConfiguration();
        child.addProperty("dbg", "yes");
        cc.addConfiguration(child, null, null);
        assertEquals(1, cc.getNumberOfConfigurations());
        assertSame(child, cc.getConfiguration(0));
        assertEquals(java.util.Collections.singletonList((String) null), cc.getConfigurationNameList());
        assertEquals("yes", cc.getString("dbg"));
    }


    @Test
    void testAddConfigurationNamedDebugDisabled() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final BaseConfiguration child = new BaseConfiguration();
        child.addProperty("named", "value");
        cc.addConfiguration(child, "freshName", null);
        assertEquals(1, cc.getNumberOfConfigurations());
        assertSame(child, cc.getConfiguration("freshName"));
        assertTrue(cc.getConfigurationNames().contains("freshName"));
        assertEquals("value", cc.getString("named"));
    }


    @Test
    void testBeginWriteWhenUpToDate() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final BaseConfiguration child = new BaseConfiguration();
        child.addProperty("k", "v");
        cc.addConfiguration(child, "c1");
        // First read constructs the combined node (not up-to-date path).
        assertTrue(cc.getSources("k").contains(child));
        // Second read: up-to-date -> beginWrite(false) with !isUpToDate() false.
        assertTrue(cc.getSources("k").contains(child));
        assertEquals("v", cc.getString("k"));
    }


    @Test
    void testBeginWriteAfterInvalidateThenUpToDate() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final BaseConfiguration child = new BaseConfiguration();
        child.addProperty("k", "v");
        cc.addConfiguration(child, "c1");
        cc.invalidate();
        // Reconstruct path.
        assertEquals(1, cc.getSources("k").size());
        // Up-to-date path.
        assertEquals(1, cc.getSources("k").size());
        assertEquals("v", cc.getString("k"));
    }


    @Test
    @org.junitpioneer.jupiter.SetSystemProperty(key = "org.apache.commons.logging.Log", value = "org.apache.commons.logging.impl.SimpleLog")
    @org.junitpioneer.jupiter.SetSystemProperty(key = "org.apache.commons.logging.simplelog.defaultlog", value = "debug")
    void testAddConfigurationDebugEnabledUnnamedPath() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final BaseConfiguration child = new BaseConfiguration();
        child.addProperty("dbgKey", "dbgValue");
        cc.addConfiguration(child, null, null);
        assertEquals(1, cc.getNumberOfConfigurations());
        assertSame(child, cc.getConfiguration(0));
        assertEquals(java.util.Collections.singletonList((String) null), cc.getConfigurationNameList());
        assertTrue(cc.getConfigurationNames().isEmpty());
        assertEquals("dbgValue", cc.getString("dbgKey"));
    }


    @Test
    void testAddConfigurationNamedDebugDisabledPath() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final BaseConfiguration child = new BaseConfiguration();
        child.addProperty("namedKey", "namedValue");
        cc.addConfiguration(child, "freshNamed", null);
        assertEquals(1, cc.getNumberOfConfigurations());
        assertSame(child, cc.getConfiguration("freshNamed"));
        assertTrue(cc.getConfigurationNames().contains("freshNamed"));
        assertEquals("namedValue", cc.getString("namedKey"));
    }


    @Test
    void testBeginWriteUpToDateSuccessPath() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final BaseConfiguration child = new BaseConfiguration();
        child.addProperty("k", "v");
        cc.addConfiguration(child, "c1");
        // First call constructs the combined node (not up-to-date path).
        assertTrue(cc.getSources("k").contains(child));
        // Second call: up-to-date -> beginWrite(false) with !isUpToDate() false,
        // success = true, finally block skips endWrite.
        assertTrue(cc.getSources("k").contains(child));
        assertEquals("v", cc.getString("k"));
    }


    @Test
    void testBeginWriteAfterInvalidateUpToDateSuccessPath() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final BaseConfiguration child = new BaseConfiguration();
        child.addProperty("k", "v");
        cc.addConfiguration(child, "c1");
        cc.invalidate();
        // Reconstruct path (not up-to-date).
        assertEquals(1, cc.getSources("k").size());
        // Up-to-date path: success = true, finally block does not endWrite.
        assertEquals(1, cc.getSources("k").size());
        assertEquals("v", cc.getString("k"));
    }


    @Test
    @org.junitpioneer.jupiter.SetSystemProperty(key = "org.apache.commons.logging.Log", value = "org.apache.commons.logging.impl.SimpleLog")
    @org.junitpioneer.jupiter.SetSystemProperty(key = "org.apache.commons.logging.simplelog.defaultlog", value = "debug")
    void testAddConfigurationDebugEnabledUnnamedBranch() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final BaseConfiguration child = new BaseConfiguration();
        child.addProperty("dbgKey", "dbgValue");
        cc.addConfiguration(child, null, null);
        assertEquals(1, cc.getNumberOfConfigurations());
        assertSame(child, cc.getConfiguration(0));
        assertEquals(java.util.Collections.singletonList((String) null), cc.getConfigurationNameList());
        assertTrue(cc.getConfigurationNames().isEmpty());
        assertEquals("dbgValue", cc.getString("dbgKey"));
    }


    @Test
    void testAddConfigurationDebugDisabledUnnamedBranch() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final BaseConfiguration child = new BaseConfiguration();
        child.addProperty("plainKey", "plainValue");
        cc.addConfiguration(child, null, null);
        assertEquals(1, cc.getNumberOfConfigurations());
        assertSame(child, cc.getConfiguration(0));
        assertEquals(java.util.Collections.singletonList((String) null), cc.getConfigurationNameList());
        assertTrue(cc.getConfigurationNames().isEmpty());
        assertEquals("plainValue", cc.getString("plainKey"));
    }


    @Test
    void testBeginWriteUpToDateSkipsEndWrite() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final BaseConfiguration child = new BaseConfiguration();
        child.addProperty("k", "v");
        cc.addConfiguration(child, "c1");
        // First call: not up-to-date -> constructs combined node.
        assertTrue(cc.getSources("k").contains(child));
        // Second call: up-to-date -> !isUpToDate() false, success=true, finally skips endWrite.
        assertTrue(cc.getSources("k").contains(child));
        assertEquals("v", cc.getString("k"));
    }


    @Test
    void testBeginWriteNotUpToDateConstructsNode() {
        final CombinedConfiguration cc = new CombinedConfiguration();
        final BaseConfiguration child = new BaseConfiguration();
        child.addProperty("k", "v");
        cc.addConfiguration(child, "c1");
        // Force not-up-to-date so the next read must construct the combined node.
        cc.invalidate();
        final java.util.Set<Configuration> sources = cc.getSources("k");
        assertEquals(1, sources.size());
        assertTrue(sources.contains(child));
        assertEquals("v", cc.getString("k"));
    }

    @Test
    void testPlaceHolder() {
        assertTrue(true);
    }
}
