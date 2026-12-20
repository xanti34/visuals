package visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.item.SwordItem;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ClientEvents {
    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent e) {
        Minecraft mc = Minecraft.getInstance();
        while (Visuals.openGui != null && Visuals.openGui.consumeClick()) {
            if (mc.screen == null && mc.player != null) mc.setScreen(new ClickGuiScreen());
        }
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post e) {
        if (e.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        HudRenderer.render(e.getMatrixStack());
    }

    @SubscribeEvent
    public void onWorld(RenderWorldLastEvent e) {
        ChinaHat.render(e.getMatrixStack(), e.getPartialTicks());
    }

    @SubscribeEvent
    public void onHand(RenderHandEvent e) {
        if (!ModuleManager.SWORD_ANIM.enabled) return;
        if (e.getHand() != Hand.MAIN_HAND) return;
        if (!(e.getItemStack().getItem() instanceof SwordItem)) return;
        float swing = e.getSwingProgress();
        if (swing <= 0f) return;

        float s = MathHelper.sin(swing * (float) Math.PI);
        float s2 = MathHelper.sin(MathHelper.sqrt(swing) * (float) Math.PI);
        e.getMatrixStack().translate(0.0, -0.1 * s, -0.25 * s2);
        e.getMatrixStack().mulPose(Vector3f.XP.rotationDegrees(-60f * s));
        e.getMatrixStack().mulPose(Vector3f.ZP.rotationDegrees(25f * s));
    }
}
