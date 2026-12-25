package krispy.weapon;

import krispy.weapon.Counter;

public interface KnifeHost {
    public void unlockSound();

    public void equip();

    public void close();

    public Counter knife(int var1, int var2, float var3, float var4, float var5, float var6);

    default public void hoverSound() {
    }

    default public void clickSound() {
    }
}
