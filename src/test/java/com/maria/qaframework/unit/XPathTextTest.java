package com.maria.qaframework.unit;

import com.maria.qaframework.support.XPathText;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class XPathTextTest {

    @Test
    void plain_text_goes_in_single_quotes() {
        assertEquals("'Maria Lopez'", XPathText.literal("Maria Lopez"));
    }

    @Test
    void apostrophe_uses_double_quotes() {
        assertEquals("\"Ana O'Conner\"", XPathText.literal("Ana O'Conner"));
    }

    @Test
    void single_and_double_quotes_use_concat() {
        assertEquals("concat('a', \"'\", 'b\"c')", XPathText.literal("a'b\"c"));
    }
}
