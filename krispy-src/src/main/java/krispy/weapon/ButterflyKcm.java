package krispy.weapon;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.concurrent.CompletableFuture;
import javax.imageio.ImageIO;
import krispy.weapon.Levels;
import krispy.weapon.ModelCodec;

public final class ButterflyKcm {
    public static final String ROOT = "/assets/r87f4560b4c09f4/r4052d0788e07a9/";
    private static CompletableFuture<ButterflyKcm> loading;
    public ModelCodec knife;
    public Levels knifeAlbedo;
    public Levels knifeOrm;

    public static synchronized CompletableFuture<ButterflyKcm> load() {
        if (loading != null && !loading.isCompletedExceptionally()) return loading;
        loading = CompletableFuture.supplyAsync(ButterflyKcm::lmbd$load$0);
        return loading;
    }

    public static ButterflyKcm now() {
        CompletableFuture<ButterflyKcm> completableFuture = ButterflyKcm.load();
        if (!completableFuture.isDone()) return null;
        if (completableFuture.isCompletedExceptionally()) return null;
        ButterflyKcm butterflyKcm = completableFuture.join();
        return butterflyKcm;
    }

    public static boolean failed() {
        if (loading == null) return false;
        if (!loading.isCompletedExceptionally()) return false;
        return true;
    }

    private static ButterflyKcm read() throws Exception {
        ButterflyKcm butterflyKcm = new ButterflyKcm();
        butterflyKcm.knife = ButterflyKcm.model("butterfly.kcm");
        butterflyKcm.knifeAlbedo = ButterflyKcm.image("butterfly_albedo.jpg");
        butterflyKcm.knifeOrm = ButterflyKcm.image("butterfly_orm.png");
        return butterflyKcm;
    }

    static ModelCodec model(String string) throws Exception {
        try (InputStream inputStream = ButterflyKcm.class.getResourceAsStream(ROOT + string);){
            if (inputStream == null) {
                throw new IllegalStateException("missing " + string);
            }
            ModelCodec modelCodec = ModelCodec.read(inputStream);
            return modelCodec;
        }
    }

    public static BufferedImage bufferedImage(String string) throws Exception {
        try (InputStream inputStream = ButterflyKcm.class.getResourceAsStream(ROOT + string);){
            if (inputStream == null) {
                throw new IllegalStateException("missing " + string);
            }
            BufferedImage bufferedImage = ImageIO.read(inputStream);
            if (bufferedImage == null) {
                throw new IllegalStateException("unreadable " + string);
            }
            BufferedImage bufferedImage2 = bufferedImage;
            return bufferedImage2;
        }
    }

    static Levels image(String string) throws Exception {
        BufferedImage bufferedImage = ButterflyKcm.bufferedImage(string);
        int n = bufferedImage.getWidth();
        int n2 = bufferedImage.getHeight();
        int[] nArray = bufferedImage.getRGB(0, 0, n, n2, null, 0, n);
        return new Levels(string, n, n2, ButterflyKcm.mips(nArray, n, n2));
    }

    public static int[][] mips(int[] nArray, int n, int n2) {
        int n3;
        for (n3 = 1; n >> n3 >= 1 && n2 >> n3 >= 1 && n3 < 13; ++n3) {
        }
        int[][] nArrayArray = new int[n3][];
        nArrayArray[0] = nArray;
        int n4 = n;
        int n5 = n2;
        for (int i = 1; i < n3; ++i) {
            int n6 = Math.max(1, n4 / 2);
            int n7 = Math.max(1, n5 / 2);
            int[] nArray2 = nArrayArray[i - 1];
            int[] nArray3 = new int[n6 * n7];
            for (int j = 0; j < n7; ++j) {
                for (int k = 0; k < n6; ++k) {
                    int n8 = 0;
                    int n9 = 0;
                    int n10 = 0;
                    int n11 = 0;
                    for (int i2 = 0; i2 < 2; ++i2) {
                        for (int i3 = 0; i3 < 2; ++i3) {
                            int n12 = nArray2[Math.min(n5 - 1, j * 2 + i2) * n4 + Math.min(n4 - 1, k * 2 + i3)];
                            n8 += n12 >>> 24;
                            n9 += n12 >> 16 & 0xFF;
                            n10 += n12 >> 8 & 0xFF;
                            n11 += n12 & 0xFF;
                        }
                    }
                    nArray3[j * n6 + k] = n8 / 4 << 24 | n9 / 4 << 16 | n10 / 4 << 8 | n11 / 4;
                }
            }
            nArrayArray[i] = nArray3;
            n4 = n6;
            n5 = n7;
        }
        return nArrayArray;
    }

    private static ButterflyKcm lmbd$load$0() {
        try {
            return ButterflyKcm.read();
        }
        catch (Throwable throwable) {
            throw new RuntimeException(throwable);
        }
    }
}
