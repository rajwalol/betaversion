package krispy.weapon;

public final class Levels {
    public final String name;
    public final int w;
    public final int h;
    public final int[][] levels;

    Levels(String string, int n, int n2, int[][] nArray) {
        this.name = string;
        this.w = n;
        this.h = n2;
        this.levels = nArray;
    }
}
