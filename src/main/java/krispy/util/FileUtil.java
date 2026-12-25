package krispy.util;

import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URISyntaxException;
import java.net.URL;
import krispy.gui.Theme;
import net.minecraft.class_243;
import org.joml.Vector3d;

public final class FileUtil {
    public static Color getMainColor(int n, int n2) {
        return Theme.accentColor(n);
    }

    public static File getCurrentJarPath() throws URISyntaxException {
        return new File(FileUtil.class.getProtectionDomain().getCodeSource().getLocation().toURI().getPath());
    }

    public static void overwriteFile(String string, File file) {
        try {
            HttpURLConnection httpURLConnection = (HttpURLConnection)new URL(string).openConnection();
            httpURLConnection.setRequestMethod("GET");
            InputStream inputStream = httpURLConnection.getInputStream();
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            byte[] byArray = new byte[1024];
            while (true) {
                int n;
                if ((n = inputStream.read(byArray)) == -1) {
                    fileOutputStream.close();
                    inputStream.close();
                    httpURLConnection.disconnect();
                    return;
                }
                fileOutputStream.write(byArray, 0, n);
            }
        }
        catch (Throwable throwable) {
            throwable.printStackTrace(System.err);
        }
    }

    public static void copyVector(Vector3d vector3d, class_243 class_2432) {
        vector3d.x = class_2432.field_1352;
        vector3d.y = class_2432.field_1351;
        vector3d.z = class_2432.field_1350;
    }
}
