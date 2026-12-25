package krispy.weapon;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RectangularShape;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import krispy.weapon.Counter;
import krispy.weapon.GlyphPage;
import krispy.weapon.Canvas;

public final class Sansserif {
    public static final Sansserif STRATUM = new Sansserif("stratum", new String[]{"bahnschrift.ttf"}, 0, "/assets/r87f4560b4c09f4/r83d2dcd48984c5/Montserrat-Medium.ttf", 0.0f);
    public static final Sansserif STRATUM_BOLD = new Sansserif("stratum_bold", new String[]{"bahnschrift.ttf"}, 1, "/assets/r87f4560b4c09f4/r83d2dcd48984c5/Montserrat-Bold.ttf", 0.0f);
    public static final Sansserif NOTO = new Sansserif("noto", new String[]{"segoeui.ttf"}, 0, "/assets/r87f4560b4c09f4/r83d2dcd48984c5/Montserrat-Medium.ttf", 0.0f);
    public static final Sansserif NOTO_BOLD = new Sansserif("noto_bold", new String[]{"segoeuib.ttf", "seguisb.ttf"}, 0, "/assets/r87f4560b4c09f4/r83d2dcd48984c5/Montserrat-Bold.ttf", 0.0f);
    public static final Sansserif NOTO_ITALIC = new Sansserif("noto_italic", new String[]{"segoeuii.ttf"}, 0, "/assets/r87f4560b4c09f4/r83d2dcd48984c5/Montserrat-Medium.ttf", 0.0f);
    static final String CHARS;
    private final String name;
    private final String[] files;
    private final int style;
    private final String fallback;
    private Font base;
    private static Font symbols;
    private boolean failed;
    private boolean fromFallback;
    private final Map<Integer,GlyphPage> atlases = new HashMap<Integer,GlyphPage>();

    private Sansserif(String string, String[] stringArray, int n, String string2, float f) {
        this.name = string;
        this.files = stringArray;
        this.style = n;
        this.fallback = string2;
    }

    private Font base() {
        if (this.base != null || this.failed) return this.base;
        String string = System.getenv("WINDIR");
        if (string == null) {
            string = "C:\\Windows";
        }
        for (String string2 : this.files) {
            File file = new File(string, "Fonts" + File.separator + string2);
            if (!file.isFile()) continue;
            try {
                this.base = Font.createFont(0, file);
                break;
            }
            catch (Throwable throwable) {

            }
        }
        if (this.base == null) {
            try (InputStream inputStream = Sansserif.class.getResourceAsStream(this.fallback);){
                if (inputStream != null) {
                    this.base = Font.createFont(0, inputStream);
                    this.fromFallback = true;
                }
            }
            catch (Throwable throwable) {

            }
        }
        if (this.base == null) {
            this.base = new Font("SansSerif", 0, 12);
        }
        if (this.style != 0 && !this.fromFallback) {
            this.base = this.base.deriveFont(this.style);
        }
        if (!this.name.equals("noto_italic") || !this.fromFallback) return this.base;
        this.base = this.base.deriveFont(2);
        return this.base;
    }

    public synchronized GlyphPage atlas(int n) {
        n = Math.max(5, Math.min(160, n));
        return this.atlases.computeIfAbsent(n, this::build);
    }

    private GlyphPage build(int n) {
        Object object;
        Object object2;
        int n2;
        Font font = this.base().deriveFont((float)n);
        FontRenderContext fontRenderContext = new FontRenderContext(null, true, true);
        int n3 = CHARS.length();
        int[] nArray = new int[n3];
        int[] nArray2 = new int[n3];
        int[] nArray3 = new int[n3];
        int[] nArray4 = new int[n3];
        int[] nArray5 = new int[n3];
        int[] nArray6 = new int[n3];
        float[] fArray = new float[n3];
        int n4 = 2;
        int n5 = 1024;
        int n6 = 0;
        int n7 = 0;
        int n8 = 0;
        Rectangle2D[] rectangle2DArray = new Rectangle2D[n3];
        Font font2 = Sansserif.symbolFont(n);
        Font[] fontArray = new Font[n3];
        for (n2 = 0; n2 < n3; ++n2) {
            fontArray[n2] = font.canDisplay(CHARS.charAt(n2)) || font2 == null ? font : font2;
            object2 = fontArray[n2].createGlyphVector(fontRenderContext, String.valueOf(CHARS.charAt(n2)));
            fArray[n2] = ((GlyphVector)object2).getGlyphMetrics(0).getAdvanceX();
            rectangle2DArray[n2] = ((GlyphVector)object2).getPixelBounds(fontRenderContext, 0.0f, 0.0f).getBounds2D();
            nArray3[n2] = (int)Math.ceil(rectangle2DArray[n2].getWidth()) + n4 * 2;
            nArray4[n2] = (int)Math.ceil(rectangle2DArray[n2].getHeight()) + n4 * 2;
            nArray5[n2] = (int)Math.floor(rectangle2DArray[n2].getX()) - n4;
            nArray6[n2] = (int)Math.floor(rectangle2DArray[n2].getY()) - n4;
            if (n6 + nArray3[n2] > n5) {
                n6 = 0;
                n7 += n8;
                n8 = 0;
            }
            nArray[n2] = n6;
            nArray2[n2] = n7;
            n6 += nArray3[n2];
            n8 = Math.max(n8, nArray4[n2]);
        }
        n2 = Math.max(1, n7 + n8);
        object2 = new BufferedImage(n5, n2, 2);
        object = ((BufferedImage)object2).createGraphics();
        ((Graphics2D)object).setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        ((Graphics2D)object).setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        ((Graphics2D)object).setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        ((Graphics2D)object).setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        ((Graphics)object).setFont(font);
        ((Graphics)object).setColor(Color.WHITE);
        for (int i = 0; i < n3; ++i) {
            ((Graphics)object).setFont(fontArray[i]);
            ((Graphics2D)object).drawString(String.valueOf(CHARS.charAt(i)), nArray[i] - nArray5[i], nArray2[i] - nArray6[i]);
        }
        ((Graphics)object).dispose();
        int[] nArray7 = ((BufferedImage)object2).getRGB(0, 0, n5, n2, null, 0, n5);
        for (int i = 0; i < nArray7.length; ++i) {
            nArray7[i] = nArray7[i] & 0xFF000000 | 0xFFFFFF;
        }
        return new GlyphPage(n, new Counter("font_" + this.name + "_" + n, n5, n2, nArray7, true), nArray, nArray2, nArray3, nArray4, nArray5, nArray6, fArray);
    }

    private static synchronized Font symbolFont(float f) {
        if (symbols != null) return symbols.deriveFont(f);
        String string = System.getenv("WINDIR");
        File file = new File(string == null ? "C:/Windows" : string, "Fonts" + File.separator + "seguisym.ttf");
        try {
            symbols = file.isFile() ? Font.createFont(0, file) : new Font("SansSerif", 0, 12);
            return symbols.deriveFont(f);
        }
        catch (Throwable throwable) {
            symbols = new Font("SansSerif", 0, 12);
        }
        return symbols.deriveFont(f);
    }

    public float width(String string, float f, float f2) {
        GlyphPage ej = this.atlas(Math.round(f));
        float f3 = f / (float)ej.px;
        float f4 = 0.0f;
        for (int i = 0; i < string.length(); ++i) {
            f4 += ej.adv[ej.index(string.charAt(i))] * f3 + (i + 1 < string.length() ? f2 : 0.0f);
        }
        return f4;
    }

    public float draw(Canvas lI2, String string, float f, float f2, float f3, int n, float f4) {
        if (string == null || string.isEmpty() || n >>> 24 == 0) {
            return 0.0f;
        }
        GlyphPage ej = this.atlas(Math.round(f3));
        float f5 = f3 / (float)ej.px;
        float f6 = f;
        float f7 = Math.round(f2);
        for (int i = 0; i < string.length(); ++i) {
            int n2 = ej.index(string.charAt(i));
            if (string.charAt(i) != ' ' && ej.w[n2] > 0) {
                float f8 = Math.round(f6 + (float)ej.ox[n2] * f5);
                float f9 = f7 + (float)ej.oy[n2] * f5;
                lI2.image(ej.tex, f8, f9, (float)ej.w[n2] * f5, (float)ej.h[n2] * f5, (float)ej.x[n2] / (float)ej.tex.w, (float)ej.y[n2] / (float)ej.tex.h, (float)(ej.x[n2] + ej.w[n2]) / (float)ej.tex.w, (float)(ej.y[n2] + ej.h[n2]) / (float)ej.tex.h, n);
            }
            f6 += ej.adv[n2] * f5 + f4;
        }
        return f6 - f;
    }

    static {
        StringBuilder stringBuilder = new StringBuilder();
        for (char c = ' '; c < '\u007f'; c = (char)(c + '\u0001')) {
            stringBuilder.append(c);
        }
        stringBuilder.append("\u2605\u201e\u201c\u201d\u2018\u2019\u2026\u2013\u2014\u00b7\u2022\u00c4\u00d6\u00dc\u00e4\u00f6\u00fc\u00df\u00e9\u00e8\u00e0\u00e1\u00ed\u00f3\u00fa\u00f1\u00e7\u00a9\u00ae\u2122\u00b0\u00d7");
        CHARS = stringBuilder.toString();
    }
}
