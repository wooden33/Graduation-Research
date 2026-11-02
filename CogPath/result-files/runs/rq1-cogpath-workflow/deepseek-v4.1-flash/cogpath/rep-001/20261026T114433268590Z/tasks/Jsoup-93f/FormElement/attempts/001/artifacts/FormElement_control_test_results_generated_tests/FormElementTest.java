package org.jsoup.nodes;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import org.jsoup.parser.Tag;
import org.jsoup.Connection;
import org.jsoup.parser.Tag;
import java.util.List;

public class FormElementTest {


    @Test
    public void testAddElementAndElements() {
        FormElement form = new FormElement(Tag.valueOf("form"), "http://example.com/", new Attributes());
        assertNotNull(form.elements());
        assertTrue(form.elements().isEmpty());
    
        Element input = new Element(Tag.valueOf("input"), "http://example.com/");
        input.attr("name", "q");
        input.attr("value", "search");
    
        FormElement returned = form.addElement(input);
        assertSame(form, returned);
        assertEquals(1, form.elements().size());
        assertSame(input, form.elements().get(0));
    }


    @Test
    public void testRemoveChildRemovesFromElements() {
        FormElement form = new FormElement(Tag.valueOf("form"), "http://example.com/", new Attributes());
        Element input = new Element(Tag.valueOf("input"), "http://example.com/");
        input.attr("name", "q");
        form.appendChild(input);
        form.addElement(input);
        assertEquals(1, form.elements().size());
    
        form.removeChild(input);
        assertEquals(0, form.elements().size());
        assertEquals(0, form.childNodeSize());
    }


    @Test
    public void testFormDataSkipsDisabledUnnamedAndButtons() {
        FormElement form = new FormElement(Tag.valueOf("form"), "http://example.com/", new Attributes());
    
        Element text = new Element(Tag.valueOf("input"), "http://example.com/");
        text.attr("name", "q");
        text.attr("value", "hello");
        form.addElement(text);
    
        Element disabled = new Element(Tag.valueOf("input"), "http://example.com/");
        disabled.attr("name", "d");
        disabled.attr("value", "x");
        disabled.attr("disabled", "");
        form.addElement(disabled);
    
        Element unnamed = new Element(Tag.valueOf("input"), "http://example.com/");
        unnamed.attr("value", "y");
        form.addElement(unnamed);
    
        Element button = new Element(Tag.valueOf("input"), "http://example.com/");
        button.attr("name", "b");
        button.attr("type", "button");
        button.attr("value", "z");
        form.addElement(button);
    
        List<Connection.KeyVal> data = form.formData();
        assertEquals(1, data.size());
        assertEquals("q", data.get(0).key());
        assertEquals("hello", data.get(0).value());
    }


    @Test
    public void testFormDataCheckboxAndRadio() {
        FormElement form = new FormElement(Tag.valueOf("form"), "http://example.com/", new Attributes());
    
        Element checkedBox = new Element(Tag.valueOf("input"), "http://example.com/");
        checkedBox.attr("name", "cb");
        checkedBox.attr("type", "checkbox");
        checkedBox.attr("checked", "");
        form.addElement(checkedBox);
    
        Element uncheckedBox = new Element(Tag.valueOf("input"), "http://example.com/");
        uncheckedBox.attr("name", "cb2");
        uncheckedBox.attr("type", "checkbox");
        form.addElement(uncheckedBox);
    
        Element radio = new Element(Tag.valueOf("input"), "http://example.com/");
        radio.attr("name", "r");
        radio.attr("type", "radio");
        radio.attr("value", "opt");
        radio.attr("checked", "");
        form.addElement(radio);
    
        List<Connection.KeyVal> data = form.formData();
        assertEquals(2, data.size());
        assertEquals("cb", data.get(0).key());
        assertEquals("on", data.get(0).value());
        assertEquals("r", data.get(1).key());
        assertEquals("opt", data.get(1).value());
    }


    @Test
    public void testFormDataSelectOptions() {
        FormElement form = new FormElement(Tag.valueOf("form"), "http://example.com/", new Attributes());
    
        Element selectWithSelected = new Element(Tag.valueOf("select"), "http://example.com/");
        selectWithSelected.attr("name", "s1");
        Element opt1 = new Element(Tag.valueOf("option"), "http://example.com/");
        opt1.attr("value", "a");
        opt1.attr("selected", "");
        Element opt2 = new Element(Tag.valueOf("option"), "http://example.com/");
        opt2.attr("value", "b");
        opt2.attr("selected", "");
        selectWithSelected.appendChild(opt1);
        selectWithSelected.appendChild(opt2);
        form.addElement(selectWithSelected);
    
        Element selectNoSelected = new Element(Tag.valueOf("select"), "http://example.com/");
        selectNoSelected.attr("name", "s2");
        Element opt3 = new Element(Tag.valueOf("option"), "http://example.com/");
        opt3.attr("value", "c");
        Element opt4 = new Element(Tag.valueOf("option"), "http://example.com/");
        opt4.attr("value", "d");
        selectNoSelected.appendChild(opt3);
        selectNoSelected.appendChild(opt4);
        form.addElement(selectNoSelected);
    
        Element emptySelect = new Element(Tag.valueOf("select"), "http://example.com/");
        emptySelect.attr("name", "s3");
        form.addElement(emptySelect);
    
        List<Connection.KeyVal> data = form.formData();
        assertEquals(3, data.size());
        assertEquals("s1", data.get(0).key());
        assertEquals("a", data.get(0).value());
        assertEquals("s1", data.get(1).key());
        assertEquals("b", data.get(1).value());
        assertEquals("s2", data.get(2).key());
        assertEquals("c", data.get(2).value());
    }


    @Test(expected = IllegalArgumentException.class)
    public void testSubmitThrowsWithoutActionOrBaseUri() {
        FormElement form = new FormElement(Tag.valueOf("form"), "", new Attributes());
        form.submit();
    }


    @Test
    public void testSubmitUsesBaseUriGet() {
        FormElement form = new FormElement(Tag.valueOf("form"), "http://example.com/path", new Attributes());
        Element input = new Element(Tag.valueOf("input"), "http://example.com/path");
        input.attr("name", "q");
        input.attr("value", "v");
        form.addElement(input);
    
        Connection conn = form.submit();
        assertEquals(Connection.Method.GET, conn.request().method());
        assertEquals("http://example.com/path", conn.request().url().toString());
        assertEquals("v", conn.request().data().iterator().next().value());
    }


    @Test
    public void testSubmitUsesActionPost() {
        FormElement form = new FormElement(Tag.valueOf("form"), "http://example.com/base/", new Attributes());
        form.attr("action", "/submit");
        form.attr("method", "post");
        Element input = new Element(Tag.valueOf("input"), "http://example.com/base/");
        input.attr("name", "q");
        input.attr("value", "v");
        form.addElement(input);
    
        Connection conn = form.submit();
        assertEquals(Connection.Method.POST, conn.request().method());
        assertEquals("http://example.com/submit", conn.request().url().toString());
        Connection.KeyVal first = conn.request().data().iterator().next();
        assertEquals("q", first.key());
        assertEquals("v", first.value());
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}

