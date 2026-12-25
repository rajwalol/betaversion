package krispy.weapon;

import it.unimi.dsi.fastutil.floats.FloatConsumer;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.SourceDataLine;
import krispy.weapon.Stereo;
import krispy.weapon.FloatGrowable;
import net.minecraft.class_4228;

public final class StopAll {
    public static final String CASE = "case_open.ogg";
    private static final int SR = 44100;
    private static final Object LOCK = new Object();
    private static final ConcurrentLinkedQueue<Stereo> QUEUE = new ConcurrentLinkedQueue();
    private static final Map<String, float[]> CACHE = new ConcurrentHashMap<String, float[]>();
    private static volatile boolean stopAll;
    private static volatile boolean failed;
    private static Thread thread;

    private StopAll() {
    }

    public static void preload() {
        Thread thread = new Thread(StopAll::lmbd$preload$0, "Krispy CS:GO sound preload");
        thread.setDaemon(true);
        thread.start();
    }

    public static void play(String string, float f) {
        if (failed || f <= 0.001f) {
            return;
        }
        Thread thread = new Thread(() -> StopAll.lmbd$play$0(string, f), "Krispy CS:GO sound");
        thread.setDaemon(true);
        thread.start();
    }

    public static void stop() {
        stopAll = true;
    }

    private static float[] pcm(String string) {
        float[] fArray = CACHE.get(string);
        if (fArray != null) {
            return fArray;
        }
        try (InputStream inputStream = StopAll.class.getResourceAsStream("/assets/r87f4560b4c09f4/r4052d0788e07a9/" + string);){
            if (inputStream == null) {
                System.err.println("Krispy: missing sound " + string);
                float[] fArray2 = null;
                return fArray2;
            }
            class_4228 class_42282 = new class_4228((InputStream)new BufferedInputStream(inputStream, 65536));
            AudioFormat audioFormat = class_42282.method_19719();
            int n = audioFormat.getChannels();
            float f = audioFormat.getSampleRate();
            FloatGrowable ue = new FloatGrowable();
            while (class_42282.method_59758((FloatConsumer)ue)) {
            }
            class_42282.close();
            fArray = ue.toArray();
            int n2 = fArray.length / n;
            float f2 = f / 44100.0f;
            int n3 = (int)((float)n2 / f2);
            float[] fArray3 = new float[n3 * 2];
            for (int i = 0; i < n3; ++i) {
                float f3 = (float)i * f2;
                int n4 = Math.min(n2 - 1, (int)f3);
                int n5 = Math.min(n2 - 1, n4 + 1);
                float f4 = f3 - (float)n4;
                for (int j = 0; j < 2; ++j) {
                    int n6 = Math.min(j, n - 1);
                    fArray3[i * 2 + j] = fArray[n4 * n + n6] * (1.0f - f4) + fArray[n5 * n + n6] * f4;
                }
            }
            CACHE.put(string, fArray3);
            float[] fArray4 = fArray3;
            return fArray4;
        }
        catch (Throwable throwable3) {
            System.err.println("Krispy: could not decode " + string + ": " + String.valueOf(throwable3));
            return null;
        }
    }

    private static void ensure() {
        Object object = LOCK;
        synchronized (object) {
            if (thread != null) return;
            thread = new Thread(StopAll::run, "Krispy CS:GO audio");
            thread.setDaemon(true);
            thread.setPriority(7);
            thread.start();
            return;
        }
    }

    private static void run() {
        ArrayList<Stereo> arrayList;
        SourceDataLine dataLine = null;
        try {
            AudioFormat audioFormat = new AudioFormat(44100.0f, 16, 2, true, false);
            dataLine = AudioSystem.getSourceDataLine(audioFormat);
            dataLine.open(audioFormat, 8192);
            dataLine.start();
            arrayList = new ArrayList<Stereo>();
            float[] fArray = new float[1024];
            byte[] byArray = new byte[2048];
            long l = 0L;
            while (true) {
                float f;
                int n;
                int n2;
                Stereo stereo;
                if ((stereo = QUEUE.poll()) != null) {
                    arrayList.add(stereo);
                    continue;
                }
                if (stopAll) {
                    arrayList.clear();
                    stopAll = false;
                }
                Arrays.fill(fArray, 0.0f);
                for (n2 = arrayList.size() - 1; n2 >= 0; --n2) {
                    Stereo stereo2 = (Stereo)arrayList.get(n2);
                    n = Math.min(fArray.length, stereo2.stereo.length - stereo2.pos);
                    for (int i = 0; i < n; ++i) {
                        int n3 = i;
                        fArray[n3] = fArray[n3] + stereo2.stereo[stereo2.pos + i] * stereo2.gain;
                    }
                    stereo2.pos += n;
                    if (stereo2.pos < stereo2.stereo.length) continue;
                    arrayList.remove(n2);
                }
                for (n2 = 0; n2 < fArray.length; f /= 1.0f + Math.abs(f) * 0.15f, ++n2) {
                    f = fArray[n2];
                    n = Math.round(Math.max(-1.0f, Math.min(1.0f, f)) * 32767.0f);
                    byArray[n2 * 2] = (byte)n;
                    byArray[n2 * 2 + 1] = (byte)(n >> 8);
                }
                dataLine.write(byArray, 0, byArray.length);
                if (!arrayList.isEmpty() || !QUEUE.isEmpty()) {
                    l = 0L;
                    continue;
                }
                if (l == 0L) {
                    l = System.nanoTime();
                    continue;
                }
                if (System.nanoTime() - l <= 3000000000L) continue;
                Object object = LOCK;

                if (QUEUE.isEmpty()) {
                    thread = null;

                    return;
                }

                l = 0L;
                continue;
            }
        }
        catch (Throwable throwable) {
            failed = true;
            System.err.println("Krispy: CS:GO audio output unavailable: " + String.valueOf(throwable));

            thread = null;

            return;
        }
        finally {
            if (dataLine != null) {
                try {
                    dataLine.drain();
                    dataLine.stop();
                    dataLine.close();
                }
                catch (Throwable throwable) {}
            }
        }
    }

    private static void lmbd$play$0(String string, float f) {
        float[] fArray = StopAll.pcm(string);
        if (fArray == null) return;
        stopAll = false;
        QUEUE.add(new Stereo(fArray, f));
        StopAll.ensure();
    }

    private static void lmbd$preload$0() {
        StopAll.pcm(CASE);
    }
}
