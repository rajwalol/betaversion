package krispy.event;

import krispy.event.CancellableEvent;

public class MouseScrollEvent
extends CancellableEvent {
    public double amount;

    public MouseScrollEvent(double d) {
        this.amount = d;
    }
}
