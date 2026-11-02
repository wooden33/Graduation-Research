package org.jsoup.parser;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;

public class TagTest {


    @Test
    public void testKnownBlockTagBasics() {
        Tag div = Tag.valueOf("div");
        assertEquals("div", div.getName());
        assertEquals("div", div.normalName());
        assertEquals("div", div.toString());
        assertTrue(div.isBlock());
        assertTrue(div.formatAsBlock());
        assertTrue(div.canContainBlock());
        assertFalse(div.isInline());
        assertFalse(div.isEmpty());
        assertFalse(div.isSelfClosing());
        assertTrue(div.isKnownTag());
        assertTrue(Tag.isKnownTag("div"));
        assertFalse(div.preserveWhitespace());
        assertFalse(div.isFormListed());
        assertFalse(div.isFormSubmittable());
        assertFalse(div.isData());
    }


    @Test
    public void testKnownInlineTag() {
        Tag span = Tag.valueOf("span");
        assertFalse(span.isBlock());
        assertFalse(span.formatAsBlock());
        assertFalse(span.canContainBlock());
        assertTrue(span.isInline());
        assertTrue(span.isKnownTag());
        assertFalse(span.isEmpty());
        assertFalse(span.isSelfClosing());
    }


    @Test
    public void testEmptyTag() {
        Tag img = Tag.valueOf("img");
        assertTrue(img.isEmpty());
        assertTrue(img.isSelfClosing());
        assertFalse(img.isData());
        assertTrue(img.isKnownTag());
    }


    @Test
    public void testPreserveWhitespace() {
        assertTrue(Tag.valueOf("pre").preserveWhitespace());
        assertTrue(Tag.valueOf("textarea").preserveWhitespace());
        assertTrue(Tag.valueOf("title").preserveWhitespace());
        assertTrue(Tag.valueOf("plaintext").preserveWhitespace());
        assertFalse(Tag.valueOf("div").preserveWhitespace());
    }


    @Test
    public void testFormFlags() {
        Tag input = Tag.valueOf("input");
        assertTrue(input.isFormListed());
        assertTrue(input.isFormSubmittable());
    
        Tag select = Tag.valueOf("select");
        assertTrue(select.isFormListed());
        assertTrue(select.isFormSubmittable());
    
        Tag textarea = Tag.valueOf("textarea");
        assertTrue(textarea.isFormListed());
        assertTrue(textarea.isFormSubmittable());
    
        Tag button = Tag.valueOf("button");
        assertTrue(button.isFormListed());
        assertFalse(button.isFormSubmittable());
    
        Tag fieldset = Tag.valueOf("fieldset");
        assertTrue(fieldset.isFormListed());
        assertFalse(fieldset.isFormSubmittable());
    
        Tag object = Tag.valueOf("object");
        assertTrue(object.isFormListed());
        assertTrue(object.isFormSubmittable());
    
        Tag output = Tag.valueOf("output");
        assertTrue(output.isFormListed());
        assertFalse(output.isFormSubmittable());
    
        Tag keygen = Tag.valueOf("keygen");
        assertTrue(keygen.isFormListed());
        assertTrue(keygen.isFormSubmittable());
    
        Tag div = Tag.valueOf("div");
        assertFalse(div.isFormListed());
        assertFalse(div.isFormSubmittable());
    }


    @Test
    public void testUnknownTag() {
        Tag unknown = Tag.valueOf("myCustomTag");
        assertEquals("myCustomTag", unknown.getName());
        assertEquals("mycustomtag", unknown.normalName());
        assertFalse(unknown.isBlock());
        assertTrue(unknown.isInline());
        assertFalse(unknown.isKnownTag());
        assertFalse(Tag.isKnownTag("myCustomTag"));
        assertFalse(unknown.isEmpty());
        assertFalse(unknown.isSelfClosing());
    
        Tag unknown2 = Tag.valueOf("myCustomTag");
        assertNotSame(unknown, unknown2);
        assertEquals(unknown, unknown2);
        assertEquals(unknown.hashCode(), unknown2.hashCode());
    }


    @Test
    public void testValueOfWithLowerCaseSettings() {
        Tag tag = Tag.valueOf("DIV", ParseSettings.htmlDefault);
        assertSame(Tag.valueOf("div"), tag);
        assertEquals("div", tag.getName());
        assertEquals("div", tag.normalName());
    }


    @Test
    public void testValueOfPreserveCaseUnknown() {
        Tag tag = Tag.valueOf("MyTag", ParseSettings.preserveCase);
        assertEquals("MyTag", tag.getName());
        assertEquals("mytag", tag.normalName());
        assertFalse(tag.isKnownTag());
    }


    @Test(expected = IllegalArgumentException.class)
    public void testValueOfNullThrows() {
        Tag.valueOf(null);
    }


    @Test(expected = IllegalArgumentException.class)
    public void testValueOfEmptyThrows() {
        Tag.valueOf("");
    }


    @Test
    public void testSetSelfClosing() {
        Tag tag = Tag.valueOf("customSelfClose");
        assertFalse(tag.isSelfClosing());
        Tag returned = tag.setSelfClosing();
        assertSame(tag, returned);
        assertTrue(tag.isSelfClosing());
    }


    @Test
    public void testEqualsEdgeCases() {
        Tag div = Tag.valueOf("div");
        assertTrue(div.equals(div));
        assertFalse(div.equals(null));
        assertFalse(div.equals("div"));
        assertFalse(div.equals(Tag.valueOf("span")));
        assertTrue(div.equals(Tag.valueOf("div")));
    }


    @Test
    public void testEqualsSelfClosingDifference() {
        Tag a = Tag.valueOf("customEq");
        Tag b = Tag.valueOf("customEq");
        assertEquals(a, b);
        b.setSelfClosing();
        assertNotEquals(a, b);
    }


    @Test
    public void testHashCode() {
        Tag div1 = Tag.valueOf("div");
        Tag div2 = Tag.valueOf("div");
        assertEquals(div1.hashCode(), div2.hashCode());
        assertNotEquals(div1.hashCode(), Tag.valueOf("span").hashCode());
    }


    @Test
    public void testIsKnownTagStatic() {
        assertTrue(Tag.isKnownTag("p"));
        assertTrue(Tag.isKnownTag("body"));
        assertTrue(Tag.isKnownTag("a"));
        assertFalse(Tag.isKnownTag("notARealTag"));
        assertFalse(Tag.isKnownTag(""));
    }


    @Test
    public void testFormatAsInlineTags() {
        assertFalse(Tag.valueOf("p").formatAsBlock());
        assertFalse(Tag.valueOf("h1").formatAsBlock());
        assertFalse(Tag.valueOf("title").formatAsBlock());
        assertFalse(Tag.valueOf("a").formatAsBlock());
        assertFalse(Tag.valueOf("li").formatAsBlock());
        assertFalse(Tag.valueOf("th").formatAsBlock());
        assertFalse(Tag.valueOf("td").formatAsBlock());
        assertFalse(Tag.valueOf("script").formatAsBlock());
        assertFalse(Tag.valueOf("style").formatAsBlock());
        assertFalse(Tag.valueOf("ins").formatAsBlock());
        assertFalse(Tag.valueOf("del").formatAsBlock());
        assertFalse(Tag.valueOf("s").formatAsBlock());
        assertTrue(Tag.valueOf("div").formatAsBlock());
    }


    @Test
    public void testKnownTagIdentity() {
        assertSame(Tag.valueOf("div"), Tag.valueOf("div"));
        assertSame(Tag.valueOf("span"), Tag.valueOf("span"));
        assertSame(Tag.valueOf("img"), Tag.valueOf("img"));
    }


    @Test
    public void testCanContainBlock() {
        Tag div = Tag.valueOf("div");
        assertTrue(div.canContainBlock());
        assertEquals(div.isBlock(), div.canContainBlock());
    
        Tag span = Tag.valueOf("span");
        assertFalse(span.canContainBlock());
        assertEquals(span.isBlock(), span.canContainBlock());
    }


    @Test
    public void testDataTag() {
        Tag script = Tag.valueOf("script");
        assertFalse(script.isData());
        assertFalse(script.isEmpty());
        assertFalse(script.isSelfClosing());
        assertTrue(script.isBlock());
        assertFalse(script.formatAsBlock());
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

