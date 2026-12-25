package krispy.event;

import krispy.event.CancellableEvent;

public class ItemUseReturnEvent
extends CancellableEvent {
    public int cooldown;

    public ItemUseReturnEvent(int n) {
        this.cooldown = n;
    }
}
