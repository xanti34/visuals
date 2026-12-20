package visuals;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class HudRenderer {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    public static void render(MatrixStack ms) {
        for (Module m : ModuleManager.ALL) m.update();

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        FontRenderer f = mc.font;
        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();

        watermark(ms, mc, f);
        arrayList(ms, f, sw);
        info(ms, mc, f, sh);
    }

    private static void watermark(MatrixStack ms, Minecraft mc, FontRenderer f) {
        Module m = ModuleManager.WATERMARK;
        if (m.anim < 0.01f) return;
        float e = Ease.outCubic(m.anim);

        String brand = "Visuals";
        String rest = "  |  " + mc.player.getName().getString() + "  |  " + LocalTime.now().format(TIME);
        int w = f.width(brand) + f.width(rest) + 12;
        int x = (int) (5 - (1f - e) * (w + 10));
        int y = 5;

        Render2D.rounded(ms, x, y, w, 16, 3, Render2D.alpha(0x12121C, 0.82f * e));
        Render2D.rect(ms, x + 3, y + 15, w - 6, 1, Render2D.theme(0f));

        int cx = x + 6;
        for (int i = 0; i < brand.length(); i++) {
            String c = String.valueOf(brand.charAt(i));
            f.drawShadow(ms, c, cx, y + 4, Render2D.theme(i * 0.12f));
            cx += f.width(c);
        }
        f.drawShadow(ms, rest, cx, y + 4, 0xFFB8B8C8);
    }

    private static void arrayList(MatrixStack ms, FontRenderer f, int sw) {
        Module hud = ModuleManager.ARRAYLIST;
        if (hud.anim < 0.01f) return;

        List<Module> list = new ArrayList<>();
        for (Module m : ModuleManager.ALL) if (m.enabled || m.anim > 0.01f) list.add(m);
        list.sort(Comparator.comparingInt((Module m) -> f.width(m.name)).reversed());

        int y = 5, i = 0;
        for (Module m : list) {
            float e = Ease.outCubic(m.anim) * hud.anim;
            int w = f.width(m.name) + 8;
            int x = (int) (sw - 4 - w * e);
            Render2D.rounded(ms, x, y, w, 12, 2, Render2D.alpha(0x12121C, 0.8f * e));
            Render2D.rect(ms, x + w - 1, y + 2, 1, 8, Render2D.theme(i * 0.15f));
            f.drawShadow(ms, m.name, x + 4, y + 2, Render2D.alpha(Render2D.theme(i * 0.15f), e));
            y += (int) (14 * Math.min(m.anim * hud.anim, 1f));
            i++;
        }
    }

    private static void info(MatrixStack ms, Minecraft mc, FontRenderer f, int sh) {
        Module m = ModuleManager.INFO;
        if (m.anim < 0.01f) return;
        float e = Ease.outCubic(m.anim);

        String s = String.format("XYZ: %d  %d  %d", (int) Math.floor(mc.player.getX()),
                (int) Math.floor(mc.player.getY()), (int) Math.floor(mc.player.getZ()));
        int w = f.width(s) + 10;
        int x = (int) (5 - (1f - e) * (w + 10));
        int y = sh - 20;
        Render2D.rounded(ms, x, y, w, 14, 3, Render2D.alpha(0x12121C, 0.82f * e));
        Render2D.rect(ms, x, y + 3, 1, 8, Render2D.theme(0.3f));
        f.drawShadow(ms, s, x + 5, y + 3, 0xFFE0E0F0);
    }
}
