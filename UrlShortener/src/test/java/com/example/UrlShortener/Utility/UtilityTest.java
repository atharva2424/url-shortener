package com.example.UrlShortener.Utility;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UtilityTest {

    @Test
    void generateShortCode_returnsLengthSix() {
        String code = Utility.generateShortCode();
        assertEquals(6, code.length());
    }

    @Test
    void generateShortCode_containsOnlyLowercaseLetters() {
        String code = Utility.generateShortCode();
        assertTrue(code.matches("[a-z]{6}"), "Short code must contain only lowercase letters: " + code);
    }

    @Test
    void generateShortCode_isDifferentAcrossCalls() {
        Set<String> codes = new HashSet<>();
        for (int i = 0; i < 5; i++) {
            codes.add(Utility.generateShortCode());
        }
        assertTrue(codes.size() > 1, "Expected different codes across multiple calls");
    }

    @Test
    void isValidURL_trueForHttpUrl() {
        assertTrue(Utility.isValidURL("http://example.com"));
    }

    @Test
    void isValidURL_trueForHttpsUrl() {
        assertTrue(Utility.isValidURL("https://example.com/path?q=1"));
    }

    @Test
    void isValidURL_falseForFtpUrl() {
        assertFalse(Utility.isValidURL("ftp://example.com"));
    }

    @Test
    void isValidURL_falseForPlainText() {
        assertFalse(Utility.isValidURL("not a url"));
    }

    @Test
    void isValidURL_falseForEmptyString() {
        assertFalse(Utility.isValidURL(""));
    }
}
