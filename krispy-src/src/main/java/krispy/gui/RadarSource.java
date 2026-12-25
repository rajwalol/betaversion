package krispy.gui;

import krispy.gui.MarkStore;

public interface RadarSource {
    public float yaw();

    public void scan(float var1, boolean var2, MarkStore var3);
}
