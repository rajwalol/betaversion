package krispy.modules.render.j;

import java.util.Arrays;
import java.util.function.UnaryOperator;
import krispy.modules.render.j.Depth;
import krispy.modules.render.j.Paints;
import krispy.modules.render.j.OcclusionWeight;
import krispy.modules.render.j.Paint;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Kids2
extends Paint {
    private final Paint[] kids;
    private final float k;
    private static final String a = Kids2.a(89, Kids2.a("bp8\u001e\n\u0006gr{5\u0002DG}7r4\u0010\u0017R)xp4Q\u0017Nhg{"));

    Kids2(float f, Paint[] paintArray) {
        if (paintArray.length == 0) {
            throw new IllegalArgumentException(a);
        }
        this.k = Math.max(0.0f, f);
        this.kids = (Paint[])paintArray.clone();
        boolean bl = false;
        float f2 = 100000.0f;
        float f3 = 100000.0f;
        float f4 = 100000.0f;
        float f5 = -100000.0f;
        float f6 = -100000.0f;
        float f7 = -100000.0f;
        for (Paint paint : this.kids) {
            if (!paint.M()) {
                bl = true;
                continue;
            }
            f2 = Math.min(f2, paint.minX);
            f3 = Math.min(f3, paint.minY);
            f4 = Math.min(f4, paint.minZ);
            f5 = Math.max(f5, paint.maxX);
            f6 = Math.max(f6, paint.maxY);
            f7 = Math.max(f7, paint.maxZ);
        }
        if (bl) return;
        float f8 = this.k * 0.3f;
        this.c(f2 - f8, f3 - f8, f4 - f8, f5 + f8, f6 + f8, f7 + f8);
    }

    @Override
    Paint h(UnaryOperator<Paint> unaryOperator) {
        Paint[] paintArray = new Paint[this.kids.length];
        boolean bl = false;
        for (int i = 0; i < this.kids.length; ++i) {
            paintArray[i] = this.kids[i].h(unaryOperator);
            bl |= paintArray[i] != this.kids[i];
        }
        return (Paint)unaryOperator.apply(bl ? new Kids2(this.k, paintArray).t(this) : this);
    }

    @Override
    Paint N(float f, float f2, float f3, float f4, float f5, float f6) {
        float f7 = (f + f4) * 0.5f;
        float f8 = (f2 + f5) * 0.5f;
        float f9 = (f3 + f6) * 0.5f;
        float f10 = Paints.f(f4 - f, f5 - f2, f6 - f3) * 0.5f * 1.2f;
        float f11 = Float.MAX_VALUE;
        for (Paint paintArray : this.kids) {
            if (paintArray.U(f, f2, f3, f4, f5, f6) >= f11 + this.k) continue;
            f11 = Math.min(f11, paintArray.Q(f7, f8, f9) + f10);
        }
        Paint[] paintArray = new Paint[this.kids.length];
        int n = 0;
        int n2 = 0;
        for (Paint paint : this.kids) {
            if (paint.U(f, f2, f3, f4, f5, f6) >= f11 + this.k) {
                n2 = 1;
                continue;
            }
            Paint paint2 = paint.N(f, f2, f3, f4, f5, f6);
            n2 |= paint2 != paint ? 1 : 0;
            paintArray[n++] = paint2;
        }
        if (n2 != 0 && n != 0) return n == 1 ? paintArray[0] : new Kids2(this.k, Arrays.copyOf(paintArray, n));
        return this;
    }

    private int v(float f, float f2, float f3, float[] fArray) {
        int n = 0;
        float f4 = Float.MAX_VALUE;
        for (int i = 0; i < this.kids.length; ++i) {
            float f5 = Paints.l(this.kids[i], f, f2, f3);
            if (fArray != null) {
                fArray[i] = f5;
            }
            if (!(f5 < f4)) continue;
            f4 = f5;
            n = i;
        }
        return n;
    }

    @Override
    public float Q(float f, float f2, float f3) {
        Paint[] paintArray = this.kids;
        if (paintArray.length <= 4) {
            return this.F(f, f2, f3, null);
        }
        Depth depth = Paints.SCRATCH.get();
        float[] fArray = depth.r(paintArray.length);
        try {
            float f4 = this.F(f, f2, f3, fArray);
            return f4;
        }
        finally {
            --depth.depth;
        }
    }

    @Override
    float G(float f, float f2, float f3, float f4) {
        Paint[] paintArray = this.kids;
        if (paintArray.length <= 4) {
            return this.e(f, f2, f3, null, f4);
        }
        Depth depth = Paints.SCRATCH.get();
        float[] fArray = depth.r(paintArray.length);
        try {
            float f5 = this.e(f, f2, f3, fArray, f4);
            return f5;
        }
        finally {
            --depth.depth;
        }
    }

    private float F(float f, float f2, float f3, float[] fArray) {
        return this.e(f, f2, f3, fArray, Float.MAX_VALUE);
    }

    private float e(float f, float f2, float f3, float[] fArray, float f4) {
        float f5;
        Paint[] paintArray = this.kids;
        int n = this.v(f, f2, f3, fArray);
        float f6 = f5 = fArray != null ? fArray[n] : Paints.l(paintArray[n], f, f2, f3);
        if (f5 >= f4) {
            return f5;
        }
        float f7 = this.k;
        float f8 = paintArray[n].G(f, f2, f3, f4 == Float.MAX_VALUE ? Float.MAX_VALUE : f4 + f7);
        for (int i = 0; i < paintArray.length; ++i) {
            float f9;
            if (i == n) continue;
            float f10 = f9 = fArray != null ? fArray[i] : Paints.l(paintArray[i], f, f2, f3);
            if (f9 >= f8 + f7) continue;
            float f11 = paintArray[i].G(f, f2, f3, f8 + f7);
            if (f7 > 0.0f) {
                float f12 = Paints.q(0.5f + 0.5f * (f11 - f8) / f7);
                f8 = f11 + (f8 - f11) * f12 - f7 * f12 * (1.0f - f12);
                continue;
            }
            if (!(f11 < f8)) continue;
            f8 = f11;
        }
        return f8;
    }

    @Override
    float R(float f, float f2, float f3, OcclusionWeight occlusionWeight) {
        Paint[] paintArray = this.kids;
        int n = this.v(f, f2, f3, null);
        float f4 = paintArray[n].I(f, f2, f3, occlusionWeight);
        OcclusionWeight occlusionWeight2 = null;
        float f5 = this.k;
        for (int i = 0; i < paintArray.length; ++i) {
            Paint paint;
            if (i == n || Paints.l(paint = paintArray[i], f, f2, f3) >= f4 + f5) continue;
            if (occlusionWeight2 == null) {
                occlusionWeight2 = new OcclusionWeight();
            }
            float f6 = paint.I(f, f2, f3, occlusionWeight2);
            if (f5 > 0.0f) {
                float f7 = Paints.q(0.5f + 0.5f * (f6 - f4) / f5);
                f4 = f6 + (f4 - f6) * f7 - f5 * f7 * (1.0f - f7);
                occlusionWeight.l(occlusionWeight2, 1.0f - f7);
                continue;
            }
            if (!(f6 < f4)) continue;
            f4 = f6;
            occlusionWeight.W(occlusionWeight2);
        }
        return f4;
    }

    private static char[] a(String string) {
        char[] cArray = string.toCharArray();
        if (cArray.length >= 2) return cArray;
        cArray = cArray;
        cArray[0] = (char)(cArray[0] ^ 0x50);
        return cArray;
    }

    private static String a(int n, char[] cArray) {
        char[] cArray2;
        block11: {
            int n2;
            int n3;
            int n4;
            block10: {
                n4 = n;
                cArray2 = cArray;
                n3 = cArray.length;
                n2 = 0;
                if (!true) break block10;
                n3 = n3;
                if (n3 <= n2) break block11;
            }
            do {
                n4 = n4;
                cArray2 = cArray2;
                int n5 = n2;
                cArray2[n5] = (char)(cArray2[n5] ^ (n4 ^ (switch (n2 % 7) {
                    case 0 -> 78;
                    case 1 -> 71;
                    case 2 -> 8;
                    case 3 -> 40;
                    case 4 -> 61;
                    case 5 -> 127;
                    default -> 80;
                })));
                ++n2;
                n3 = n3;
            } while (n3 > n2);
        }
        return new String(cArray2).intern();
    }
}
