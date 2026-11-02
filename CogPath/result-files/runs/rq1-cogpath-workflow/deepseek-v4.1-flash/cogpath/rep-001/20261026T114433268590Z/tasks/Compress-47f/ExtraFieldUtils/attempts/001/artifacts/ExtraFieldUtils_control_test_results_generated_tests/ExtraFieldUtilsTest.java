package org.apache.commons.compress.archivers.zip;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import org.junit.Test;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import java.util.zip.ZipException;
import org.junit.Test;
import org.apache.commons.compress.archivers.zip.ZipExtraField;
import org.apache.commons.compress.archivers.zip.ZipExtraField;
import org.apache.commons.compress.archivers.zip.ZipShort;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;

public class ExtraFieldUtilsTest {


    @Test
    public void testRegisterNonZipExtraFieldThrows() {
        try {
            ExtraFieldUtils.register(String.class);
            fail("Expected RuntimeException");
        } catch (final RuntimeException e) {
            assertTrue(e.getMessage().contains("doesn't implement ZipExtraField"));
        }
    }


    @Test
    public void testCreateExtraFieldUnknownId() throws Exception {
        final ZipShort id = new ZipShort(0x1234);
        final ZipExtraField ze = ExtraFieldUtils.createExtraField(id);
        assertTrue(ze instanceof UnrecognizedExtraField);
        assertEquals(id, ze.getHeaderId());
    }


    @Test
    public void testParseEmptyData() throws Exception {
        final ZipExtraField[] result = ExtraFieldUtils.parse(new byte[0]);
        assertEquals(0, result.length);
    }


    @Test
    public void testParseShortData() throws Exception {
        final ZipExtraField[] result = ExtraFieldUtils.parse(new byte[] {1, 2, 3});
        assertEquals(0, result.length);
    }


    @Test
    public void testParseUnknownField() throws Exception {
        final byte[] data = new byte[] {0x34, 0x12, 0x02, 0x00, 0x0A, 0x0B};
        final ZipExtraField[] result = ExtraFieldUtils.parse(data);
        assertEquals(1, result.length);
        assertTrue(result[0] instanceof UnrecognizedExtraField);
        assertEquals(new ZipShort(0x1234), result[0].getHeaderId());
    }


    @Test
    public void testParseCentralDirectoryData() throws Exception {
        final byte[] data = new byte[] {0x34, 0x12, 0x02, 0x00, 0x0A, 0x0B};
        final ZipExtraField[] result = ExtraFieldUtils.parse(data, false);
        assertEquals(1, result.length);
        assertTrue(result[0] instanceof UnrecognizedExtraField);
    }


    @Test
    public void testParseBadLengthThrows() throws Exception {
        final byte[] data = new byte[] {0x34, 0x12, 0x10, 0x00, 0x0A};
        try {
            ExtraFieldUtils.parse(data, true, ExtraFieldUtils.UnparseableExtraField.THROW);
            fail("Expected ZipException");
        } catch (final ZipException e) {
            assertTrue(e.getMessage().contains("bad extra field starting at"));
        }
    }


    @Test
    public void testParseBadLengthSkip() throws Exception {
        final byte[] data = new byte[] {0x34, 0x12, 0x10, 0x00, 0x0A};
        final ZipExtraField[] result =
            ExtraFieldUtils.parse(data, true, ExtraFieldUtils.UnparseableExtraField.SKIP);
        assertEquals(0, result.length);
    }


    @Test
    public void testParseBadLengthReadLocal() throws Exception {
        final byte[] data = new byte[] {0x34, 0x12, 0x10, 0x00, 0x0A};
        final ZipExtraField[] result =
            ExtraFieldUtils.parse(data, true, ExtraFieldUtils.UnparseableExtraField.READ);
        assertEquals(1, result.length);
        assertTrue(result[0] instanceof UnparseableExtraFieldData);
    }


    @Test
    public void testParseBadLengthReadCentral() throws Exception {
        final byte[] data = new byte[] {0x34, 0x12, 0x10, 0x00, 0x0A};
        final ZipExtraField[] result =
            ExtraFieldUtils.parse(data, false, ExtraFieldUtils.UnparseableExtraField.READ);
        assertEquals(1, result.length);
        assertTrue(result[0] instanceof UnparseableExtraFieldData);
    }


    @Test
    public void testMergeLocalEmpty() {
        final byte[] result = ExtraFieldUtils.mergeLocalFileDataData(new ZipExtraField[0]);
        assertEquals(0, result.length);
    }


    @Test
    public void testMergeLocalWithUnparseableHolder() throws Exception {
        final UnparseableExtraFieldData holder = new UnparseableExtraFieldData();
        holder.parseFromLocalFileData(new byte[] {0x34, 0x12, 0x02, 0x00, 0x0A, 0x0B}, 0, 6);
        final byte[] result = ExtraFieldUtils.mergeLocalFileDataData(
            new ZipExtraField[] {holder});
        assertEquals(6, result.length);
    }


    @Test
    public void testMergeCentralEmpty() {
        final byte[] result = ExtraFieldUtils.mergeCentralDirectoryData(new ZipExtraField[0]);
        assertEquals(0, result.length);
    }


    @Test
    public void testMergeCentralWithUnparseableHolder() throws Exception {
        final UnparseableExtraFieldData holder = new UnparseableExtraFieldData();
        holder.parseFromCentralDirectoryData(new byte[] {0x34, 0x12, 0x02, 0x00, 0x0A, 0x0B}, 0, 6);
        final byte[] result = ExtraFieldUtils.mergeCentralDirectoryData(
            new ZipExtraField[] {holder});
        assertEquals(6, result.length);
    }


    @Test
    public void testUnparseableExtraFieldKeys() {
        assertEquals(0, ExtraFieldUtils.UnparseableExtraField.THROW.getKey());
        assertEquals(1, ExtraFieldUtils.UnparseableExtraField.SKIP.getKey());
        assertEquals(2, ExtraFieldUtils.UnparseableExtraField.READ.getKey());
    }


    abstract static class AbstractZipExtraField implements ZipExtraField {
    }


    static class PrivateCtorExtraField implements ZipExtraField {
        private PrivateCtorExtraField() {
        }
        @Override
        public ZipShort getHeaderId() {
            return new ZipShort(0x7777);
        }
        @Override
        public ZipShort getLocalFileDataLength() {
            return new ZipShort(0);
        }
        @Override
        public ZipShort getCentralDirectoryLength() {
            return new ZipShort(0);
        }
        @Override
        public byte[] getLocalFileDataData() {
            return new byte[0];
        }
        @Override
        public byte[] getCentralDirectoryData() {
            return new byte[0];
        }
        @Override
        public void parseFromLocalFileData(final byte[] data, final int offset, final int length) {
        }
        @Override
        public void parseFromCentralDirectoryData(final byte[] data, final int offset, final int length) {
        }
    }


    @Test
    public void testRegisterAbstractClassThrows() {
        try {
            ExtraFieldUtils.register(AbstractZipExtraField.class);
            fail("Expected RuntimeException");
        } catch (final RuntimeException e) {
            assertTrue(e.getMessage().contains("is not a concrete class"));
        }
    }


    @Test
    public void testRegisterPrivateConstructorThrows() {
        try {
            ExtraFieldUtils.register(PrivateCtorExtraField.class);
            fail("Expected RuntimeException");
        } catch (final RuntimeException e) {
            assertTrue(e.getMessage().contains("no-arg constructor is not public"));
        }
    }


    @Test
    public void testCreateExtraFieldKnownId() throws Exception {
        final ZipShort asiHeaderId = new AsiExtraField().getHeaderId();
        final ZipExtraField ze = ExtraFieldUtils.createExtraField(asiHeaderId);
        assertTrue(ze instanceof AsiExtraField);
    }


    @Test
    public void testParseKnownField() throws Exception {
        final AsiExtraField asi = new AsiExtraField();
        asi.setMode(0);
        asi.setDirectory(false);
        final byte[] local = asi.getLocalFileDataData();
        final byte[] data = new byte[4 + local.length];
        System.arraycopy(asi.getHeaderId().getBytes(), 0, data, 0, 2);
        System.arraycopy(asi.getLocalFileDataLength().getBytes(), 0, data, 2, 2);
        System.arraycopy(local, 0, data, 4, local.length);
        final ZipExtraField[] result = ExtraFieldUtils.parse(data);
        assertEquals(1, result.length);
        assertTrue(result[0] instanceof AsiExtraField);
    }


    @Test
    public void testParseUnknownUnparseableKey() throws Exception {
        final byte[] data = new byte[] {0x34, 0x12, 0x10, 0x00, 0x0A};
        final java.lang.reflect.Constructor<ExtraFieldUtils.UnparseableExtraField> ctor =
            ExtraFieldUtils.UnparseableExtraField.class.getDeclaredConstructor(int.class);
        ctor.setAccessible(true);
        final ExtraFieldUtils.UnparseableExtraField bogus = ctor.newInstance(99);
        try {
            ExtraFieldUtils.parse(data, true, bogus);
            fail("Expected ZipException");
        } catch (final ZipException e) {
            assertTrue(e.getMessage().contains("unknown UnparseableExtraField key"));
        }
    }


    @Test
    public void testMergeLocalSingleField() {
        final AsiExtraField asi = new AsiExtraField();
        asi.setMode(0);
        asi.setDirectory(false);
        final byte[] result = ExtraFieldUtils.mergeLocalFileDataData(new ZipExtraField[] {asi});
        final byte[] local = asi.getLocalFileDataData();
        assertEquals(4 + local.length, result.length);
        assertEquals(asi.getHeaderId().getValue(), new ZipShort(result, 0).getValue());
        assertEquals(local.length, new ZipShort(result, 2).getValue());
    }


    @Test
    public void testMergeCentralSingleField() {
        final AsiExtraField asi = new AsiExtraField();
        asi.setMode(0);
        asi.setDirectory(false);
        final byte[] result = ExtraFieldUtils.mergeCentralDirectoryData(new ZipExtraField[] {asi});
        final byte[] central = asi.getCentralDirectoryData();
        assertEquals(4 + central.length, result.length);
        assertEquals(asi.getHeaderId().getValue(), new ZipShort(result, 0).getValue());
        assertEquals(central.length, new ZipShort(result, 2).getValue());
    }


    @Test
    public void testParseKnownFieldCentralDirectory() throws Exception {
        final AsiExtraField asi = new AsiExtraField();
        asi.setMode(0);
        asi.setDirectory(false);
        final byte[] central = asi.getCentralDirectoryData();
        final byte[] data = new byte[4 + central.length];
        System.arraycopy(asi.getHeaderId().getBytes(), 0, data, 0, 2);
        System.arraycopy(asi.getCentralDirectoryLength().getBytes(), 0, data, 2, 2);
        System.arraycopy(central, 0, data, 4, central.length);
        final ZipExtraField[] result = ExtraFieldUtils.parse(data, false);
        assertEquals(1, result.length);
        assertTrue(result[0] instanceof AsiExtraField);
        assertEquals(asi.getHeaderId(), result[0].getHeaderId());
    }


    @Test
    public void testMergeLocalUnparseableHolderWithNullData() {
        final UnparseableExtraFieldData holder = new UnparseableExtraFieldData();
        final byte[] result = ExtraFieldUtils.mergeLocalFileDataData(
            new ZipExtraField[] {holder});
        assertEquals(0, result.length);
    }


    @Test
    public void testMergeCentralSingleFieldNonNullData() {
        final AsiExtraField asi = new AsiExtraField();
        asi.setMode(0);
        asi.setDirectory(false);
        final byte[] central = asi.getCentralDirectoryData();
        assertNotNull(central);
        final byte[] result = ExtraFieldUtils.mergeCentralDirectoryData(
            new ZipExtraField[] {asi});
        assertEquals(4 + central.length, result.length);
        assertEquals(asi.getHeaderId().getValue(), new ZipShort(result, 0).getValue());
        assertEquals(central.length, new ZipShort(result, 2).getValue());
        for (int i = 0; i < central.length; i++) {
            assertEquals(central[i], result[4 + i]);
        }
    }


    @Test
    public void testMergeLocalSingleFieldNonNullData() {
        final AsiExtraField asi = new AsiExtraField();
        asi.setMode(0);
        asi.setDirectory(false);
        final byte[] local = asi.getLocalFileDataData();
        assertNotNull(local);
        final byte[] result = ExtraFieldUtils.mergeLocalFileDataData(new ZipExtraField[] {asi});
        assertEquals(4 + local.length, result.length);
        assertEquals(asi.getHeaderId().getValue(), new ZipShort(result, 0).getValue());
        assertEquals(local.length, new ZipShort(result, 2).getValue());
        for (int i = 0; i < local.length; i++) {
            assertEquals(local[i], result[4 + i]);
        }
    }


    @Test
    public void testMergeCentralOnlyUnparseableHolderWithNullData() {
        final UnparseableExtraFieldData holder = new UnparseableExtraFieldData();
        assertNull(holder.getCentralDirectoryData());
        final byte[] result = ExtraFieldUtils.mergeCentralDirectoryData(
            new ZipExtraField[] {holder});
        assertEquals(0, result.length);
    }


    @Test
    public void testParseCreateExtraFieldThrowsWrappedInZipException() throws Exception {
        ExtraFieldUtils.register(ThrowingOnSecondInstantiationExtraField.class);
        final byte[] data = new byte[] {0x66, 0x66, 0x00, 0x00};
        try {
            ExtraFieldUtils.parse(data, true);
            fail("Expected ZipException");
        } catch (final ZipException e) {
            assertNotNull(e.getCause());
            assertTrue(e.getCause() instanceof InstantiationException
                || e.getCause() instanceof IllegalAccessException);
        }
    }
    
    static class ThrowingOnSecondInstantiationExtraField implements ZipExtraField {
        private static int instantiationCount = 0;
    
        public ThrowingOnSecondInstantiationExtraField() throws InstantiationException {
            if (instantiationCount++ > 0) {
                throw new InstantiationException("simulated failure");
            }
        }
    
        @Override
        public ZipShort getHeaderId() {
            return new ZipShort(0x6666);
        }
    
        @Override
        public ZipShort getLocalFileDataLength() {
            return new ZipShort(0);
        }
    
        @Override
        public ZipShort getCentralDirectoryLength() {
            return new ZipShort(0);
        }
    
        @Override
        public byte[] getLocalFileDataData() {
            return new byte[0];
        }
    
        @Override
        public byte[] getCentralDirectoryData() {
            return new byte[0];
        }
    
        @Override
        public void parseFromLocalFileData(final byte[] data, final int offset, final int length) {
        }
    
        @Override
        public void parseFromCentralDirectoryData(final byte[] data, final int offset, final int length) {
        }
    }


    @Test
    public void testMergeCentralSingleFieldWithNonNullCentralData() {
        final AsiExtraField asi = new AsiExtraField();
        asi.setMode(0);
        asi.setDirectory(false);
        final byte[] central = asi.getCentralDirectoryData();
        assertNotNull(central);
        final byte[] result = ExtraFieldUtils.mergeCentralDirectoryData(
            new ZipExtraField[] {asi});
        assertEquals(4 + central.length, result.length);
        assertEquals(asi.getHeaderId().getValue(), new ZipShort(result, 0).getValue());
        assertEquals(central.length, new ZipShort(result, 2).getValue());
        for (int i = 0; i < central.length; i++) {
            assertEquals(central[i], result[4 + i]);
        }
    }


    static class NullLocalDataExtraField implements ZipExtraField {
        @Override
        public ZipShort getHeaderId() {
            return new ZipShort(0x4242);
        }
        @Override
        public ZipShort getLocalFileDataLength() {
            return new ZipShort(0);
        }
        @Override
        public ZipShort getCentralDirectoryLength() {
            return new ZipShort(0);
        }
        @Override
        public byte[] getLocalFileDataData() {
            return null;
        }
        @Override
        public byte[] getCentralDirectoryData() {
            return null;
        }
        @Override
        public void parseFromLocalFileData(final byte[] data, final int offset, final int length) {
        }
        @Override
        public void parseFromCentralDirectoryData(final byte[] data, final int offset, final int length) {
        }
    }
    
    @Test
    public void testNullLocalDataExtraFieldHelper() {
        final NullLocalDataExtraField f = new NullLocalDataExtraField();
        assertNull(f.getLocalFileDataData());
        assertEquals(0, f.getLocalFileDataLength().getValue());
    }


    static class NullCentralDataExtraField implements ZipExtraField {
        @Override
        public ZipShort getHeaderId() {
            return new ZipShort(0x4343);
        }
        @Override
        public ZipShort getLocalFileDataLength() {
            return new ZipShort(0);
        }
        @Override
        public ZipShort getCentralDirectoryLength() {
            return new ZipShort(0);
        }
        @Override
        public byte[] getLocalFileDataData() {
            return null;
        }
        @Override
        public byte[] getCentralDirectoryData() {
            return null;
        }
        @Override
        public void parseFromLocalFileData(final byte[] data, final int offset, final int length) {
        }
        @Override
        public void parseFromCentralDirectoryData(final byte[] data, final int offset, final int length) {
        }
    }
    
    @Test
    public void testNullCentralDataExtraFieldHelper() {
        final NullCentralDataExtraField f = new NullCentralDataExtraField();
        assertNull(f.getCentralDirectoryData());
        assertEquals(0, f.getCentralDirectoryLength().getValue());
    }


    @Test
    public void testMergeLocalSingleFieldWithNullLocalData() {
        final ZipExtraField field = new NullLocalDataExtraField();
        final byte[] result = ExtraFieldUtils.mergeLocalFileDataData(
            new ZipExtraField[] {field});
        assertEquals(4, result.length);
        assertEquals(field.getHeaderId().getValue(), new ZipShort(result, 0).getValue());
        assertEquals(0, new ZipShort(result, 2).getValue());
    }


    @Test
    public void testMergeCentralSingleFieldWithNullCentralData() {
        final ZipExtraField field = new NullCentralDataExtraField();
        final byte[] result = ExtraFieldUtils.mergeCentralDirectoryData(
            new ZipExtraField[] {field});
        assertEquals(4, result.length);
        assertEquals(field.getHeaderId().getValue(), new ZipShort(result, 0).getValue());
        assertEquals(0, new ZipShort(result, 2).getValue());
    }


    @Test
    public void testMergeCentralRegularFieldPayloadBytes() {
        final AsiExtraField asi = new AsiExtraField();
        asi.setMode(0);
        asi.setDirectory(false);
        final byte[] central = asi.getCentralDirectoryData();
        assertNotNull(central);
        final byte[] result = ExtraFieldUtils.mergeCentralDirectoryData(
            new ZipExtraField[] {asi});
        assertEquals(4 + central.length, result.length);
        assertEquals(asi.getHeaderId().getValue(), new ZipShort(result, 0).getValue());
        assertEquals(central.length, new ZipShort(result, 2).getValue());
        for (int i = 0; i < central.length; i++) {
            assertEquals(central[i], result[4 + i]);
        }
    }


    @Test
    public void testMergeLocalRegularFieldPayloadBytes() {
        final AsiExtraField asi = new AsiExtraField();
        asi.setMode(0);
        asi.setDirectory(false);
        final byte[] local = asi.getLocalFileDataData();
        assertNotNull(local);
        final byte[] result = ExtraFieldUtils.mergeLocalFileDataData(
            new ZipExtraField[] {asi});
        assertEquals(4 + local.length, result.length);
        assertEquals(asi.getHeaderId().getValue(), new ZipShort(result, 0).getValue());
        assertEquals(local.length, new ZipShort(result, 2).getValue());
        for (int i = 0; i < local.length; i++) {
            assertEquals(local[i], result[4 + i]);
        }
    }


    @Test
    public void testParseKnownFieldCentralDirectoryDispatch() throws Exception {
        final AsiExtraField asi = new AsiExtraField();
        asi.setMode(0);
        asi.setDirectory(false);
        final byte[] central = asi.getCentralDirectoryData();
        final byte[] data = new byte[4 + central.length];
        System.arraycopy(asi.getHeaderId().getBytes(), 0, data, 0, 2);
        System.arraycopy(asi.getCentralDirectoryLength().getBytes(), 0, data, 2, 2);
        System.arraycopy(central, 0, data, 4, central.length);
        final ZipExtraField[] result = ExtraFieldUtils.parse(data, false);
        assertEquals(1, result.length);
        assertTrue(result[0] instanceof AsiExtraField);
        assertEquals(asi.getHeaderId(), result[0].getHeaderId());
    }


    @Test
    public void testMergeCentralRegularFieldNonNullPayload() {
        final AsiExtraField asi = new AsiExtraField();
        asi.setMode(0);
        asi.setDirectory(false);
        final byte[] central = asi.getCentralDirectoryData();
        assertNotNull(central);
        final byte[] result = ExtraFieldUtils.mergeCentralDirectoryData(
            new ZipExtraField[] {asi});
        assertEquals(4 + central.length, result.length);
        assertEquals(asi.getHeaderId().getValue(), new ZipShort(result, 0).getValue());
        assertEquals(central.length, new ZipShort(result, 2).getValue());
        for (int i = 0; i < central.length; i++) {
            assertEquals(central[i], result[4 + i]);
        }
    }


    @Test
    public void testMergeCentralSingleFieldNonNullDataRepaired() {
        final AsiExtraField asi = new AsiExtraField();
        asi.setMode(0);
        asi.setDirectory(false);
        final byte[] central = asi.getCentralDirectoryData();
        assertNotNull(central);
        final byte[] result = ExtraFieldUtils.mergeCentralDirectoryData(
            new ZipExtraField[] {asi});
        assertEquals(4 + central.length, result.length);
        assertEquals(asi.getHeaderId().getValue(), new ZipShort(result, 0).getValue());
        assertEquals(central.length, new ZipShort(result, 2).getValue());
        for (int i = 0; i < central.length; i++) {
            assertEquals(central[i], result[4 + i]);
        }
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

