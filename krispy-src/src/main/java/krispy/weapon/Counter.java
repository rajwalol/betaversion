package krispy.weapon;

import java.awt.image.BufferedImage;

public final class Counter {
    private static int counter;
    public final String key;
    public final int w;
    public final int h;
    public final int[] argb;
    public final boolean linear;
    public Object handle;
    public Object live;
    public boolean flipV;

    public Counter(String string, int n, int n2, int[] nArray, boolean bl) {
        this.key = string.toLowerCase().replaceAll("[^a-z0-9_./-]", "_") + "_" + counter++;
        this.w = n;
        this.h = n2;
        this.argb = nArray;
        this.linear = bl;
    }

    public static Counter of(String string, BufferedImage bufferedImage) {
        int n = bufferedImage.getWidth();
        int n2 = bufferedImage.getHeight();
        return new Counter(string, n, n2, bufferedImage.getRGB(0, 0, n, n2, null, 0, n), true);
    }
}
