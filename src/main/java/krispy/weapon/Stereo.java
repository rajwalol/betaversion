package krispy.weapon;

final class Stereo {
    final float[] stereo;
    final float gain;
    int pos;

    Stereo(float[] fArray, float f) {
        this.stereo = fArray;
        this.gain = f;
    }
}
