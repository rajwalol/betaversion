package krispy.module.settings;

import java.util.Random;
import krispy.module.settings.Setting;

public class RangeSetting
extends Setting {
    private final double min;
    private final double max;
    private final double step;
    private final double defaultMin;
    private final double defaultMax;
    private double currentMin;
    private double currentMax;

    public RangeSetting(CharSequence charSequence, double d, double d2, double d3, double d4, double d5) {
        super(charSequence);
        this.min = d;
        this.max = d2;
        this.step = d3;
        this.currentMin = d4;
        this.currentMax = d5;
        this.defaultMin = d4;
        this.defaultMax = d5;
    }

    public int getMinInt() {
        return (int)this.currentMin;
    }

    public float getMinFloat() {
        return (float)this.currentMin;
    }

    public long getMinLong() {
        return (long)this.currentMin;
    }

    public int getMaxInt() {
        return (int)this.currentMax;
    }

    public float getMaxFloat() {
        return (float)this.currentMax;
    }

    public long getMaxLong() {
        return (long)this.currentMax;
    }

    public double getMinValue() {
        return this.min;
    }

    public double getMaxValue() {
        return this.max;
    }

    public double getCurrentMin() {
        return this.currentMin;
    }

    public double getCurrentMax() {
        return this.currentMax;
    }

    public double getDefaultMin() {
        return this.defaultMin;
    }

    public double getDefaultMax() {
        return this.defaultMax;
    }

    public double getStep() {
        return this.step;
    }

    public double getRandomDoubleInRange() {
        return this.getCurrentMax() > this.getCurrentMin() ? new Random().nextDouble(this.getCurrentMin(), this.getCurrentMax()) : this.getCurrentMin();
    }

    public int getRandomIntInRange() {
        return this.getCurrentMax() > this.getCurrentMin() ? new Random().nextInt(this.getMinInt(), this.getMaxInt()) : this.getMinInt();
    }

    public float getRandomFloatInRange() {
        return this.getCurrentMax() > this.getCurrentMin() ? new Random().nextFloat(this.getMinFloat(), this.getMaxFloat()) : this.getMinFloat();
    }

    public long getRandomLongInRange() {
        return this.getCurrentMax() > this.getCurrentMin() ? new Random().nextLong(this.getMinLong(), this.getMaxLong()) : this.getMinLong();
    }

    public void setCurrentMin(double d) {
        double d2 = 1.0 / this.step;
        this.currentMin = (double)Math.round(Math.max(this.min, Math.min(this.max, d)) * d2) / d2;
    }

    public void setCurrentMax(double d) {
        double d2 = 1.0 / this.step;
        this.currentMax = (double)Math.round(Math.max(this.min, Math.min(this.max, d)) * d2) / d2;
    }
}
