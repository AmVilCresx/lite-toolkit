package com.toolkit.app.encoding;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.text.UnicodeUtil;
import cn.hutool.http.HtmlUtil;
import org.junit.jupiter.api.Test;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class EncodingUtilTest {

    @Test
    void testBase64EncodeDecode() {
        String original = "Hello, World! 你好世界";
        String encoded = Base64.encode(original);
        assertNotNull(encoded);
        assertFalse(encoded.isEmpty());

        String decoded = Base64.decodeStr(encoded);
        assertEquals(original, decoded);
    }

    @Test
    void testBase64EmptyString() {
        String encoded = Base64.encode("");
        assertEquals("", encoded);
    }

    @Test
    void testUrlEncodeDecode() throws Exception {
        String original = "name=张三&age=20&message=你好世界";
        String encoded = URLEncoder.encode(original, StandardCharsets.UTF_8);
        assertNotNull(encoded);
        assertFalse(encoded.isEmpty());

        String decoded = URLDecoder.decode(encoded, StandardCharsets.UTF_8);
        assertEquals(original, decoded);
    }

    @Test
    void testUnicodeEncodeDecode() {
        String original = "你好世界Hello";
        String encoded = UnicodeUtil.toUnicode(original);
        assertNotNull(encoded);
        assertTrue(encoded.contains("\\u"));

        String decoded = UnicodeUtil.toString(encoded);
        assertEquals(original, decoded);
    }

    @Test
    void testHtmlEscapeUnescape() {
        String original = "<div class=\"test\">Hello & World</div>";
        String escaped = HtmlUtil.escape(original);
        assertNotNull(escaped);
        assertTrue(escaped.contains("&lt;"));
        assertTrue(escaped.contains("&gt;"));
        assertTrue(escaped.contains("&amp;"));
        assertTrue(escaped.contains("&quot;"));

        String unescaped = HtmlUtil.unescape(escaped);
        assertEquals(original, unescaped);
    }
}
