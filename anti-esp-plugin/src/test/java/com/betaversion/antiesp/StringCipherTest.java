package com.betaversion.antiesp;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StringCipherTest {
    @Test
    void decodesEncodedUtf8Strings() {
        assertEquals("hello", StringCipher.decode("Mhz027k="));
    }
}
