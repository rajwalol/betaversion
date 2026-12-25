package krispy.weapon;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import krispy.weapon.InvalidKnifeAnimation;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class Clip {
    public static final int DX = 0;
    public static final int DY = 1;
    public static final int DZ = 2;
    public static final int RX = 3;
    public static final int RY = 4;
    public static final int RZ = 5;
    public static final int THETA = 6;
    public static final int PHI = 7;
    public static final int SPIN = 8;
    public static final int FRONT = 9;
    public static final int REAR = 10;
    public static final int TWIRL = 11;
    public static final int HX = 12;
    public static final int HY = 13;
    public static final int HZ = 14;
    public static final int COUNT = 15;
    static final String[] NAMES = new String[]{"dx", "dy", "dz", "rx", "ry", "rz", "theta", "phi", "spin", "front", "rear", "twirl", "hx", "hy", "hz"};
    static final boolean[] ANGLE = new boolean[]{false, false, false, true, true, true, true, true, true, true, true, true, false, false, false};
    static final float OFFSET_X = -0.1948f;
    static final float OFFSET_Y = 0.092f;
    static final float OFFSET_Z = 0.0155f;
    static final float ARM_YAW = -16.08f;
    static final float ARM_PITCH = 1.92f;
    static final float ARM_LEAN = 34.94f;
    static final float ARM_ROLL = 18.13f;
    static final float ARM_SCALE = 0.8614f;
    static final float HUB_SCREEN_X = 0.6359562f;
    static final float HUB_SCREEN_Y = 0.7171455f;
    static final float HUB_DEPTH = 1.08f;
    static final float KNIFE_LENGTH = 0.8716f;
    static final float VIEW_DROP = 0.06f;
    static final float HUB = 0.26f;
    static final Vector3f PIN_FRONT = new Vector3f(-0.05274f, 0.22078f, 0.0f);
    static final Vector3f PIN_REAR = new Vector3f(-0.00229f, 0.25165f, -0.00165f);
    static final Vector3f REAR_GRIP = new Vector3f((Vector3fc)PIN_REAR).lerp((Vector3fc)new Vector3f(0.0525f, -0.2494f, -0.0093f), 0.35f);
    static final Vector3f PALM_GRIP = new Vector3f(-1.0f, 8.7f, -1.2f);
    public static final float[] REST = new float[]{0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 156.64f, 10.81f, 54.12f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f};
    static final Vector3f HAND = Clip.hand();
    static final Vector3f AXIS = Clip.armMatrix(0.0f, new Matrix4f()).transformDirection(new Vector3f(0.0f, 1.0f, 0.0f)).normalize();
    private static final Matrix4f REST_ARM = Clip.armMatrix(0.0f, new Matrix4f());
    private static final Matrix4f REST_ARM_INV = new Matrix4f((Matrix4fc)REST_ARM).invert();
    static final Object[] ON = new Object[]{"hx", 0.0785, "hy", 0.0797, "hz", 0.166};
    static final Object[] RAISED = new Object[]{"dx", -0.03, "dy", 0.08, "dz", 0.08, "rz", -6, "rx", 0, "ry", 0, "hx", 0.0785, "hy", 0.0797, "hz", 0.166};
    static final Object[] FAN = new Object[]{"theta", 95, "phi", 10, "spin", 0, "front", 290, "rear", 100, "twirl", 0};
    private static final Map<String, InvalidKnifeAnimation> DATA = Clip.load();
    public static final InvalidKnifeAnimation[] EQUIPS = new InvalidKnifeAnimation[]{Clip.pick("equip1", Clip.equip1()), Clip.pick("equip2", Clip.equip2())};
    public static final InvalidKnifeAnimation[] INSPECTS = new InvalidKnifeAnimation[]{Clip.pick("inspect1", Clip.inspect1()), Clip.pick("inspect2", Clip.inspect2()), Clip.pick("inspect3", Clip.inspect3())};
    public static final InvalidKnifeAnimation[] ATTACKS = new InvalidKnifeAnimation[]{Clip.pick("attack1", Clip.attack1()), Clip.pick("attack2", Clip.attack2()), Clip.pick("attack3", Clip.attack3())};

    private Clip() {
    }

    private static Vector3f hand() {
        float f = (float)Math.tan(Math.toRadians(35.0));
        float f2 = 1.7784986f;
        return new Vector3f(0.29366547f * f * f2, -0.4690343f * f, -1.08f);
    }

    public static Matrix4f armMatrix(float f, Matrix4f matrix4f) {
        float f2 = (float)Math.sqrt(f);
        float f3 = -0.3f * (float)Math.sin((double)f2 * Math.PI);
        float f4 = 0.4f * (float)Math.sin((double)f2 * Math.PI * 2.0);
        float f5 = -0.4f * (float)Math.sin((double)f * Math.PI);
        matrix4f.identity();
        matrix4f.translate(-0.1948f, 0.092f, 0.0155f);
        matrix4f.translate(f3 + 0.64000005f, f4 - 0.6f, f5 - 0.71999997f);
        matrix4f.rotateY(Clip.rad(-16.08f)).rotateX(Clip.rad(1.92f)).rotateZ(Clip.rad(34.94f));
        matrix4f.scale(0.8614f);
        matrix4f.rotateY(Clip.rad(45.0f));
        float f6 = (float)Math.sin((double)(f * f) * Math.PI);
        float f7 = (float)Math.sin((double)f2 * Math.PI);
        matrix4f.rotateY(Clip.rad(f7 * 70.0f));
        matrix4f.rotateZ(Clip.rad(f6 * -20.0f));
        matrix4f.translate(-1.0f, 3.6f, 3.5f);
        matrix4f.rotateZ(Clip.rad(120.0f));
        matrix4f.rotateX(Clip.rad(200.0f));
        matrix4f.rotateY(Clip.rad(-135.0f));
        matrix4f.translate(5.6f, 0.0f, 0.0f);
        matrix4f.translate(-0.3125f, 0.125f, 0.0f);
        matrix4f.rotateZ(0.1f);
        matrix4f.scale(0.0625f);
        matrix4f.translate(-1.0f, 0.0f, 0.0f).rotateY(Clip.rad(18.13f)).translate(1.0f, 0.0f, 0.0f);
        return matrix4f;
    }

    public static void matrices(float[] fArray, float f, Matrix4f matrix4f, Matrix4f[] matrix4fArray) {
        Clip.matrices(fArray, f, matrix4f, matrix4fArray, false);
    }

    public static void matrices(float[] fArray, float f, Matrix4f matrix4f, Matrix4f[] matrix4fArray, boolean bl) {
        Matrix4f matrix4f2 = Clip.armMatrix(f, new Matrix4f());
        Matrix4f matrix4f3 = new Matrix4f((Matrix4fc)matrix4f2).mul((Matrix4fc)REST_ARM_INV);
        Matrix4f matrix4f4 = new Matrix4f().translate(fArray[0], fArray[1], fArray[2]).translate((Vector3fc)HAND).rotateX(Clip.rad(fArray[3])).rotateY(Clip.rad(fArray[4])).rotateZ(Clip.rad(fArray[5])).translate(-Clip.HAND.x, -Clip.HAND.y, -Clip.HAND.z);
        matrix4f.set((Matrix4fc)matrix4f4).mul((Matrix4fc)matrix4f2);
        Matrix4f matrix4f5 = new Matrix4f((Matrix4fc)matrix4f4).mul((Matrix4fc)matrix4f3).translate(Clip.HAND.x + fArray[12], Clip.HAND.y + fArray[13], Clip.HAND.z + fArray[14]).rotate(Clip.rad(fArray[11]), (Vector3fc)AXIS).mul((Matrix4fc)Clip.basis(fArray[6], fArray[7])).rotateY(Clip.rad(fArray[8])).scale(0.8716f).translate(0.0f, -0.26f, 0.0f);
        matrix4fArray[1].set((Matrix4fc)matrix4f5);
        matrix4fArray[0].set((Matrix4fc)matrix4f5).mul((Matrix4fc)Clip.about(PIN_FRONT, fArray[9]));
        matrix4fArray[2].set((Matrix4fc)matrix4f5).mul((Matrix4fc)Clip.about(PIN_REAR, fArray[10]));
        matrix4fArray[3].set((Matrix4fc)matrix4fArray[2]);
        float f2 = Clip.gripWeight(fArray);
        if (f2 > 0.0f) {
            Vector3f vector3f = matrix4fArray[2].transformPosition(new Vector3f((Vector3fc)REAR_GRIP));
            Vector3f vector3f2 = vector3f.sub((Vector3fc)matrix4f.transformPosition(new Vector3f((Vector3fc)PALM_GRIP)));
            float f3 = vector3f2.length();
            vector3f2.mul(f2 * (f3 > 0.22f ? 0.22f / f3 : 1.0f));
            matrix4f.m30(matrix4f.m30() + vector3f2.x);
            matrix4f.m31(matrix4f.m31() + vector3f2.y);
            matrix4f.m32(matrix4f.m32() + vector3f2.z);
        }
        matrix4f.m31(matrix4f.m31() - 0.06f);
        for (Matrix4f matrix4f6 : matrix4fArray) {
            matrix4f6.m31(matrix4f6.m31() - 0.06f);
        }
        if (!bl) return;
        matrix4f2.m31(matrix4f2.m31() - 0.06f);
        Clip.stabilizeInspectDepth(matrix4f2, matrix4f, matrix4fArray);
    }

    private static void stabilizeInspectDepth(Matrix4f matrix4f, Matrix4f matrix4f2, Matrix4f[] matrix4fArray) {
        float f;
        float f2;
        float f3 = -matrix4f2.m00() + 8.0f * matrix4f2.m10() + matrix4f2.m30();
        float f4 = -matrix4f2.m01() + 8.0f * matrix4f2.m11() + matrix4f2.m31();
        float f5 = -matrix4f2.m02() + 8.0f * matrix4f2.m12() + matrix4f2.m32();
        float f6 = -matrix4f.m02() + 8.0f * matrix4f.m12() + matrix4f.m32();
        float f7 = Math.max(0.0f, f5 - f6);
        f7 = Math.max(f7, Clip.nearestArmZ(matrix4f2) - Clip.nearestArmZ(matrix4f));
        float f8 = Clip.projectedHandRadiusSquared(matrix4f, 0.0f);
        float f9 = f8 * 1.0201f;
        if (Clip.projectedHandRadiusSquared(matrix4f2, f7) > f9) {
            f2 = f7;
            for (f = f7 + 1.0f; Clip.projectedHandRadiusSquared(matrix4f2, f) > f9 && f < 4.0f; f += 1.0f) {
            }
            for (int i = 0; i < 13; ++i) {
                float f10 = (f2 + f) * 0.5f;
                if (Clip.projectedHandRadiusSquared(matrix4f2, f10) > f9) {
                    f2 = f10;
                    continue;
                }
                f = f10;
            }
            f7 = f;
        }
        if (f7 <= 1.0E-6f || f5 >= -0.01f) {
            return;
        }
        f2 = -f7 * f3 / f5;
        f = -f7 * f4 / f5;
        Clip.shift(matrix4f2, f2, f, -f7);
        for (Matrix4f matrix4f3 : matrix4fArray) {
            Clip.shift(matrix4f3, f2, f, -f7);
        }
    }

    private static float nearestArmZ(Matrix4f matrix4f) {
        float f = matrix4f.m02() >= 0.0f ? 1.0f : -3.0f;
        float f2 = matrix4f.m12() >= 0.0f ? 10.0f : -2.0f;
        float f3 = matrix4f.m22() >= 0.0f ? 2.0f : -2.0f;
        return matrix4f.m02() * f + matrix4f.m12() * f2 + matrix4f.m22() * f3 + matrix4f.m32();
    }

    private static float projectedHandRadiusSquared(Matrix4f matrix4f, float f) {
        float f2 = -matrix4f.m00() + 8.0f * matrix4f.m10() + matrix4f.m30();
        float f3 = -matrix4f.m01() + 8.0f * matrix4f.m11() + matrix4f.m31();
        float f4 = -matrix4f.m02() + 8.0f * matrix4f.m12() + matrix4f.m32();
        if (f4 >= -0.01f) {
            return Float.POSITIVE_INFINITY;
        }
        float f5 = -f * f2 / f4;
        float f6 = -f * f3 / f4;
        float f7 = f2 / -f4;
        float f8 = f3 / -f4;
        float f9 = 0.0f;
        for (int i = 0; i < 8; ++i) {
            float f10 = (i & 1) == 0 ? -3.0f : 1.0f;
            float f11 = (i & 2) == 0 ? 6.0f : 10.0f;
            float f12 = (i & 4) == 0 ? -2.0f : 2.0f;
            float f13 = matrix4f.m00() * f10 + matrix4f.m10() * f11 + matrix4f.m20() * f12 + matrix4f.m30() + f5;
            float f14 = matrix4f.m01() * f10 + matrix4f.m11() * f11 + matrix4f.m21() * f12 + matrix4f.m31() + f6;
            float f15 = matrix4f.m02() * f10 + matrix4f.m12() * f11 + matrix4f.m22() * f12 + matrix4f.m32() - f;
            if (f15 >= -0.01f) {
                return Float.POSITIVE_INFINITY;
            }
            float f16 = f13 / -f15 - f7;
            float f17 = f14 / -f15 - f8;
            f9 = Math.max(f9, f16 * f16 + f17 * f17);
        }
        return f9;
    }

    private static void shift(Matrix4f matrix4f, float f, float f2, float f3) {
        matrix4f.m30(matrix4f.m30() + f);
        matrix4f.m31(matrix4f.m31() + f2);
        matrix4f.m32(matrix4f.m32() + f3);
    }

    static float gripWeight(float[] fArray) {
        float f = Math.abs(Clip.shortAngle(fArray[9] - fArray[10]));
        float f2 = Clip.ramp(12.0f, 36.0f, f) * (1.0f - Clip.ramp(60.0f, 100.0f, f));
        float f3 = Clip.shortAngle(fArray[6]);
        float f4 = Clip.ramp(12.0f, 28.0f, f3) * (1.0f - Clip.ramp(52.0f, 75.0f, f3));
        float f5 = 1.0f - Clip.ramp(40.0f, 65.0f, Math.abs(Clip.shortAngle(fArray[8])));
        float f6 = 1.0f - Clip.ramp(18.0f, 40.0f, Math.abs(Clip.shortAngle(fArray[10])));
        float f7 = 1.0f - Clip.ramp(38.0f, 65.0f, Math.abs(Clip.shortAngle(fArray[9])));
        return f2 * f4 * f5 * f6 * f7;
    }

    private static float shortAngle(float f) {
        return f - 360.0f * (float)Math.round(f / 360.0f);
    }

    private static float ramp(float f, float f2, float f3) {
        float f4 = Math.max(0.0f, Math.min(1.0f, (f3 - f) / (f2 - f)));
        return f4 * f4 * (3.0f - 2.0f * f4);
    }

    static Matrix4f basis(float f, float f2) {
        double d = Math.toRadians(f);
        double d2 = Math.toRadians(f2);
        Vector3f vector3f = new Vector3f((float)(Math.cos(d) * Math.cos(d2)), (float)(Math.sin(d) * Math.cos(d2)), (float)(-Math.sin(d2))).normalize();
        Vector3f vector3f2 = new Vector3f(0.0f, 0.0f, 1.0f);
        vector3f2.sub((Vector3fc)new Vector3f((Vector3fc)vector3f).mul(vector3f2.dot((Vector3fc)vector3f))).normalize();
        Vector3f vector3f3 = new Vector3f((Vector3fc)vector3f).cross((Vector3fc)vector3f2).normalize();
        return new Matrix4f(vector3f3.x, vector3f3.y, vector3f3.z, 0.0f, vector3f.x, vector3f.y, vector3f.z, 0.0f, vector3f2.x, vector3f2.y, vector3f2.z, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f);
    }

    static Matrix4f about(Vector3f vector3f, float f) {
        return new Matrix4f().translate((Vector3fc)vector3f).rotateZ(Clip.rad(f)).translate(-vector3f.x, -vector3f.y, -vector3f.z);
    }

    static float rad(float f) {
        return (float)Math.toRadians(f);
    }

    static int channel(String string) {
        for (int i = 0; i < 15; ++i) {
            if (!NAMES[i].equals(string)) continue;
            return i;
        }
        throw new IllegalArgumentException("no channel " + string);
    }

    static InvalidKnifeAnimation clip(String string) {
        return new InvalidKnifeAnimation(string);
    }

    private static InvalidKnifeAnimation pick(String string, InvalidKnifeAnimation invalidKnifeAnimation) {
        InvalidKnifeAnimation invalidKnifeAnimation2 = DATA.get(string);
        return invalidKnifeAnimation2 != null && invalidKnifeAnimation2.times.size() > 1 ? invalidKnifeAnimation2 : invalidKnifeAnimation;
    }

    private static Map<String, InvalidKnifeAnimation> load() {
        HashMap<String, InvalidKnifeAnimation> hashMap = new HashMap<String, InvalidKnifeAnimation>();
        try (InputStream inputStream = Clip.class.getResourceAsStream("/assets/r87f4560b4c09f4/r4052d0788e07a9/knife_anims.txt");){
            if (inputStream == null) {
                HashMap<String, InvalidKnifeAnimation> hashMap2 = hashMap;
                return hashMap2;
            }
            InvalidKnifeAnimation invalidKnifeAnimation = null;
            String[] stringArray = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8).split("\\R");
            int n = stringArray.length;
            int n2 = 0;
            while (n2 < n) {
                String string = stringArray[n2];
                String[] stringArray2 = string.trim().split("\\s+");
                if (stringArray2.length >= 2 && stringArray2[0].equals("clip")) {
                    invalidKnifeAnimation = new InvalidKnifeAnimation(stringArray2[1]);
                    hashMap.put(stringArray2[1], invalidKnifeAnimation);
                } else if (invalidKnifeAnimation != null && stringArray2.length == 17 && stringArray2[0].equals("k")) {
                    float[] fArray = new float[15];
                    for (int i = 0; i < 15; ++i) {
                        fArray[i] = Float.parseFloat(stringArray2[i + 2]);
                    }
                    invalidKnifeAnimation.raw(Float.parseFloat(stringArray2[1]), fArray);
                }
                ++n2;
            }
            return hashMap;
        }
        catch (Throwable throwable) {
            System.err.println("Krispy: knife animations unavailable: " + String.valueOf(throwable));
            return new HashMap<String, InvalidKnifeAnimation>();
        }
    }

    static Object[] with(Object[] objectArray, Object ... objectArray2) {
        Object[] objectArray3 = new Object[objectArray.length + objectArray2.length];
        System.arraycopy(objectArray, 0, objectArray3, 0, objectArray.length);
        System.arraycopy(objectArray2, 0, objectArray3, objectArray.length, objectArray2.length);
        return objectArray3;
    }

    static Object[] rest(Object ... objectArray) {
        return Clip.with(new Object[]{"dx", 0, "dy", 0, "dz", 0, "rx", 0, "ry", 0, "rz", 0, "theta", Float.valueOf(REST[6]), "phi", Float.valueOf(REST[7]), "spin", Float.valueOf(REST[8]), "front", 0, "rear", 0, "twirl", 0, "hx", 0, "hy", 0, "hz", 0}, objectArray);
    }

    static InvalidKnifeAnimation equip1() {
        return Clip.clip("equip1").k(0.0, Clip.rest(Clip.with(ON, "dx", 0.04, "dy", -0.5, "dz", 0.05, "rz", 6, "theta", 96, "phi", 24, "spin", 25, "front", 180, "rear", -180))).k(0.14, "dx", -0.02, "dy", -0.06, "dz", 0.08, "rz", 0, "theta", 95, "phi", 26).k(0.25, "dx", -0.06, "dy", 0.12, "dz", 0.11, "rz", -6, "theta", 92, "phi", 28, "spin", 20).k(0.41, "dx", -0.07, "dy", 0.13, "rz", -8, "theta", 90, "phi", 26).k(0.48, "front", 0, "rz", 4, "theta", 106, "phi", 14, "dy", 0.12).k(0.54, "rear", 0, "theta", 116, "phi", 8, "spin", 22, "rz", 7).k(0.64, "dx", -0.05, "dy", 0.08, "dz", 0.07, "rz", 6, "theta", 128, "phi", 6, "spin", 32).k(0.88, Clip.rest(new Object[0]));
    }

    static InvalidKnifeAnimation equip2() {
        return Clip.clip("equip2").k(0.0, Clip.rest(Clip.with(ON, "dx", 0.06, "dy", -0.52, "dz", 0.05, "rz", 12, "theta", 72, "phi", 24, "spin", 0, "front", 180, "rear", -180))).k(0.1, "dx", -0.01, "dy", -0.02, "dz", 0.08, "rz", 0, "ry", 8, "theta", 80).k(0.19, "dx", -0.05, "dy", 0.12, "dz", 0.12, "rz", -8, "ry", 14, "theta", 84, "phi", 28).k(0.27, "dy", 0.13, "theta", 86).k(0.4, "twirl", -180, "theta", 58, "phi", 10, "ry", 20).k(0.5, "twirl", -360, "theta", 14, "phi", 0, "front", 0, "spin", 8).k(0.58, "rear", 0, "theta", 4, "ry", 12).k(0.68, "theta", 98, "spin", 25, "dy", 0.09, "dz", 0.08, "rz", -4, "ry", 4).k(0.9, Clip.rest("twirl", -360));
    }

    static InvalidKnifeAnimation inspect1() {
        return Clip.clip("inspect1").k(0.0, Clip.rest(new Object[0])).k(0.26, Clip.with(RAISED, "theta", 100, "phi", 8, "spin", 20, "front", -150)).k(0.48, "front", -360, "theta", 96, "spin", 8).k(0.7, Clip.with(FAN, "front", -430)).k(1.55, "rz", -8, "ry", 6, "dy", 0.085, "spin", 6, "theta", 92).k(2.4, "rz", -5, "ry", -3, "dy", 0.075, "spin", -5, "theta", 97).k(2.6, "rz", -6, "ry", 0, "dy", 0.08, "spin", 0, "theta", 95).k(2.83, "front", -540, "rear", 180, "theta", 100, "spin", 15).k(3.05, "theta", 205, "dy", 0.03, "dz", 0.12, "rz", 4, "spin", 40).k(3.25, "dx", 0.0, "dy", -0.14, "dz", 0.04, "rz", 10, "theta", 190).k(3.55, "front", -360, "rear", 0, "theta", 165, "dy", -0.04, "dz", 0.0, "rz", 3, "spin", 50, "phi", 9, "hx", 0.02, "hy", 0.02, "hz", 0.04).k(3.85, Clip.rest("front", -360));
    }

    static InvalidKnifeAnimation inspect2() {
        return Clip.clip("inspect2").k(0.0, Clip.rest(new Object[0])).k(0.24, Clip.with(RAISED, "theta", 175, "phi", 0, "spin", 0, "front", 180, "rear", -180)).k(0.3, "twirl", 0).k(1.04, "twirl", 720).k(1.28, "theta", 96, "spin", 90).k(1.56, FAN).k(2.4, "rz", -8, "ry", 6, "dy", 0.085, "spin", 6, "theta", 92).k(3.2, "rz", -5, "ry", -3, "dy", 0.075, "spin", -5, "theta", 97).k(3.36, "rz", -6, "ry", 0, "dy", 0.08, "spin", 0, "theta", 95).k(3.58, "front", 540, "rear", 180, "theta", 100, "spin", 15).k(3.8, "theta", 205, "dy", 0.03, "dz", 0.12, "rz", 4, "spin", 40).k(3.98, "dx", 0.0, "dy", -0.14, "dz", 0.04, "rz", 10, "theta", 190).k(4.26, "front", 360, "rear", 0, "theta", 165, "dy", -0.04, "dz", 0.0, "rz", 3, "spin", 50, "phi", 9, "hx", 0.02, "hy", 0.02, "hz", 0.04).k(4.5, Clip.rest("front", 360, "twirl", 720));
    }

    static InvalidKnifeAnimation inspect3() {
        return Clip.clip("inspect3").k(0.0, Clip.rest(new Object[0])).k(0.24, Clip.with(RAISED, "theta", 250, "phi", 0, "spin", 30, "front", 180, "rear", -180)).k(0.48, "theta", 185, "spin", 390).k(0.72, "theta", 92, "spin", 450).k(0.9, "spin", 360).k(1.08, Clip.with(FAN, "spin", 360)).k(1.9, "rz", -8, "ry", 6, "dy", 0.085, "spin", 366, "theta", 92).k(2.78, "rz", -5, "ry", -3, "dy", 0.075, "spin", 355, "theta", 97).k(2.94, "rz", -6, "ry", 0, "dy", 0.08, "spin", 360, "theta", 95).k(3.16, "theta", 140, "front", 180, "rear", 180, "spin", 380).k(3.38, "theta", 185, "dy", 0.03, "dz", 0.1, "rz", 6, "spin", 400).k(3.58, "dx", 0.0, "dy", -0.13, "dz", 0.04, "rz", 10).k(3.88, "front", 0, "rear", 0, "theta", 165, "dy", -0.04, "dz", 0.0, "rz", 3, "spin", 410, "phi", 9, "hx", 0.02, "hy", 0.02, "hz", 0.04).k(4.16, Clip.rest("spin", Float.valueOf(REST[8] + 360.0f)));
    }

    static InvalidKnifeAnimation attack1() {
        return Clip.clip("attack1").k(0.0, Clip.rest(new Object[0])).k(0.07, "dx", 0.45, "dy", 0.35, "ry", -70, "rz", -35).k(0.19, "dx", -0.55, "dy", -0.8, "ry", -35, "rz", 18).k(0.6, "dx", -0.3, "dy", -0.85, "ry", -15, "rz", 5).k(1.0, Clip.rest(new Object[0]));
    }

    static InvalidKnifeAnimation attack2() {
        return Clip.clip("attack2").k(0.0, Clip.rest(new Object[0])).k(0.12, "dx", -0.15, "dy", 0.25, "ry", -125, "rz", -10).k(0.3, "dx", -0.7, "dy", 0.16, "ry", -100, "rz", -25).k(0.6, "dx", -0.35, "dy", -0.85, "ry", -25, "rz", 5).k(1.0, Clip.rest(new Object[0]));
    }

    static InvalidKnifeAnimation attack3() {
        return Clip.clip("attack3").k(0.0, Clip.rest(new Object[0])).k(0.1, "dx", -0.2, "dy", -0.08, "ry", -35, "rz", -5).k(0.24, "dx", -0.05, "dy", 0.3, "ry", -125, "rz", -10).k(0.4, "dx", -0.7, "dy", 0.1, "ry", -100, "rz", -25).k(0.69, "dx", -0.35, "dy", -0.85, "ry", -25, "rz", 5).k(1.1, Clip.rest(new Object[0]));
    }

    public static InvalidKnifeAnimation named(String string) {
        for (InvalidKnifeAnimation invalidKnifeAnimation : EQUIPS) {
            if (!invalidKnifeAnimation.name.equals(string)) continue;
            return invalidKnifeAnimation;
        }
        for (InvalidKnifeAnimation invalidKnifeAnimation : INSPECTS) {
            if (!invalidKnifeAnimation.name.equals(string)) continue;
            return invalidKnifeAnimation;
        }
        for (InvalidKnifeAnimation invalidKnifeAnimation : ATTACKS) {
            if (!invalidKnifeAnimation.name.equals(string)) continue;
            return invalidKnifeAnimation;
        }
        return null;
    }

    public static float[] parse(String string) {
        float[] fArray = (float[])REST.clone();
        if (string == null || string.isBlank()) return fArray;
        for (String string2 : string.split(",")) {
            String[] stringArray = string2.trim().split("=");
            fArray[Clip.channel((String)stringArray[0].trim())] = Float.parseFloat(stringArray[1].trim());
        }
        return fArray;
    }
}
