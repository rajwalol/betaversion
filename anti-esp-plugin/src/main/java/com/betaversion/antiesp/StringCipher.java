package com.betaversion.antiesp;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

final class StringCipher {
    private StringCipher() {
    }

    static String decode(String encoded) {
        byte[] bytes = Base64.getDecoder().decode(encoded);
        for (int index = 0; index < bytes.length; index++) {
            bytes[index] = (byte) (bytes[index] ^ (0x5A + index * 31));
        }
        return new String(bytes, StandardCharsets.UTF_8);
    }
}
