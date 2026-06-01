package com.toolkit.app.text;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.IdUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TextUtilTest {

    @Test
    void testRandomString() {
        String result = RandomUtil.randomString("abcdefghijklmnopqrstuvwxyz0123456789", 16);
        assertNotNull(result);
        assertEquals(16, result.length());
    }

    @Test
    void testRandomStringCustomChars() {
        String chars = "ABC";
        String result = RandomUtil.randomString(chars, 10);
        assertNotNull(result);
        assertEquals(10, result.length());
        for (char c : result.toCharArray()) {
            assertTrue(chars.contains(String.valueOf(c)));
        }
    }

    @Test
    void testUuid() {
        String uuid = IdUtil.randomUUID();
        assertNotNull(uuid);
        assertEquals(36, uuid.length());
        assertTrue(uuid.contains("-"));
    }

    @Test
    void testSimpleUuid() {
        String uuid = IdUtil.fastSimpleUUID();
        assertNotNull(uuid);
        assertEquals(32, uuid.length());
        assertFalse(uuid.contains("-"));
    }

    @Test
    void testWordCount() {
        String text = "Hello World 你好世界";
        int totalChars = text.length();
        assertEquals(16, totalChars);

        int chinese = 0;
        int english = 0;
        for (char c : text.toCharArray()) {
            if (c > 127) chinese++;
            else if (Character.isLetter(c)) english++;
        }
        assertEquals(4, chinese);
        assertEquals(10, english);
    }
}
