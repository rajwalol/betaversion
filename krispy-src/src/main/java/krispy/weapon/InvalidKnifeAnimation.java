package krispy.weapon;

import java.util.ArrayList;
import java.util.List;
import krispy.weapon.Clip;

public final class InvalidKnifeAnimation {
    public final String name;
    final List<float[]> keys = new ArrayList<float[]>();
    final List<Float> times = new ArrayList<Float>();
    private float[] last = (float[])Clip.REST.clone();
    private float[][] tangents;

    InvalidKnifeAnimation(String string) {
        this.name = string;
    }

    InvalidKnifeAnimation raw(double d, float[] fArray) {
        if (!Double.isFinite(d) || d < 0.0 || fArray.length != 15 || !this.times.isEmpty() && d <= (double)this.times.get(this.times.size() - 1).floatValue()) {
            throw new IllegalArgumentException("Invalid knife animation key time");
        }
        for (float f : fArray) {
            if (Float.isFinite(f)) continue;
            throw new IllegalArgumentException("Invalid knife animation pose");
        }
        this.times.add(Float.valueOf((float)d));
        this.keys.add((float[])fArray.clone());
        this.last = (float[])fArray.clone();
        this.tangents = null;
        return this;
    }

    InvalidKnifeAnimation k(double d, Object ... objectArray) {
        float[] fArray = (float[])this.last.clone();
        for (int i = 0; i < objectArray.length; i += 2) {
            String string = (String)objectArray[i];
            int n = Clip.channel(string);
            fArray[n] = ((Number)objectArray[i + 1]).floatValue();
        }
        if (!this.times.isEmpty() && Math.abs(this.times.get(this.times.size() - 1).floatValue() - (float)d) < 1.0E-6f) {
            this.keys.set(this.keys.size() - 1, fArray);
        } else {
            this.times.add(Float.valueOf((float)d));
            this.keys.add(fArray);
        }
        this.last = fArray;
        this.tangents = null;
        return this;
    }

    public float length() {
        return this.times.get(this.times.size() - 1).floatValue();
    }

    public float[] sample(float f, float[] fArray) {
        int n;
        if (this.tangents == null) {
            this.tangents = this.slopes();
        }
        int n2 = this.times.size();
        if (f <= this.times.get(0).floatValue()) {
            System.arraycopy(this.keys.get(0), 0, fArray, 0, 15);
            return fArray;
        }
        if (f >= this.times.get(n2 - 1).floatValue()) {
            System.arraycopy(this.keys.get(n2 - 1), 0, fArray, 0, 15);
            return fArray;
        }
        for (n = 0; n < n2 - 2 && f > this.times.get(n + 1).floatValue(); ++n) {
        }
        float f2 = this.times.get(n).floatValue();
        float f3 = this.times.get(n + 1).floatValue();
        float f4 = f3 - f2;
        float f5 = (f - f2) / f4;
        float f6 = f5 * f5;
        float f7 = f6 * f5;
        float f8 = 2.0f * f7 - 3.0f * f6 + 1.0f;
        float f9 = f7 - 2.0f * f6 + f5;
        float f10 = -2.0f * f7 + 3.0f * f6;
        float f11 = f7 - f6;
        float[] fArray2 = this.keys.get(n);
        float[] fArray3 = this.keys.get(n + 1);
        for (int i = 0; i < 15; ++i) {
            fArray[i] = f8 * fArray2[i] + f9 * f4 * this.tangents[n][i] + f10 * fArray3[i] + f11 * f4 * this.tangents[n + 1][i];
        }
        return fArray;
    }

    private float[][] slopes() {
        int n = this.times.size();
        float[][] fArray = new float[n][15];
        for (int i = 0; i < 15; ++i) {
            int n2;
            float[] fArray2 = new float[Math.max(1, n - 1)];
            for (n2 = 0; n2 < n - 1; ++n2) {
                fArray2[n2] = (this.keys.get(n2 + 1)[i] - this.keys.get(n2)[i]) / (this.times.get(n2 + 1).floatValue() - this.times.get(n2).floatValue());
            }
            for (n2 = 1; n2 < n - 1; ++n2) {
                if (fArray2[n2 - 1] * fArray2[n2] <= 0.0f) {
                    fArray[n2][i] = 0.0f;
                    continue;
                }
                float f = this.times.get(n2).floatValue() - this.times.get(n2 - 1).floatValue();
                float f2 = this.times.get(n2 + 1).floatValue() - this.times.get(n2).floatValue();
                float f3 = 2.0f * f2 + f;
                float f4 = f2 + 2.0f * f;
                fArray[n2][i] = (f3 + f4) / (f3 / fArray2[n2 - 1] + f4 / fArray2[n2]);
            }
        }
        return fArray;
    }
}
