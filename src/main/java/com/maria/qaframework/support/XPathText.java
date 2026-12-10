package com.maria.qaframework.support;

/** Pure utility (no Selenium) to put arbitrary text inside an XPath without breaking it. */
public final class XPathText {

    private XPathText() {
    }

    /**
     * Safe XPath literal. Datafaker generates surnames such as O'Conner: single quotes would break the
     * XPath. If the text contains ' double quotes are used; if it contains both, concat().
     */
    public static String literal(String text) {
        if (!text.contains("'")) {
            return "'" + text + "'";
        }
        if (!text.contains("\"")) {
            return "\"" + text + "\"";
        }
        return "concat('" + String.join("', \"'\", '", text.split("'", -1)) + "')";
    }
}
