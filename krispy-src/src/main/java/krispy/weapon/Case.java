package krispy.weapon;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Random;
import javax.imageio.ImageIO;
import krispy.weapon.ButterflyKcm;
import krispy.weapon.Counter;
import krispy.weapon.CatalogState;
import krispy.weapon.PaintSurface;
import krispy.weapon.Sansserif;
import krispy.weapon.RecoilCurve;
import krispy.weapon.Canvas;
import krispy.weapon.KnifeHost;

public final class Case {
    static final String[] WEAPON;
    static final String[] SKIN;
    static final String[] TYPE;
    static final int[] RARITY;
    static final int[] RCOL;
    static final String[] RNAME;
    static final String[] DESC;
    static final String KNIFE_NAME = "\u2605 Butterfly Knife | Galaxy";
    static final String KNIFE_DESC1 = "A balisong: the blade folds away between two handles that swing open around it.";
    static final String KNIFE_DESC2 = "This one carries a galaxy finish. Unboxed in Krispy Client.";
    static final String COLLECTION = "The Krispy Collection";
    static final int WIN = 78;
    static final int CARDS = 90;
    static final float Q0 = 3.5f;
    static final float REEL_LEN = 7.62f;
    private final KnifeHost host;
    private CatalogState state = CatalogState.BROWSE;
    private float t;
    private float life;
    private final int[] strip = new int[90];
    private float mx = -1000.0f;
    private float my = -1000.0f;
    private int hoverCard = -1;
    private float hoverTime;
    private boolean dragging;
    private float yaw;
    private float pitch;
    private float yawVel;
    private float lastDragX;
    private float lastDragY;
    private boolean dragMoved;
    private int previewCard = -1;
    private float previewT;
    private float s = 1.0f;
    private float ox;
    private float oy;
    private float sw;
    private float sh;
    private float dt;
    private static Counter texCase;
    private static Counter texOpen;
    private static Counter texKey;
    private static Counter texMark;
    private static Counter[] texCard;
    private static Counter[] texReel;
    private static Counter texReelKnife;
    private static Counter texDisc;
    private static Counter texRing;
    private static Counter texInfo;
    private static Counter texSpinner;
    private static Counter texGlow;
    private static Counter[] texIcons;
    private static boolean loaded;

    public Case(KnifeHost s02) {
        this.host = s02;
        this.reroll(System.nanoTime());
    }

    public boolean opening() {
        if (this.state != CatalogState.OPENING) return false;
        return true;
    }

    public boolean revealed() {
        if (this.state != CatalogState.REVEAL) return false;
        return true;
    }

    public void pressUnlock() {
        if (this.state != CatalogState.BROWSE) return;
        this.state = CatalogState.OPENING;
        this.t = 0.0f;
        this.reroll(System.nanoTime());
        this.host.unlockSound();
    }

    public void pressEquip() {
        if (this.state != CatalogState.REVEAL) return;
        this.host.equip();
    }

    public void debugState(int n, float f) {
        this.state = CatalogState.values()[n];
        this.t = f;
        this.life = 3.0f;
    }

    private void reroll(long l) {
        Random random = new Random(l);
        int[][] nArrayArray = new int[][]{{0, 1, 2, 3, 4, 5, 6}, {7, 8, 9, 10, 11}, {12, 13, 14}, {15, 16}};
        for (int i = 0; i < 90; ++i) {
            float f = random.nextFloat();
            int n = f < 0.7992f ? 0 : (f < 0.959f ? 1 : (f < 0.991f ? 2 : 3));
            int[] nArray = nArrayArray[n];
            this.strip[i] = nArray[random.nextInt(nArray.length)];
        }
        this.strip[78] = 17;
    }

    static synchronized void load() {
        if (loaded) {
            return;
        }
        loaded = true;
        try {
            texCase = Counter.of("case", ButterflyKcm.bufferedImage("rb52a9d48cfb363/case.png"));
            texOpen = Counter.of("case_open", ButterflyKcm.bufferedImage("rb52a9d48cfb363/case_open.png"));
            texKey = Counter.of("key", ButterflyKcm.bufferedImage("rb52a9d48cfb363/key.png"));
            texReelKnife = Counter.of("reel_karambit", ButterflyKcm.bufferedImage("rb52a9d48cfb363/reel_karambit.png"));
            texCard = new Counter[18];
            texReel = new Counter[18];
            for (int i = 0; i < 18; ++i) {
                Case.texCard[i] = Counter.of("card" + i, ButterflyKcm.bufferedImage("rb52a9d48cfb363/card" + i + ".png"));
                Case.texReel[i] = Counter.of("reel" + i, ButterflyKcm.bufferedImage("rb52a9d48cfb363/reel" + i + ".png"));
            }
        }
        catch (Throwable throwable) {
            System.err.println("Krispy: case art missing: " + String.valueOf(throwable));
        }
        try (InputStream inputStream = Case.class.getResourceAsStream("/assets/r87f4560b4c09f4/textures/r4432cc134f2554/r8f4f21bc51d271.png");){
            if (inputStream != null) {
                BufferedImage bufferedImage = ImageIO.read(inputStream);
                texMark = Counter.of("mark", Case.tintMark(bufferedImage));
            }
        }
        catch (Throwable throwable) {

        }
        texDisc = Case.procedural("disc", 512, Case::lmbd$load$0);
        texRing = Case.procedural("ring", 512, Case::lmbd$load$1);
        texInfo = Case.procedural("info", 64, Case::lmbd$load$2);
        texSpinner = Case.procedural("spinner", 64, Case::lmbd$load$3);
        texGlow = Case.procedural("glow", 128, Case::lmbd$load$4);
        texIcons = new Counter[4];
        Case.texIcons[0] = Case.procedural("icon_gun", 64, Case::lmbd$load$5);
        Case.texIcons[1] = Case.procedural("icon_player", 64, Case::lmbd$load$6);
        Case.texIcons[2] = texInfo;
        Case.texIcons[3] = Case.procedural("icon_more", 64, Case::lmbd$load$7);
    }

    static Counter procedural(String string, int n, PaintSurface m3) {
        BufferedImage bufferedImage = new BufferedImage(n, n, 2);
        Graphics2D graphics2D = bufferedImage.createGraphics();
        graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics2D.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        m3.paint(graphics2D);
        graphics2D.dispose();
        return Counter.of(string, bufferedImage);
    }

    static BufferedImage tintMark(BufferedImage bufferedImage) {
        BufferedImage bufferedImage2 = new BufferedImage(bufferedImage.getWidth(), bufferedImage.getHeight(), 2);
        for (int i = 0; i < bufferedImage.getHeight(); ++i) {
            float f = (float)i / (float)bufferedImage.getHeight();
            int n = 255;
            int n2 = Math.round(178.0f - 70.0f * f);
            int n3 = Math.round(60.0f - 40.0f * f);
            for (int j = 0; j < bufferedImage.getWidth(); ++j) {
                int n4 = bufferedImage.getRGB(j, i);
                float f2 = (float)(n4 >> 16 & 0xFF) / 255.0f;
                int n5 = n4 >>> 24;
                bufferedImage2.setRGB(j, i, n5 << 24 | Math.round((float)n * (0.6f + 0.4f * f2)) << 16 | Math.round((float)n2 * (0.6f + 0.4f * f2)) << 8 | Math.round((float)n3 * (0.6f + 0.4f * f2)));
            }
        }
        return bufferedImage2;
    }

    private float lx(double d) {
        return (float)((d - (double)this.ox) / (double)this.s);
    }

    private float ly(double d) {
        return (float)((d - (double)this.oy) / (double)this.s);
    }

    public void mouseMoved(double d, double d2) {
        this.mx = this.lx(d);
        this.my = this.ly(d2);
    }

    public void mouseDragged(double d, double d2) {
        float f = this.lx(d);
        float f2 = this.ly(d2);
        if (this.dragging) {
            float f3 = f - this.lastDragX;
            float f4 = f2 - this.lastDragY;
            this.yaw += f3 * 0.012f;
            this.pitch = Case.clamp(this.pitch + f4 * 0.008f, -0.9f, 0.9f);
            this.yawVel = f3 * 0.012f;
            if (Math.abs(f3) + Math.abs(f4) > 0.5f) {
                this.dragMoved = true;
            }
        }
        this.lastDragX = f;
        this.lastDragY = f2;
        this.mx = f;
        this.my = f2;
    }

    public void mouseReleased() {
        this.dragging = false;
    }

    public boolean mouseClicked(double d, double d2, int n) {
        this.mx = this.lx(d);
        this.my = this.ly(d2);
        if (n != 0) {
            return false;
        }
        if (this.previewCard >= 0) {
            this.previewCard = -1;
            return true;
        }
        switch (this.state.ordinal()) {
            case 0: {
                if (this.buttonHit("UNLOCK CONTAINER")) {
                    this.host.clickSound();
                    this.state = CatalogState.OPENING;
                    this.t = 0.0f;
                    this.reroll(System.nanoTime());
                    this.host.unlockSound();
                    return true;
                }
                if (this.closeHit()) {
                    this.host.close();
                    return true;
                }
                if (this.hit(1076.0f, 370.0f, 160.0f, 18.0f)) {
                    this.previewCard = 0;
                    this.previewT = 0.0f;
                    return true;
                }
                int n2 = this.cardAt(this.mx, this.my);
                if (n2 < 0) return false;
                this.previewCard = n2;
                this.previewT = 0.0f;
                return true;
            }
            case 1: {
                if (!this.closeHit()) return false;
                this.host.close();
                return true;
            }
            case 2: {
                if (this.buttonHit("EQUIP") && this.t > 0.3f) {
                    this.host.clickSound();
                    this.host.equip();
                    return true;
                }
                if (this.closeHit()) {
                    this.host.close();
                    return true;
                }
                if (!(this.my > 140.0f) || !(this.my < 590.0f)) return false;
                this.dragging = true;
                this.dragMoved = false;
                this.lastDragX = this.mx;
                this.lastDragY = this.my;
                return true;
            }
        }
        return false;
    }

    private boolean closeHit() {
        float f = this.closeX();
        return this.hit(f - 6.0f, 680.0f, 951.0f - f + 12.0f, 26.0f);
    }

    private boolean hit(float f, float f2, float f3, float f4) {
        if (!(this.mx >= f)) return false;
        if (!(this.mx < f + f3)) return false;
        if (!(this.my >= f2)) return false;
        if (!(this.my < f2 + f4)) return false;
        return true;
    }

    static float cardX(int n) {
        return 50.0f + (float)(n % 10) * 115.33f;
    }

    static float cardY(int n) {
        if (n >= 10) return 536.0f;
        return 406.0f;
    }

    private int cardAt(float f, float f2) {
        for (int i = 0; i < 18; ++i) {
            if (!(f >= Case.cardX(i)) || !(f < Case.cardX(i) + 100.0f) || !(f2 >= Case.cardY(i)) || !(f2 < Case.cardY(i) + 72.0f)) continue;
            return i;
        }
        return -1;
    }

    public void render(Canvas lI2, float f, float f2, float f3) {
        Case.load();
        this.dt = f = Math.max(0.0f, Math.min(f, 0.1f));
        this.t += f;
        this.life += f;
        this.sw = f2;
        this.sh = f3;
        this.s = f3 / 720.0f;
        if (1280.0f * this.s > f2) {
            this.s = f2 / 1280.0f;
        }
        this.ox = (f2 - 1280.0f * this.s) * 0.5f;
        this.oy = (f3 - 720.0f * this.s) * 0.5f;
        if (this.state == CatalogState.OPENING && this.t >= 7.62f) {
            this.state = CatalogState.REVEAL;
            this.t = 0.0f;
            this.yaw = 0.0f;
            this.pitch = 0.0f;
        }
        float f4 = Case.ease(Case.clamp01(this.life / 0.35f));
        lI2.fill(0.0f, 0.0f, f2, f3, Case.argb(0.42f * f4, 16, 18, 22));
        lI2.gradientV(0.0f, 0.0f, f2, f3 * 0.4f, Case.argb(0.18f * f4, 0, 0, 0), 0);
        lI2.gradientV(0.0f, f3 * 0.6f, f2, f3 * 0.4f, 0, Case.argb(0.3f * f4, 0, 0, 0));
        this.img(lI2, texDisc, 404.0f, 124.0f, 472.0f, 472.0f, Case.argb(0.9f * f4, 255, 255, 255));
        this.img(lI2, texRing, 404.0f, 124.0f, 472.0f, 472.0f, Case.argb(0.07f * f4, 255, 255, 255));
        this.img(lI2, texRing, 548.0f, 276.0f, 184.0f, 184.0f, Case.argb(0.1f * f4, 255, 255, 255));
        switch (this.state.ordinal()) {
            case 0: {
                this.browse(lI2, f4);
                break;
            }
            case 1: {
                this.opening(lI2, f4);
                break;
            }
            case 2: {
                this.reveal(lI2, f);
            }
        }
        if (this.previewCard < 0) return;
        this.preview(lI2, f);
    }

    private void header(Canvas lI2, float f) {
        int n = Case.argb(f, 201, 201, 203);
        this.textC(lI2, Sansserif.STRATUM, "Krispy Client", 640.0f, 57.0f, 25.5f, n, 0.4f);
        float f2 = this.w(Sansserif.NOTO, "Unlock ", 15.0f, 0.0f);
        float f3 = this.w(Sansserif.NOTO_BOLD, "Krispy Case", 15.0f, 0.0f);
        float f4 = 640.0f - (f2 + f3) / 2.0f;
        this.text(lI2, Sansserif.NOTO, "Unlock ", f4, 80.0f, 15.0f, Case.argb(f, 185, 185, 187), 0.0f);
        this.text(lI2, Sansserif.NOTO_BOLD, "Krispy Case", f4 + f2, 80.0f, 15.0f, Case.argb(f, 218, 218, 220), 0.0f);
    }

    private void browse(Canvas lI2, float f) {
        this.header(lI2, f);
        float f2 = Case.ease(Case.clamp01(this.life / 1.1f));
        float f3 = (1.0f - f2) * -0.45f + (float)Math.sin(this.life * 0.9f) * 0.004f * f2;
        float f4 = 0.62f + 0.38f * f2;
        float f5 = (float)Math.sin(this.life * 1.3f) * 1.2f * f2;
        this.caseImage(lI2, texCase, 645.0f, 223.0f + f5, 350.0f * f4, 222.0f * f4, f3, f);
        this.contents(lI2, f, 0.0f);
        this.bottomBar(lI2, f, false, true);
        this.tooltip(lI2);
    }

    private void contents(Canvas lI2, float f, float f2) {
        if (f <= 0.003f) {
            return;
        }
        float f3 = f2;
        this.text(lI2, Sansserif.STRATUM, "Items that might be in this container:", 43.0f, 382.0f + f3, 13.0f, Case.argb(f, 169, 169, 171), 0.35f);
        boolean bl = this.state == CatalogState.BROWSE && this.hit(1076.0f, 370.0f, 160.0f, 18.0f);
        float f4 = this.w(Sansserif.STRATUM_BOLD, "INSPECT ITEMS", 10.5f, 0.9f);
        this.text(lI2, Sansserif.STRATUM_BOLD, "INSPECT ITEMS", 1230.0f - f4, 382.0f + f3, 10.5f, bl ? Case.argb(f, 255, 255, 255) : Case.argb(f, 207, 207, 209), 0.9f);
        this.rect(lI2, 43.0f, 393.0f + f3, 1194.0f, 1.0f, Case.argb(f * 0.28f, 255, 255, 255));
        this.hoverCard = this.state == CatalogState.BROWSE && this.previewCard < 0 ? this.cardAt(this.mx, this.my) : -1;
        for (int i = 0; i < 18; ++i) {
            float f5 = Case.cardX(i);
            float f6 = Case.cardY(i) + f3;
            boolean bl2 = i == this.hoverCard;
            this.rect(lI2, f5, f6, 100.0f, 72.0f, Case.argb(f * 0.85f, 44, 44, 48));
            if (texCard != null && texCard[i] != null) {
                this.img(lI2, texCard[i], f5 + 4.0f, f6, 96.0f, 72.0f, Case.argb(f, 255, 255, 255));
            }
            if (bl2) {
                this.rect(lI2, f5 + 4.0f, f6, 96.0f, 72.0f, Case.argb(f * 0.1f, 255, 255, 255));
            }
            this.rect(lI2, f5, f6, 4.0f, 72.0f, Case.withAlpha(RCOL[RARITY[i]], f));
            if (i == 17) {
                this.text(lI2, Sansserif.STRATUM, WEAPON[i], f5, f6 + 88.0f, 10.5f, Case.argb(f, 214, 214, 216), 0.6f);
                continue;
            }
            this.text(lI2, Sansserif.STRATUM_BOLD, WEAPON[i], f5, f6 + 85.0f, 10.5f, Case.argb(f, 226, 226, 228), 0.7f);
            this.wrap(lI2, Sansserif.STRATUM, SKIN[i], f5, f6 + 97.0f, 10.5f, Case.argb(f, 158, 158, 162), 0.6f, 100.0f, 11.5f);
        }
    }

    private void bottomBar(Canvas lI2, float f, boolean bl, boolean bl2) {
        this.rect(lI2, 320.0f, 665.0f, 642.0f, 1.0f, Case.argb(f * 0.22f, 255, 255, 255));
        if (texKey != null) {
            this.img(lI2, texKey, 316.0f, 668.0f, 56.0f, 50.0f, Case.argb(f, 255, 255, 255));
        }
        float f2 = 378.0f;
        f2 += this.text(lI2, Sansserif.NOTO, "Use ", f2, 698.0f, 14.0f, Case.argb(f, 156, 156, 158), 0.25f);
        this.text(lI2, Sansserif.NOTO_BOLD, "Krispy Case Key", f2, 698.0f, 14.0f, Case.argb(f, 220, 220, 222), 0.25f);
        if (bl) {
            float[] fArray = this.buttonBox("UNLOCK CONTAINER");
            this.spinner(lI2, fArray[0] + fArray[1] - 41.0f, 693.0f, f);
        } else if (bl2) {
            this.button(lI2, "UNLOCK CONTAINER", f);
        }
        this.closeText(lI2, f);
    }

    private float closeX() {
        return 951.0f - this.w(Sansserif.STRATUM, "CLOSE", 12.8f, 0.85f);
    }

    private float[] buttonBox(String string) {
        float f = Math.max(130.0f, this.w(Sansserif.STRATUM, string, 12.8f, 0.75f) + 18.0f);
        return new float[]{this.closeX() - 14.0f - f, f};
    }

    private boolean buttonHit(String string) {
        float[] fArray = this.buttonBox(string);
        return this.hit(fArray[0], 676.0f, fArray[1], 34.0f);
    }

    private void button(Canvas lI2, String string, float f) {
        float[] fArray = this.buttonBox(string);
        boolean bl = this.hit(fArray[0], 676.0f, fArray[1], 34.0f);
        int n = bl ? 6078816 : 5025616;
        this.rect(lI2, fArray[0], 676.0f, fArray[1], 34.0f, Case.argb(f, n >> 16 & 0xFF, n >> 8 & 0xFF, n & 0xFF));
        if (bl) {
            this.rect(lI2, fArray[0], 676.0f, fArray[1], 1.0f, Case.argb(f * 0.35f, 255, 255, 255));
        }
        float f2 = this.w(Sansserif.STRATUM, string, 12.8f, 0.75f);
        this.text(lI2, Sansserif.STRATUM, string, fArray[0] + fArray[1] / 2.0f - f2 / 2.0f, 698.0f, 12.8f, Case.argb(f, 244, 244, 244), 0.75f);
    }

    private void closeText(Canvas lI2, float f) {
        boolean bl = this.closeHit();
        this.text(lI2, Sansserif.STRATUM, "CLOSE", this.closeX(), 698.0f, 12.8f, bl ? Case.argb(f, 255, 255, 255) : Case.argb(f, 210, 210, 212), 0.85f);
    }

    private void spinner(Canvas lI2, float f, float f2, float f3) {
        lI2.push();
        lI2.translate(this.X(f), this.Y(f2));
        lI2.rotate(this.life * 7.0f);
        float f4 = 10.0f * this.s;
        lI2.image(texSpinner, -f4, -f4, f4 * 2.0f, f4 * 2.0f, Case.argb(f3, 255, 255, 255));
        lI2.pop();
    }

    private void tooltip(Canvas lI2) {
        String[] stringArray;
        if (this.hoverCard < 0) {
            this.hoverTime = 0.0f;
            return;
        }
        this.hoverTime += this.dt;
        if (this.hoverTime < 0.35f) {
            return;
        }
        int n = this.hoverCard;
        float f = Case.clamp01((this.hoverTime - 0.35f) / 0.12f);
        float f2 = 265.0f;
        float f3 = this.mx + 14.0f;
        float f4 = this.my + 6.0f;
        if (n == 17) {
            String[] stringArray2 = new String[2];
            stringArray2[0] = "This item is an exceedingly rare special item.";
            stringArray = stringArray2;
            stringArray2[1] = "Will it be yours?";
        } else {
            stringArray = Case.split(DESC[n], 46);
        }
        String[] stringArray3 = stringArray;
        float f5 = 128.0f + (float)stringArray3.length * 15.5f;
        if (f3 + f2 > 1270.0f) {
            f3 = this.mx - f2 - 6.0f;
        }
        if (f4 + f5 > 712.0f) {
            f4 = 712.0f - f5;
        }
        this.rect(lI2, f3, f4, f2, f5, Case.argb(f * 0.94f, 26, 26, 28));
        this.rect(lI2, f3, f4, f2, 1.0f, Case.argb(f * 0.08f, 255, 255, 255));
        if (texMark != null) {
            this.img(lI2, texMark, f3 + 13.0f, f4 + 18.0f, 26.0f, 26.0f, Case.argb(f, 255, 255, 255));
        }
        String string = n == 17 ? "\u2605 Rare Special Item \u2605" : WEAPON[n] + " | " + SKIN[n];
        this.text(lI2, Sansserif.NOTO_BOLD, string, f3 + 48.0f, f4 + 30.0f, 12.0f, Case.argb(f, 238, 238, 238), 0.15f);
        this.text(lI2, Sansserif.NOTO, COLLECTION, f3 + 48.0f, f4 + 44.0f, 12.0f, Case.argb(f, 200, 200, 200), 0.15f);
        this.rect(lI2, f3 + 10.0f, f4 + 57.0f, f2 - 20.0f, 1.0f, Case.argb(f * 0.12f, 255, 255, 255));
        this.text(lI2, Sansserif.NOTO, "Rarity:", f3 + 16.0f, f4 + 74.0f, 12.0f, Case.argb(f, 154, 154, 154), 0.15f);
        String string2 = n == 17 ? "Covert Knife or Gloves" : RNAME[RARITY[n]] + " " + TYPE[n];
        this.text(lI2, Sansserif.NOTO, string2, f3 + 76.0f, f4 + 74.0f, 12.0f, Case.withAlpha(Case.lighten(RCOL[RARITY[n]]), f), 0.15f);
        this.text(lI2, Sansserif.NOTO, "Team:", f3 + 16.0f, f4 + 90.0f, 12.0f, Case.argb(f, 154, 154, 154), 0.15f);
        this.img(lI2, texRing, f3 + 64.0f, f4 + 79.0f, 13.0f, 13.0f, Case.argb(f * 0.8f, 120, 150, 190));
        this.img(lI2, texRing, f3 + 82.0f, f4 + 79.0f, 13.0f, 13.0f, Case.argb(f * 0.8f, 200, 170, 110));
        this.text(lI2, Sansserif.NOTO_BOLD, "Any", f3 + 101.0f, f4 + 90.0f, 12.0f, Case.argb(f, 224, 224, 224), 0.15f);
        this.rect(lI2, f3 + 10.0f, f4 + 101.0f, f2 - 20.0f, 1.0f, Case.argb(f * 0.12f, 255, 255, 255));
        float f6 = f4 + 120.0f;
        for (String string3 : stringArray3) {
            this.text(lI2, Sansserif.NOTO, string3, f3 + 16.0f, f6, 12.0f, Case.argb(f, 204, 204, 204), 0.15f);
            f6 += 15.5f;
        }
        this.text(lI2, Sansserif.NOTO_ITALIC, n == 17 ? "Krispy Client" : COLLECTION, f3 + 16.0f, f6 + 8.0f, 12.0f, Case.argb(f, 180, 180, 180), 0.15f);
    }

    private void preview(Canvas lI2, float f) {
        this.previewT += f;
        float f2 = Case.ease(Case.clamp01(this.previewT / 0.25f));
        int n = this.previewCard;
        lI2.fill(0.0f, 0.0f, this.sw, this.sh, Case.argb(0.72f * f2, 8, 8, 10));
        float f3 = 600.0f * (0.92f + 0.08f * f2);
        float f4 = f3 * 0.75f;
        if (n == 17) {
            this.img(lI2, texCard[17], 640.0f - f3 / 2.0f, 340.0f - f4 / 2.0f, f3, f4, Case.argb(f2, 255, 255, 255));
        } else if (texReel != null) {
            this.img(lI2, texReel[n], 640.0f - f3 / 2.0f, 340.0f - f4 / 2.0f, f3, f4, Case.argb(f2, 255, 255, 255));
        }
        this.rect(lI2, 640.0f - f3 / 2.0f, 340.0f + f4 / 2.0f, f3, 4.0f, Case.withAlpha(RCOL[RARITY[n]], f2));
        String string = n == 17 ? "\u2605 Rare Special Item \u2605" : WEAPON[n] + " | " + SKIN[n];
        this.textC(lI2, Sansserif.STRATUM, string, 640.0f, 50.0f, 24.0f, Case.argb(f2, 230, 230, 230), 0.3f);
        this.textC(lI2, Sansserif.NOTO, (String)(n == 17 ? "Covert Knife or Gloves" : RNAME[RARITY[n]] + " " + TYPE[n]), 640.0f, 74.0f, 14.0f, Case.withAlpha(Case.lighten(RCOL[RARITY[n]]), f2), 0.2f);
        this.textC(lI2, Sansserif.STRATUM, "CLICK ANYWHERE TO GO BACK", 640.0f, 690.0f, 12.0f, Case.argb(f2 * 0.8f, 208, 208, 208), 0.8f);
    }

    private void opening(Canvas lI2, float f) {
        float f2;
        float f3;
        float f4 = this.t;
        this.header(lI2, 1.0f);
        float f5 = Case.ease(Case.clamp01(f4 / 0.3f));
        this.contents(lI2, 1.0f - f5, f5 * 24.0f);
        float f6 = Case.smooth(Case.clamp01(f4 / 1.0f));
        float f7 = 645.0f + -5.0f * f6;
        float f8 = 223.0f + 129.0f * f6;
        float f9 = 1.0f + 0.52f * f6;
        float f10 = (float)Math.sin((double)f6 * Math.PI) * -0.07f;
        if (f4 > 1.0f && f4 < 1.42f) {
            f3 = (float)Math.sin(f4 * 95.0f) * (1.0f - (f4 - 1.0f) / 0.42f);
            f7 += f3 * 2.2f;
            f10 += f3 * 0.018f;
        }
        if ((f3 = Case.clamp01((f4 - 1.42f) / 0.22f)) < 1.0f) {
            this.caseImage(lI2, texCase, f7, f8, 350.0f * f9, 222.0f * f9, f10, 1.0f - f3);
        }
        if (f3 > 0.0f && texOpen != null) {
            this.img(lI2, texOpen, 380.0f, 70.0f, 540.0f, 600.0f, Case.argb(f3 * 0.92f, 255, 255, 255));
        }
        if (f4 >= 1.42f) {
            this.reel(lI2, f4);
        }
        if ((f2 = f4 - 1.4f) > 0.0f && f2 < 0.45f) {
            float f11 = f2 < 0.08f ? f2 / 0.08f : 1.0f - (f2 - 0.08f) / 0.37f;
            float f12 = 300.0f + 700.0f * Case.ease(Case.clamp01(f2 / 0.2f));
            this.img(lI2, texGlow, 640.0f - f12 / 2.0f, 340.0f, f12, 40.0f, Case.argb(f11, 255, 255, 255));
            this.rect(lI2, 640.0f - f12 / 2.0f * 0.9f, 359.0f, f12 * 0.9f, 2.0f, Case.argb(f11 * 0.9f, 255, 255, 255));
        }
        this.bottomBar(lI2, 1.0f, true, false);
    }

    private void reel(Canvas lI2, float f) {
        float f2 = RecoilCurve.position(f) + 3.5f;
        float f3 = Case.ease(Case.clamp01((f - 1.42f) / 0.2f));
        float f4 = Case.clamp01((f - 1.42f) / 0.12f);
        int n = Math.max(0, (int)Math.floor(f2) - 4);
        int n2 = Math.min(89, (int)Math.floor(f2) + 4);
        float f5 = 262.0f;
        float f6 = 458.0f;
        int n3 = 16;
        for (int i = 0; i < n3; ++i) {
            float f7;
            int n4;
            float f8 = f5 + (f6 - f5) * (float)i / (float)n3;
            float f9 = f5 + (f6 - f5) * (float)(i + 1) / (float)n3;
            float f10 = (f8 + f9) * 0.5f - 360.0f;
            float f11 = (float)Math.sqrt(Math.max(0.0f, 51076.0f - f10 * f10));
            float f12 = 640.0f - f11;
            float f13 = 640.0f + f11;
            for (n4 = 0; n4 < 2; ++n4) {
                f7 = n4 == 0 ? 175.0f : f13;
                float f14 = n4 == 0 ? f12 : 1105.0f;
                int n5 = 6;
                for (int j = 0; j < n5; ++j) {
                    float f15 = f7 + (f14 - f7) * (float)j / (float)n5;
                    float f16 = f7 + (f14 - f7) * (float)(j + 1) / (float)n5;
                    float f17 = (f15 + f16) * 0.5f;
                    float f18 = 1.0f - Case.smoothstep(330.0f, 462.0f, Math.abs(f17 - 640.0f));
                    if (f18 <= 0.01f) continue;
                    this.clip(lI2, f15, f8, f16 - f15, f9 - f8);
                    for (int k = n; k <= n2; ++k) {
                        float f19 = 640.0f + ((float)k + 0.5f - f2) * 226.0f * f3;
                        this.reelCard(lI2, k, f19, 285.0f, 210.0f, 149.0f, 10.0f, f4 * f18);
                    }
                    lI2.unclip();
                }
            }
            this.clip(lI2, f12, f8, f13 - f12, f9 - f8);
            for (n4 = n; n4 <= n2; ++n4) {
                f7 = 640.0f + ((float)n4 + 0.5f - f2) * 254.0f * f3;
                this.reelCard(lI2, n4, f7, 271.0f, 240.0f, 179.0f, 16.0f, f4);
            }
            lI2.unclip();
        }
        this.rect(lI2, 638.5f, 271.0f, 3.0f, 179.0f * f3, Case.argb(0.9f * f4, 216, 207, 42));
    }

    private void reelCard(Canvas lI2, int n, float f, float f2, float f3, float f4, float f5, float f6) {
        if (f + f3 / 2.0f < 150.0f || f - f3 / 2.0f > 1130.0f) {
            return;
        }
        int n2 = this.strip[n];
        int n3 = RARITY[n2];
        int n4 = RCOL[n3];
        float f7 = f - f3 / 2.0f;
        float f8 = f4 - f5;
        if (n2 == 17) {
            lI2.gradientV(this.X(f7), this.Y(f2), f3 * this.s, f8 * this.s, Case.argb(f6 * 0.95f, 110, 90, 36), Case.argb(f6 * 0.95f, 176, 136, 46));
            this.rect(lI2, f7, f2, f3, 1.0f, Case.argb(f6 * 0.25f, 255, 240, 200));
            if (texReelKnife != null) {
                this.img(lI2, texReelKnife, f7 + f3 * 0.02f, f2 + f8 * 0.02f, f3 * 0.96f, f8 * 0.96f, Case.argb(f6, 255, 255, 255));
            }
        } else {
            this.rect(lI2, f7, f2, f3, f8, Case.argb(f6 * 0.9f, 97, 94, 102));
            if (texReel != null) {
                float f9 = f3 * 0.75f;
                float f10 = Math.max(0.0f, (f9 - f8) / f9 / 2.0f);
                this.imgUV(lI2, texReel[n2], f7, f2, f3, f8, 0.0f, f10, 1.0f, 1.0f - f10, Case.argb(f6 * 0.96f, 255, 255, 255));
            }
        }
        lI2.gradientV(this.X(f7), this.Y(f2 + f8 * 0.5f), f3 * this.s, f8 * 0.5f * this.s, 0, Case.withAlpha(n4, f6 * 0.62f));
        this.rect(lI2, f7, f2 + f8, f3, f5, Case.withAlpha(Case.darken(n4, 0.88f), f6));
    }

    private void caseImage(Canvas lI2, Counter counter, float f, float f2, float f3, float f4, float f5, float f6) {
        if (counter == null || f6 <= 0.003f) {
            return;
        }
        lI2.push();
        lI2.translate(this.X(f), this.Y(f2));
        lI2.rotate(f5);
        lI2.image(counter, -f3 / 2.0f * this.s, -f4 / 2.0f * this.s, f3 * this.s, f4 * this.s, Case.argb(f6, 255, 255, 255));
        lI2.pop();
    }

    private void reveal(Canvas lI2, float f) {
        int n;
        float f2 = this.t;
        float f3 = Case.ease(Case.clamp01(f2 / 0.35f));
        float f4 = this.w(Sansserif.STRATUM, KNIFE_NAME, 25.5f, 0.4f);
        float f5 = this.w(Sansserif.NOTO, COLLECTION, 13.5f, 0.2f);
        float f6 = 81.0f + Math.max(f4, f5);
        float f7 = 640.0f - f6 / 2.0f;
        if (texMark != null) {
            this.img(lI2, texMark, f7, 36.0f, 60.0f, 60.0f, Case.argb(f3, 255, 255, 255));
        }
        this.text(lI2, Sansserif.STRATUM, KNIFE_NAME, f7 + 81.0f, 65.0f, 25.5f, Case.argb(f3, 228, 228, 230), 0.4f);
        this.text(lI2, Sansserif.NOTO, COLLECTION, f7 + 81.0f, 86.0f, 13.5f, Case.argb(f3, 180, 180, 182), 0.2f);
        this.rect(lI2, f7 - 10.0f, 102.0f, f6 + 14.0f, 4.0f, Case.withAlpha(RCOL[4], f3));
        if (!this.dragging) {
            this.yaw += this.yawVel;
            this.yawVel *= 0.92f;
        }
        float f8 = this.dragging ? 0.0f : (float)Math.sin(this.life * 0.6f) * 0.1f;
        float f9 = 1.0f - Case.ease(Case.clamp01(f2 / 0.6f));
        float f10 = 980.0f;
        float f11 = 450.0f;
        int n2 = Math.max(16, Math.round(f10 * this.s * 1.5f));
        Counter counter = this.host.knife(n2, n = Math.max(16, Math.round(f11 * this.s * 1.5f)), this.yaw + f8 + f9 * 1.4f, this.pitch, 1.0f, this.life);
        if (counter != null) {
            float f12 = f9 * 60.0f;
            this.img(lI2, counter, 640.0f - f10 / 2.0f + f12, 372.0f - f11 / 2.0f, f10, f11, Case.argb(f3, 255, 255, 255));
        }
        this.text(lI2, Sansserif.NOTO, KNIFE_DESC1, 358.0f, 597.0f, 13.0f, Case.argb(f3, 198, 198, 200), 0.3f);
        this.text(lI2, Sansserif.NOTO, KNIFE_DESC2, 358.0f, 613.0f, 13.0f, Case.argb(f3, 198, 198, 200), 0.3f);
        this.rect(lI2, 320.0f, 665.0f, 642.0f, 1.0f, Case.argb(f3 * 0.22f, 255, 255, 255));
        float[] fArray = new float[]{333.0f, 389.0f, 447.0f, 502.0f};
        for (int i = 0; i < 4; ++i) {
            boolean bl = this.hit(fArray[i] - 4.0f, 678.0f, 30.0f, 30.0f);
            this.img(lI2, texIcons[i], fArray[i], 681.0f, 24.0f, 24.0f, bl ? Case.argb(f3, 255, 255, 255) : Case.argb(f3 * 0.86f, 230, 230, 232));
        }
        this.button(lI2, "EQUIP", f3);
        this.closeText(lI2, f3);
        if (this.dragMoved || this.dragging || !(f2 > 1.2f) || !(f2 < 5.0f)) return;
        float f13 = Case.clamp01((f2 - 1.2f) / 0.5f) * Case.clamp01((5.0f - f2) / 0.6f) * 0.7f;
        this.textC(lI2, Sansserif.STRATUM, "DRAG TO INSPECT", 640.0f, 566.0f, 11.0f, Case.argb(f13, 208, 208, 208), 1.2f);
    }

    private float X(float f) {
        return this.ox + f * this.s;
    }

    private float Y(float f) {
        return this.oy + f * this.s;
    }

    private void rect(Canvas lI2, float f, float f2, float f3, float f4, int n) {
        if (n >>> 24 == 0) return;
        lI2.fill(this.X(f), this.Y(f2), f3 * this.s, f4 * this.s, n);
    }

    private void img(Canvas lI2, Counter counter, float f, float f2, float f3, float f4, int n) {
        if (counter == null || n >>> 24 == 0) return;
        lI2.image(counter, this.X(f), this.Y(f2), f3 * this.s, f4 * this.s, n);
    }

    private void imgUV(Canvas lI2, Counter counter, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, int n) {
        if (counter == null || n >>> 24 == 0) return;
        lI2.image(counter, this.X(f), this.Y(f2), f3 * this.s, f4 * this.s, f5, f6, f7, f8, n);
    }

    private void clip(Canvas lI2, float f, float f2, float f3, float f4) {
        lI2.clip(this.X(f), this.Y(f2), f3 * this.s, f4 * this.s);
    }

    private float text(Canvas lI2, Sansserif sansserif, String string, float f, float f2, float f3, int n, float f4) {
        return sansserif.draw(lI2, string, this.X(f), this.Y(f2), f3 * this.s, n, f4 * this.s) / this.s;
    }

    private void textC(Canvas lI2, Sansserif sansserif, String string, float f, float f2, float f3, int n, float f4) {
        float f5 = this.w(sansserif, string, f3, f4);
        this.text(lI2, sansserif, string, f - f5 / 2.0f, f2, f3, n, f4);
    }

    private float w(Sansserif sansserif, String string, float f, float f2) {
        return sansserif.width(string, f * this.s, f2 * this.s) / this.s;
    }

    private void wrap(Canvas lI2, Sansserif sansserif, String string, float f, float f2, float f3, int n, float f4, float f5, float f6) {
        String[] stringArray = string.split(" ");
        StringBuilder stringBuilder = new StringBuilder();
        float f7 = f2;
        for (String string2 : stringArray) {
            String string3;
            String string4 = string3 = stringBuilder.length() == 0 ? string2 : String.valueOf(stringBuilder) + " " + string2;
            if (this.w(sansserif, string3, f3, f4) > f5 && stringBuilder.length() > 0) {
                this.text(lI2, sansserif, stringBuilder.toString(), f, f7, f3, n, f4);
                f7 += f6;
                stringBuilder = new StringBuilder(string2);
                continue;
            }
            stringBuilder = new StringBuilder(string3);
        }
        if (stringBuilder.length() <= 0) return;
        this.text(lI2, sansserif, stringBuilder.toString(), f, f7, f3, n, f4);
    }

    static String[] split(String string, int n) {
        ArrayList<String> arrayList = new ArrayList<String>();
        StringBuilder stringBuilder = new StringBuilder();
        for (String string2 : string.split(" ")) {
            if (stringBuilder.length() + string2.length() + 1 > n && stringBuilder.length() > 0) {
                arrayList.add(stringBuilder.toString());
                stringBuilder = new StringBuilder();
            }
            if (stringBuilder.length() > 0) {
                stringBuilder.append(' ');
            }
            stringBuilder.append(string2);
        }
        if (stringBuilder.length() <= 0) return arrayList.toArray(new String[0]);
        arrayList.add(stringBuilder.toString());
        return arrayList.toArray(new String[0]);
    }

    static int argb(float f, int n, int n2, int n3) {
        return Math.round(Case.clamp01(f) * 255.0f) << 24 | n << 16 | n2 << 8 | n3;
    }

    static int withAlpha(int n, float f) {
        return Math.round(Case.clamp01(f) * (float)(n >>> 24)) << 24 | n & 0xFFFFFF;
    }

    static int darken(int n, float f) {
        return n & 0xFF000000 | Math.round((float)(n >> 16 & 0xFF) * f) << 16 | Math.round((float)(n >> 8 & 0xFF) * f) << 8 | Math.round((float)(n & 0xFF) * f);
    }

    static int lighten(int n) {
        int n2 = n >> 16 & 0xFF;
        int n3 = n >> 8 & 0xFF;
        int n4 = n & 0xFF;
        return n & 0xFF000000 | n2 + (255 - n2) / 5 << 16 | n3 + (255 - n3) / 5 << 8 | n4 + (255 - n4) / 5;
    }

    static float clamp01(float f) {
        if (f < 0.0f) {
            return 0.0f;
        }
        if (f > 1.0f) {
            return 1.0f;
        }
        float f2 = f;
        return f2;
    }

    static float clamp(float f, float f2, float f3) {
        return f < f2 ? f2 : (f > f3 ? f3 : f);
    }

    static float ease(float f) {
        float f2 = 1.0f - f;
        return 1.0f - f2 * f2 * f2;
    }

    static float smooth(float f) {
        return f * f * (3.0f - 2.0f * f);
    }

    static float smoothstep(float f, float f2, float f3) {
        return Case.smooth(Case.clamp01((f3 - f) / (f2 - f)));
    }

    private static void lmbd$load$7(Graphics2D graphics2D) {
        graphics2D.setColor(new Color(235, 235, 235));
        for (int i = 0; i < 3; ++i) {
            graphics2D.fill(new Ellipse2D.Float(26.0f, 8 + i * 19, 11.0f, 11.0f));
        }
    }

    private static void lmbd$load$6(Graphics2D graphics2D) {
        graphics2D.setColor(new Color(235, 235, 235));
        graphics2D.fill(new Ellipse2D.Float(26.0f, 4.0f, 13.0f, 13.0f));
        Path2D.Float float_ = new Path2D.Float();
        ((Path2D)float_).moveTo(24.0, 19.0);
        ((Path2D)float_).lineTo(40.0, 19.0);
        ((Path2D)float_).lineTo(44.0, 36.0);
        ((Path2D)float_).lineTo(38.0, 36.0);
        ((Path2D)float_).lineTo(40.0, 60.0);
        ((Path2D)float_).lineTo(33.0, 60.0);
        ((Path2D)float_).lineTo(31.0, 42.0);
        ((Path2D)float_).lineTo(26.0, 60.0);
        ((Path2D)float_).lineTo(19.0, 60.0);
        ((Path2D)float_).lineTo(25.0, 36.0);
        ((Path2D)float_).lineTo(16.0, 30.0);
        ((Path2D)float_).lineTo(20.0, 26.0);
        float_.closePath();
        graphics2D.fill(float_);
    }

    private static void lmbd$load$5(Graphics2D graphics2D) {
        Path2D.Float float_ = new Path2D.Float();
        ((Path2D)float_).moveTo(6.0, 16.0);
        ((Path2D)float_).lineTo(58.0, 16.0);
        ((Path2D)float_).lineTo(58.0, 28.0);
        ((Path2D)float_).lineTo(36.0, 28.0);
        ((Path2D)float_).lineTo(32.0, 34.0);
        ((Path2D)float_).lineTo(26.0, 34.0);
        ((Path2D)float_).lineTo(22.0, 52.0);
        ((Path2D)float_).lineTo(10.0, 52.0);
        ((Path2D)float_).lineTo(15.0, 28.0);
        ((Path2D)float_).lineTo(6.0, 28.0);
        float_.closePath();
        graphics2D.setColor(new Color(235, 235, 235));
        graphics2D.fill(float_);
    }

    private static void lmbd$load$4(Graphics2D graphics2D) {
        for (int i = 0; i < 64; ++i) {
            float f = (float)Math.pow(1.0f - (float)i / 64.0f, 2.0) * 0.06f;
            graphics2D.setColor(new Color(1.0f, 1.0f, 1.0f, f));
            graphics2D.fill(new Ellipse2D.Float(i, i, 128 - i * 2, 128 - i * 2));
        }
    }

    private static void lmbd$load$3(Graphics2D graphics2D) {
        graphics2D.setStroke(new BasicStroke(6.0f, 1, 1));
        graphics2D.setColor(new Color(240, 240, 240));
        graphics2D.draw(new Arc2D.Float(8.0f, 8.0f, 48.0f, 48.0f, 90.0f, 280.0f, 0));
    }

    private static void lmbd$load$2(Graphics2D graphics2D) {
        graphics2D.setColor(new Color(235, 235, 235));
        graphics2D.fill(new Ellipse2D.Float(2.0f, 2.0f, 60.0f, 60.0f));
        graphics2D.setColor(new Color(30, 30, 30));
        graphics2D.fill(new Ellipse2D.Float(27.0f, 12.0f, 10.0f, 10.0f));
        graphics2D.fill(new RoundRectangle2D.Float(27.5f, 27.0f, 9.0f, 25.0f, 3.0f, 3.0f));
    }

    private static void lmbd$load$1(Graphics2D graphics2D) {
        graphics2D.setStroke(new BasicStroke(5.0f));
        graphics2D.setColor(new Color(1.0f, 1.0f, 1.0f, 0.55f));
        graphics2D.draw(new Ellipse2D.Float(6.0f, 6.0f, 500.0f, 500.0f));
    }

    private static void lmbd$load$0(Graphics2D graphics2D) {
        graphics2D.setColor(new Color(1.0f, 1.0f, 1.0f, 0.055f));
        graphics2D.fill(new Ellipse2D.Float(2.0f, 2.0f, 508.0f, 508.0f));
    }

    static {
        DESC = new String[]{"A scoped assault rifle with a heavy, accurate punch at long range. Painted in dark metal with hot orange accents.", "A reliable sidearm with a fast burst mode. The frame has been given a clear polymer look with blue internals.", "A belt-fed machine gun that trades mobility for a huge magazine. Finished in a matte military scheme.", "A fully automatic pistol with a short magazine. Decorated with a hunting snake eagle.", "A lightweight submachine gun with a slow, heavy-hitting round. Covered in an orange oscillator pattern.", "A precise revolver with a long trigger pull, or rapid fanning at close range. Built from scrapyard parts.", "A pump shotgun that makes a great ambush weapon on a budget. Spray painted with a dandelion field.", "A low-recoil pistol that is effective against armor. Wrapped in a glowing cyber shell.", "A machine gun that only gets more accurate the longer it fires. Textured with developer placeholder art.", "A boxy SMG with an extreme rate of fire. Covered in arcade buttons.", "A powerful pistol that rewards careful single shots. Painted with a disciplined pattern.", "The classic rifle, deadly with a single headshot. Finished in smooth slate grey.", "A compact SMG with low recoil and a fast rate of fire. Painted with a colorful food chain.", "An automatic shotgun with a fast rate of fire. Covered in hugs and kisses.", "A cheap automatic rifle with a large magazine. Painted with a split, chromatic finish.", "A silenced pistol with high accuracy. Painted with a traitor's story.", "A full-auto rifle that is reliable in every fight. Painted in living color.", ""};
        RNAME = new String[]{"Mil-Spec Grade", "Restricted", "Classified", "Covert", "Covert"};
        TYPE = new String[]{"Rifle", "Pistol", "Machinegun", "Pistol", "SMG", "Pistol", "Shotgun", "Pistol", "Machinegun", "SMG", "Pistol", "Rifle", "SMG", "Shotgun", "Rifle", "Pistol", "Rifle", "Knife"};
        SKIN = new String[]{"Heavy Metal", "Clear Polymer", "O.S.I.P.R.", "Circaetus", "Oscillator", "Junk Yard", "Windblown", "Cyber Shell", "dev_texture", "Button Masher", "Trigger Discipline", "Slate", "Food Chain", "XOXO", "Chromatic Aberration", "The Traitor", "In Living Color", ""};
        WEAPON = new String[]{"SG 553", "Glock-18", "M249", "CZ75-Auto", "UMP-45", "R8 Revolver", "Nova", "P250", "Negev", "MAC-10", "Desert Eagle", "AK-47", "MP9", "XM1014", "Galil AR", "USP-S", "M4A4", "\u2605 Rare Special Item \u2605"};
        RARITY = new int[]{0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 2, 2, 2, 3, 3, 4};
        RCOL = new int[]{-11834881, -7845889, -2937626, -1356981, -1790407};
    }
}
