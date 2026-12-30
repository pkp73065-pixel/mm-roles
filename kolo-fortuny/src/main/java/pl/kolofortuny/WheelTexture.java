package pl.kolofortuny;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

/** Generuje pikselową teksturę koła. Tylko przy zmianie liczby pól lub rozmiaru. */
public final class WheelTexture {
    public static final Identifier ID = Identifier.of(KoloFortunyClient.MOD_ID, "dynamic/wheel");
    public static final int SIZE = 76;
    private static final int[] COLORS = { // żółty, zielony, błękitny, niebieski, fiolet, róż, czerwony
            0xFFFFE000, 0xFF00B050, 0xFF00B8FF, 0xFF0040D0, 0xFF3A00A0, 0xFFF5008C, 0xFFE80000
    };
    private static int lastCount = -1;

    private WheelTexture() {}

    private static int color(int i, int count) {
        // ostatnie pole nie może mieć tego samego koloru co sąsiednie pierwsze
        if (count > 1 && i == count - 1 && i % COLORS.length == 0) return COLORS[3];
        return COLORS[i % COLORS.length];
    }

    public static void ensure(int count) {
        if (count == lastCount) return;
        NativeImage img = new NativeImage(SIZE, SIZE, true);
        double c = SIZE / 2.0, rim = 33.5, seg = WheelMath.TAU / Math.max(1, count);
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                double dx = x + 0.5 - c, dy = y + 0.5 - c;
                double d = Math.sqrt(dx * dx + dy * dy);
                double a = WheelMath.mod(Math.atan2(dy, dx));
                int argb = 0;
                if (d <= rim) {
                    if (d > rim - 2.5) argb = 0xFF000000;               // obwódka
                    else if (d <= 8) {                                  // czerwono-biała spirala
                        double phase = (d - a / WheelMath.TAU * 3.4 + 3.4) % 3.4;
                        argb = phase < 1.6 ? 0xFFD81818 : 0xFFF4F4F4;
                    } else if (d <= 9.6) argb = 0xFF000000;
                    else if (count == 0) argb = 0xFF555555;
                    else {
                        int i = Math.min(count - 1, (int) (a / seg));
                        argb = color(i, count);
                        double edge = Math.min(a - i * seg, (i + 1) * seg - a) * d;
                        if (count > 1 && seg * rim > 6 && edge < 0.6) argb = 0xFF000000;
                    }
                }
                img.setColorArgb(x, y, argb);
            }
        }
        MinecraftClient.getInstance().getTextureManager()
                .registerTexture(ID, new NativeImageBackedTexture(() -> "kolofortuny_wheel", img));
        lastCount = count;
    }
}
