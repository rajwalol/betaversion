package krispy.weapon;

import java.util.Random;
import krispy.weapon.Clip;
import krispy.weapon.InvalidKnifeAnimation;

public final class Rest {
    static final float BLEND = 0.14f;
    public final float[] pose = (float[])Clip.REST.clone();
    private InvalidKnifeAnimation clip;
    private float time;
    private float[] from;
    private float fromT;
    private float blendDuration = 0.14f;
    private final float[] scratch = new float[15];
    private int lastEquip = -1;
    private int equipRepeats;
    private int lastInspect = -1;
    private boolean inspectDepth;
    private int nextAttack;
    private float previousSwing;
    private boolean customAttack;

    public boolean playing() {
        if (this.clip == null) return false;
        return true;
    }

    public String current() {
        if (this.clip == null) {
            return "rest";
        }
        String string = this.clip.name;
        return string;
    }

    public boolean inspecting() {
        if (this.clip == null) return false;
        if (!this.clip.name.startsWith("inspect")) return false;
        return true;
    }

    public boolean attacking() {
        if (this.clip == null) return false;
        if (!this.clip.name.startsWith("attack")) return false;
        return true;
    }

    public float renderedSwing(float f) {
        if (this.customAttack) {
            return 0.0f;
        }
        float f2 = f;
        return f2;
    }

    public void syncSwing(float f) {
        this.previousSwing = Float.isFinite(f) ? Math.max(0.0f, Math.min(1.0f, f)) : 0.0f;
    }

    public boolean observeSwing(float f, boolean bl) {
        float f2 = this.previousSwing;
        this.syncSwing(f);
        if (!(this.previousSwing > 1.0E-4f)) return false;
        if (!(f2 <= 1.0E-4f)) {
            if (!(this.previousSwing + 0.05f < f2)) return false;
        }
        boolean bl2 = true;
        boolean bl3 = bl2;
        if (!bl3) return false;
        if (!bl) return false;
        this.attack();
        return true;
    }

    public boolean stabilizesDepth() {
        return this.inspectDepth;
    }

    public void reset() {
        this.clip = null;
        this.time = 0.0f;
        this.from = null;
        this.fromT = 0.0f;
        this.blendDuration = 0.14f;
        this.inspectDepth = false;
        this.customAttack = false;
        this.previousSwing = 0.0f;
        this.nextAttack = 0;
        System.arraycopy(Clip.REST, 0, this.pose, 0, 15);
    }

    public void play(InvalidKnifeAnimation invalidKnifeAnimation) {
        boolean bl = this.clip == null && this.from == null;
        boolean bl2 = invalidKnifeAnimation.name.startsWith("attack");
        this.inspectDepth = bl2 || invalidKnifeAnimation.name.startsWith("inspect") || !bl && this.inspectDepth;
        this.customAttack = bl2 || !bl && this.customAttack;
        this.from = bl ? null : Rest.unwrapped(this.pose, invalidKnifeAnimation.sample(0.0f, this.scratch));
        this.fromT = 0.0f;
        this.blendDuration = bl2 ? 0.055f : 0.14f;
        this.clip = invalidKnifeAnimation;
        this.time = 0.0f;
    }

    public void equip(Random random) {
        int n = random.nextInt(Clip.EQUIPS.length);
        if (n == this.lastEquip && this.equipRepeats >= 1) {
            n = (n + 1 + random.nextInt(Clip.EQUIPS.length - 1)) % Clip.EQUIPS.length;
        }
        this.equipRepeats = n == this.lastEquip ? this.equipRepeats + 1 : 0;
        this.lastEquip = n;
        this.play(Clip.EQUIPS[n]);
    }

    public void inspect(Random random) {
        int n = random.nextInt(Clip.INSPECTS.length);
        if (n == this.lastInspect) {
            n = (n + 1 + random.nextInt(Clip.INSPECTS.length - 1)) % Clip.INSPECTS.length;
        }
        this.lastInspect = n;
        this.play(Clip.INSPECTS[n]);
    }

    public void inspect(Random random, boolean bl) {
        if (bl) {
            this.lastInspect = 1;
            this.play(Clip.INSPECTS[1]);
            return;
        } else {
            this.inspect(random);
        }
    }

    public void attack() {
        this.play(Clip.ATTACKS[this.nextAttack]);
        this.nextAttack = (this.nextAttack + 1) % Clip.ATTACKS.length;
    }

    public void stop() {
        if (this.clip == null) return;
        this.from = Rest.unwrapped(this.pose, Clip.REST);
        this.fromT = 0.0f;
        this.blendDuration = 0.14f;
        this.clip = null;
    }

    public void update(float f) {
        float[] fArray;
        f = Math.max(0.0f, Math.min(f, 0.1f));
        if (this.clip != null) {
            this.time += f;
            if (this.time >= this.clip.length()) {
                this.clip = null;
                fArray = Clip.REST;
            } else {
                fArray = this.clip.sample(this.time, this.scratch);
            }
        } else {
            fArray = Clip.REST;
        }
        if (this.from != null) {
            this.fromT += f;
            float f2 = Math.min(1.0f, this.fromT / this.blendDuration);
            f2 = f2 * f2 * (3.0f - 2.0f * f2);
            for (int i = 0; i < 15; ++i) {
                this.pose[i] = this.from[i] + (fArray[i] - this.from[i]) * f2;
            }
            if (f2 >= 1.0f) {
                this.from = null;
            }
        } else {
            System.arraycopy(fArray, 0, this.pose, 0, 15);
        }
        if (this.clip != null || this.from != null) return;
        this.inspectDepth = false;
        this.customAttack = false;
    }

    private static float[] unwrapped(float[] fArray, float[] fArray2) {
        float[] fArray3 = (float[])fArray.clone();
        for (int i = 0; i < 15; ++i) {
            if (!Clip.ANGLE[i]) continue;
            int n = i;
            fArray3[n] = fArray3[n] - 360.0f * (float)Math.round((fArray3[i] - fArray2[i]) / 360.0f);
        }
        float f = fArray3[3] + 180.0f;
        float f2 = 180.0f - fArray3[4];
        float f3 = fArray3[5] + 180.0f;
        f -= 360.0f * (float)Math.round((f - fArray2[3]) / 360.0f);
        f2 -= 360.0f * (float)Math.round((f2 - fArray2[4]) / 360.0f);
        f3 -= 360.0f * (float)Math.round((f3 - fArray2[5]) / 360.0f);
        float f4 = Rest.square(fArray3[3] - fArray2[3]) + Rest.square(fArray3[4] - fArray2[4]) + Rest.square(fArray3[5] - fArray2[5]);
        float f5 = Rest.square(f - fArray2[3]) + Rest.square(f2 - fArray2[4]) + Rest.square(f3 - fArray2[5]);
        if (!(f5 < f4)) return fArray3;
        fArray3[3] = f;
        fArray3[4] = f2;
        fArray3[5] = f3;
        return fArray3;
    }

    private static float square(float f) {
        return f * f;
    }
}
