package visuals;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.text.StringTextComponent;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class ClickGuiScreen extends Screen {
    private static final int W = 120, HEAD = 20, ROW = 18, GAP = 10;
    private float open = 0f;
    private long last = System.nanoTime();

    public ClickGuiScreen() { super(new StringTextComponent("Visuals")); }

    @Override public boolean isPauseScreen() { return false; }

    private int startX() {
        int n = Module.Category.values().length;
        return width / 2 - (n * W + (n - 1) * GAP) / 2;
    }

    @Override
    public void render(MatrixStack ms, int mx, int my, float pt) {
        long now = System.nanoTime();
        float dt = Math.min((now - last) / 1_000_000_000f, 0.1f);
        last = now;
        open += (1f - open) * (1f - (float) Math.pow(0.0005, dt));
        float o = Math.min(open, 1f);

        Render2D.rect(ms, 0, 0, width, height, Render2D.alpha(0x000000, 0.45f * o));

        float s = 0.85f + 0.15f * Ease.outBack(o);
        ms.pushPose();
        ms.translate(width / 2f, height / 2f, 0);
        ms.scale(s, s, 1f);
        ms.translate(-width / 2f, -height / 2f, 0);

        int x = startX();
        int top = height / 2 - 70;
        int ci = 0;
        for (Module.Category cat : Module.Category.values()) {
            List<Module> mods = ModuleManager.of(cat);
            int h = HEAD + mods.size() * ROW + 4;

            Render2D.rounded(ms, x, top, W, h, 4, Render2D.alpha(0x12121C, 0.92f * o));
            Render2D.rounded(ms, x, top, W, HEAD, 4, Render2D.alpha(0x1B1B2A, 0.95f * o));
            Render2D.rect(ms, x + 6, top + HEAD - 1, W - 12, 1, Render2D.alpha(Render2D.theme(ci * 0.4f), o));
            drawCentered(ms, cat.title, x + W / 2, top + 6, Render2D.alpha(0xFFFFFF, o));

            int cy = top + HEAD + 2;
            for (Module m : mods) {
                boolean hov = mx >= x && mx <= x + W && my >= cy && my < cy + ROW;
                if (hov) Render2D.rounded(ms, x + 3, cy, W - 6, ROW - 2, 3, Render2D.alpha(0xFFFFFF, 0.07f * o));
                if (m.anim > 0.01f)
                    Render2D.rounded(ms, x + 3, cy, W - 6, ROW - 2, 3,
                            Render2D.alpha(Render2D.theme(ci * 0.4f) & 0xFFFFFF, 0.28f * m.anim * o));

                int tc = lerpColor(0x8A8AA0, 0xFFFFFF, m.anim);
                font.drawShadow(ms, m.name, x + 9, cy + 5, Render2D.alpha(tc, o));

                // тумблер
                int tx = x + W - 26, ty = cy + 4;
                Render2D.rounded(ms, tx, ty, 16, 8, 4, Render2D.alpha(lerpColor(0x30303F, 0x7A5CFF, m.anim), o));
                int knob = tx + 1 + (int) (8 * m.anim);
                Render2D.rounded(ms, knob, ty + 1, 6, 6, 3, Render2D.alpha(0xFFFFFF, o));
                cy += ROW;
            }
            x += W + GAP;
            ci++;
        }
        ms.popPose();
        super.render(ms, mx, my, pt);
    }

    private void drawCentered(MatrixStack ms, String t, int cx, int y, int color) {
        font.drawShadow(ms, t, cx - font.width(t) / 2f, y, color);
    }

    private static int lerpColor(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) + (((b >> 16) & 255) - ((a >> 16) & 255)) * t);
        int g = (int) (((a >> 8) & 255) + (((b >> 8) & 255) - ((a >> 8) & 255)) * t);
        int bl = (int) ((a & 255) + ((b & 255) - (a & 255)) * t);
        return (r << 16) | (g << 8) | bl;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int x = startX();
        int top = height / 2 - 70;
        for (Module.Category cat : Module.Category.values()) {
            int cy = top + HEAD + 2;
            for (Module m : ModuleManager.of(cat)) {
                if (mx >= x && mx <= x + W && my >= cy && my < cy + ROW) {
                    if (button == 0) m.toggle();
                    return true;
                }
                cy += ROW;
            }
            x += W + GAP;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT) { onClose(); return true; }
        return super.keyPressed(key, scan, mods);
    }
}
