package krispy.util;

public class NamedFlag {
    public final String a;
    public final String b;
    public final boolean c;

    public NamedFlag(String a, String b, boolean c) {
        this.a = a;
        this.b = b;
        this.c = c;
    }

    public String a() {
        return this.a;
    }

    public String b() {
        return this.b;
    }

    public boolean c() {
        return this.c;
    }
}
