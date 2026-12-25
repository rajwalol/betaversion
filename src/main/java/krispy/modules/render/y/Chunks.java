package krispy.modules.render.y;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReferenceArray;
import net.minecraft.class_2818;
import net.minecraft.class_631;

public final class Chunks {
    private static Field storageField;
    private static Field arrayField;
    private static String[] a;

    private Chunks() {
    }

    public static List<class_2818> u(class_631 class_6312) {
        try {
            if (storageField == null) {
                String[] stringArray = a;
                storageField = Chunks.U(class_6312.getClass(), "field_16246", "chunks");
            }
            Object object = storageField.get(class_6312);
            if (arrayField == null) {
                arrayField = Chunks.U(object.getClass(), "field_16251", "chunks");
            }
            AtomicReferenceArray atomicReferenceArray = (AtomicReferenceArray)arrayField.get(object);
            ArrayList<class_2818> arrayList = new ArrayList<class_2818>();
            for (int i = 0; i < atomicReferenceArray.length(); ++i) {
                Object e = atomicReferenceArray.get(i);
                if (!(e instanceof class_2818)) continue;
                class_2818 class_28182 = (class_2818)e;
                arrayList.add(class_28182);
            }
            return arrayList;
        }
        catch (ReflectiveOperationException reflectiveOperationException) {
            throw new IllegalStateException("Storage ESP cannot read the 1.21.11 loaded chunk array", reflectiveOperationException);
        }
    }

    private static Field U(Class<?> clazz, String string, String string2) throws NoSuchFieldException {
        Field field;
        try {
            field = clazz.getDeclaredField(string);
        }
        catch (NoSuchFieldException noSuchFieldException) {
            field = clazz.getDeclaredField(string2);
        }
        field.setAccessible(true);
        return field;
    }

    static {
        a = new String[]{"chunks", "field_16251", "Storage ESP cannot read the 1.21.11 loaded chunk array", "chunks", "field_16246"};
    }
}
