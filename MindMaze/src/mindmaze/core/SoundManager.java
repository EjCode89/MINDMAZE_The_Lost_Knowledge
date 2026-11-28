package mindmaze.core;

import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;

// MANAGES SOUND EFFECTS
public final class SoundManager {

    public enum Sfx { CLICK, CONFIRM, PORTAL, LEVEL_UP, ACHIEVEMENT, ERROR }

    private static final SoundManager INSTANCE = new SoundManager();
    private static final float SAMPLE_RATE = 22050f;

    private final Map<Sfx, byte[]> clips = new EnumMap<>(Sfx.class);
    private final ExecutorService player = Executors.newSingleThreadExecutor(runnable -> {
        Thread t = new Thread(runnable, "sound");
        t.setDaemon(true);
        return t;
    });
    private boolean enabled = true;
    private int volume = 70;
    private boolean audioAvailable = true;

    private SoundManager() {
        clips.put(Sfx.CLICK, notes(0.05, 880));
        clips.put(Sfx.CONFIRM, notes(0.08, 660, 990));
        clips.put(Sfx.PORTAL, sweep(0.6, 200, 1400));
        clips.put(Sfx.LEVEL_UP, notes(0.11, 523, 659, 784, 1047));
        clips.put(Sfx.ACHIEVEMENT, notes(0.09, 784, 988, 1175));
        clips.put(Sfx.ERROR, notes(0.12, 220, 150));
    }

    public static SoundManager getInstance() { return INSTANCE; }

    public void configure(boolean enabled, int volume) {
        this.enabled = enabled;
        this.volume = Math.max(0, Math.min(100, volume));
    }

    public void play(Sfx sfx) {
        if (!enabled || volume == 0 || !audioAvailable) {
            return;
        }
        byte[] data = clips.get(sfx);
        player.execute(() -> playBytes(data));
    }

    private void playBytes(byte[] data) {
        try {
            Clip clip = AudioSystem.getClip();
            clip.open(new AudioFormat(SAMPLE_RATE, 8, 1, true, false), data, 0, data.length);
            if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                float db = (float) (20 * Math.log10(Math.max(0.01, volume / 100.0)));
                gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), db)));
            }
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            });
            clip.start();
        } catch (Exception e) {          
            audioAvailable = false;
        }
    }

    private byte[] notes(double seconds, double... frequencies) {
        int perNote = (int) (SAMPLE_RATE * seconds);
        byte[] data = new byte[perNote * frequencies.length];
        for (int n = 0; n < frequencies.length; n++) {
            for (int i = 0; i < perNote; i++) {
                double envelope = 1.0 - (double) i / perNote;                    
                double wave = Math.sin(2 * Math.PI * frequencies[n] * i / SAMPLE_RATE) >= 0 ? 1 : -1;
                data[n * perNote + i] = (byte) (wave * envelope * 40);
            }
        }
        return data;
    }

    private byte[] sweep(double seconds, double from, double to) {
        int count = (int) (SAMPLE_RATE * seconds);
        byte[] data = new byte[count];
        double phase = 0;
        for (int i = 0; i < count; i++) {
            double t = (double) i / count;
            phase += 2 * Math.PI * (from + (to - from) * t) / SAMPLE_RATE;
            data[i] = (byte) (Math.sin(phase) * (1 - t) * 45);
        }
        return data;
    }
}
