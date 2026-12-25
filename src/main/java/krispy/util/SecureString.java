package krispy.util;

import java.nio.CharBuffer;
import java.security.SecureRandom;
import java.util.Arrays;
import org.jetbrains.annotations.NotNull;

public class SecureString
implements AutoCloseable,
CharSequence {
    private final char[] key;
    private final char[] value;
    private final int length;
    private static final SecureRandom random = new SecureRandom();
    private boolean closed = false;

    public SecureString(String string) {
        if (string == null) {
            throw new IllegalArgumentException("Input string cannot be null");
        }
        this.length = string.length();
        this.key = SecureString.generateRandomKey(Math.min(this.length, 128));
        this.value = new char[this.length];
        string.getChars(0, this.length, this.value, 0);
        SecureString.applyXorEncryption(this.value, this.key, 0, this.length);
    }

    public SecureString(char[] cArray, char[] cArray2) {
        if (cArray == null || cArray2 == null) {
            throw new IllegalArgumentException("Neither encrypted value nor key can be null");
        }
        if (cArray2.length == 0) {
            throw new IllegalArgumentException("Encryption key cannot be empty");
        }
        this.length = cArray.length;
        this.value = Arrays.copyOf(cArray, cArray.length);
        this.key = Arrays.copyOf(cArray2, cArray2.length);
    }

    public static SecureString of(String string) {
        return new SecureString(string);
    }

    public static SecureString of(String string, String string2) {
        if (string == null || string2 == null) throw new IllegalArgumentException("Neither encrypted data nor key can be null");
        return new SecureString(string.toCharArray(), string2.toCharArray());
    }

    private static char[] generateRandomKey(int n) {
        char[] cArray = new char[n];
        for (int i = 0; i < n; ++i) {
            cArray[i] = (char)random.nextInt(65536);
        }
        return cArray;
    }

    private static void applyXorEncryption(char[] cArray, char[] cArray2, int n, int n2) {
        for (int i = 0; i < n2; ++i) {
            int n3;
            int n4 = n3 = n + i;
            cArray[n4] = (char)(cArray[n4] ^ cArray2[i % cArray2.length]);
        }
    }

    @Override
    public int length() {
        this.setClosed();
        return this.length;
    }

    @Override
    public char charAt(int n) {
        this.setClosed();
        if (n < 0 || n >= this.length) throw new IndexOutOfBoundsException("Index: " + n + ", Length: " + this.length);
        return (char)(this.value[n] ^ this.key[n % this.key.length]);
    }

    @Override
    @NotNull
    public CharSequence subSequence(int n, int n2) {
        this.setClosed();
        if (n < 0 || n2 > this.length || n > n2) throw new IndexOutOfBoundsException("Invalid subsequence range: " + n + " to " + n2 + " (length: " + this.length);
        int n3 = n2 - n;
        char[] cArray = new char[n3];
        System.arraycopy(this.value, n, cArray, 0, n3);
        char[] cArray2 = new char[n3];
        for (int i = 0; i < n3; ++i) {
            cArray2[i] = this.key[(n + i) % this.key.length];
        }
        SecureString.applyXorEncryption(cArray, this.key, 0, n3);
        SecureString.applyXorEncryption(cArray, cArray2, 0, n3);
        return new SecureString(cArray, cArray2);
    }

    @Override
    @NotNull
    public String toString() {
        this.setClosed();
        char[] cArray = new char[this.length];
        for (int i = 0; i < this.length; ++i) {
            cArray[i] = this.charAt(i);
        }
        String string = new String(cArray);
        Arrays.fill(cArray, '\u0000');
        return string;
    }

    @NotNull
    public String a() {
        this.setClosed();
        return this.toString();
    }

    public CharBuffer b() {
        this.setClosed();
        CharBuffer charBuffer = CharBuffer.allocate(this.length);
        for (int i = 0; i < this.length; ++i) {
            charBuffer.put(i, this.charAt(i));
        }
        charBuffer.flip();
        return charBuffer.asReadOnlyBuffer();
    }

    @Override
    public void close() {
        if (this.closed) return;
        Arrays.fill(this.value, '\u0000');
        Arrays.fill(this.key, '\u0000');
        this.closed = true;
    }

    private void setClosed() {
        if (!this.closed) return;
        throw new IllegalStateException("This EncryptedString has been closed and cannot be used");
    }

    public boolean equals(Object object) {
        this.setClosed();
        if (this == object) {
            return true;
        }
        if (!(object instanceof CharSequence)) {
            return false;
        }
        if (this.length != ((CharSequence)object).length()) {
            return false;
        }
        for (int i = 0; i < this.length; ++i) {
            if (this.charAt(i) == ((CharSequence)object).charAt(i)) continue;
            return false;
        }
        return true;
    }

    public int hashCode() {
        this.setClosed();
        int n = 0;
        for (int i = 0; i < this.length; ++i) {
            n = 31 * n + this.charAt(i);
        }
        return n;
    }
}
