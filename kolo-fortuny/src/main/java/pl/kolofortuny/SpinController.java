package pl.kolofortuny;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Util;

import java.security.SecureRandom;
import java.util.List;

/** Stan losowania. Żyje poza ekranem, więc zamknięcie GUI nie zmienia wyniku. */
public class SpinController {
    private static final long DURATION_MS = 7000;
    private final SecureRandom random = new SecureRandom();

    private boolean spun;
    private boolean spinning;
    private boolean showResult;
    private String winnerName = "";
    private double rotation, from, to;
    private long startMs, lastClickMs;
    private int lastIndex, count;

    public void start(List<String> entries) {
        if (spinning || entries.isEmpty()) return;
        count = slots(entries.size());
        int winner = random.nextInt(count); // każda pozycja ma tyle samo pól, więc równe szanse
        winnerName = entries.get(winner % entries.size());
        from = WheelMath.mod(rotation(count));
        spun = true;
        rotation = from;
        to = WheelMath.target(from, winner, count, 0.15 + random.nextDouble() * 0.7, 6);
        startMs = Util.getMeasuringTimeMs();
        lastIndex = WheelMath.indexAtArrow(rotation, count);
        showResult = false;
        spinning = true;
    }

    /** Wywoływane co klatkę. */
    public void update() {
        if (!spinning) return;
        long now = Util.getMeasuringTimeMs();
        double t = Math.min(1.0, (now - startMs) / (double) DURATION_MS);
        rotation = from + (to - from) * WheelMath.ease(t);

        int index = WheelMath.indexAtArrow(rotation, count);
        // limit 30 ms: przy setkach pól nie zalewamy silnika dźwięku
        if (index != lastIndex && now - lastClickMs >= 30) {
            play(SoundEvents.UI_BUTTON_CLICK.value(), 1.8f, 0.5f);
            lastClickMs = now;
            lastIndex = index;
        }
        if (t >= 1.0) {
            spinning = false;
            showResult = true;
            play(SoundEvents.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
        }
    }

    private void play(SoundEvent sound, float pitch, float loudness) {
        WheelData data = KoloFortunyClient.data;
        if (!data.soundEnabled || data.volume <= 0) return;
        MinecraftClient.getInstance().getSoundManager()
                .play(PositionedSoundInstance.ui(sound, pitch, (float) data.volume * loudness));
    }

    public boolean isSpinning() { return spinning; }
    public boolean isShowingResult() { return showResult; }
    public void closeResult() { showResult = false; }
    public String winnerName() { return winnerName; }
    /** Około 14 pól jak na obrazku; każda pozycja dostaje tyle samo. */
    public static int slots(int entries) {
        return entries == 0 ? 14 : entries * Math.max(1, Math.round(14f / entries));
    }

    /** Przed pierwszym losowaniem pierwsze pole jest na górze. */
    public double rotation(int slots) {
        return spun ? rotation : -Math.PI / 2 - Math.PI / Math.max(1, slots);
    }
}
