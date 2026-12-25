package krispy.util;

import java.util.Iterator;
import java.util.NoSuchElementException;
import krispy.util.EntityGenericExplode;
import net.minecraft.class_1297;

class ValOriginal
implements Iterator<class_1297> {
    private final Iterator<class_1297> source;
    private class_1297 next;
    private boolean ready;
    final Iterable val$original;
    final int val$mask;

    ValOriginal(Iterable iterable, int n) {
        this.val$original = iterable;
        this.val$mask = n;
        this.source = this.val$original.iterator();
    }

    private void advance() {
        while (!this.ready && this.source.hasNext()) {
            class_1297 class_12972 = this.source.next();
            if (EntityGenericExplode.hideEntity(class_12972, this.val$mask)) continue;
            this.next = class_12972;
            this.ready = true;
        }
    }

    @Override
    public boolean hasNext() {
        this.advance();
        return this.ready;
    }

    @Override
    public class_1297 next() {
        this.advance();
        if (!this.ready) {
            throw new NoSuchElementException();
        }
        class_1297 class_12972 = this.next;
        this.next = null;
        this.ready = false;
        return class_12972;
    }
}
