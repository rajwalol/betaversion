package krispy.event;

import krispy.event.MacroEventType;

public final class MacroTickEvent {
    public static final MacroEventType<MacroTickEvent> TYPE = new MacroEventType<MacroTickEvent>(MacroTickEvent.class);
}
