package visuals;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.util.math.MathHelper;

public class Render2D {
    public static void rect(MatrixStack ms, int x, int y, int w, int h, int color) {
        AbstractGui.fill(ms, x, y, x + w, y + h, color);
    }

    /** Скруглённый прямоугольник из горизонтальных полос. */
    public static void rounded(MatrixStack ms, int x, int y, int w, int h, int r, int color) {
        if (r * 2 > Math.min(w, h)) r = Math.min(w, h) / 2;
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = (int) Math.ceil(r - Math.sqrt(r * r - dy * dy));
            AbstractGui.fill(ms, x + inset, y + i, x + w - inset, y + i + 1, color);
            AbstractGui.fill(ms, x + inset, y + h - 1 - i, x + w - inset, y + h - i, color);
        }
        AbstractGui.fill(ms, x, y + r, x + w, y + h - r, color);
    }

    public static int alpha(int rgb, float a) {
        int al = (int) (255 * Math.max(0f, Math.min(1f, a)));
        return (al << 24) | (rgb & 0xFFFFFF);
    }

    /** Фиолетово-розовый градиент в стиле Nursultan, плавно переливается. */
    public static int theme(float offset) {
        long t = System.currentTimeMillis();
        float p = (float) (Math.sin((t / 900.0) + offset * 6.0) * 0.5 + 0.5);
        int r = (int) (MathHelper.lerp(p, 0x7A, 0xD0));
        int g = (int) (MathHelper.lerp(p, 0x5C, 0x5C));
        int b = (int) (MathHelper.lerp(p, 0xFF, 0xFF));
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    public static int rainbow(float offset) {
        float h = ((System.currentTimeMillis() / 20f) % 360f) / 360f + offset;
        return 0xFF000000 | MathHelper.hsvToRgb(h - (float) Math.floor(h), 0.65f, 1f);
    }
}
