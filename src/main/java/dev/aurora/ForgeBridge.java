package dev.aurora;

import dev.aurora.event.Events;
import dev.aurora.gui.AuroraMainMenu;
import dev.aurora.gui.ClickGuiScreen;
import dev.aurora.hud.HudManager;
import dev.aurora.module.Modules;
import dev.aurora.render.RenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.MainMenuScreen;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Переводит события Forge во внутреннюю шину. */
public class ForgeBridge {
    private final Minecraft mc = Minecraft.getInstance();

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        while (Aurora.guiKey.consumeClick()) {
            if (mc.screen == null) mc.setScreen(new ClickGuiScreen());
        }
        if (mc.player != null) Aurora.BUS.post(new Events.Tick());
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post e) {
        if (e.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        if (mc.player == null || mc.options.hideGui || mc.options.renderDebug) return;
        RenderUtils.beginFrame();
        Aurora.BUS.post(new Events.Render2D(e.getMatrixStack(), e.getPartialTicks()));
        // При открытом ClickGUI виджеты рисует сам экран (поверх затемнения)
        if (!(mc.screen instanceof ClickGuiScreen)) HudManager.render(e.getMatrixStack());
    }

    @SubscribeEvent
    public void onOverlayPre(RenderGameOverlayEvent.Pre e) {
        if (e.getType() == RenderGameOverlayEvent.ElementType.CROSSHAIRS
                && Aurora.modules.isEnabled(Modules.Crosshair.class)) e.setCanceled(true);
        if (e.getType() == RenderGameOverlayEvent.ElementType.POTION_ICONS
                && Aurora.modules.isEnabled(dev.aurora.hud.Widgets.Potions.class)) e.setCanceled(true);
    }

    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent e) {
        if (e.getGui() instanceof MainMenuScreen && Aurora.modules.isEnabled(Modules.CustomMenu.class)) {
            e.setGui(new AuroraMainMenu());
        }
    }

    @SubscribeEvent
    public void onClick(GuiScreenEvent.MouseClickedEvent.Pre e) {
        if (e.getGui() instanceof ChatScreen && e.getButton() == 0
                && HudManager.mouseDown(e.getMouseX(), e.getMouseY())) e.setCanceled(true);
    }

    @SubscribeEvent
    public void onDraw(GuiScreenEvent.DrawScreenEvent.Post e) {
        if (e.getGui() instanceof ChatScreen) HudManager.drag(e.getMouseX(), e.getMouseY());
    }

    @SubscribeEvent
    public void onRelease(GuiScreenEvent.MouseReleasedEvent.Pre e) {
        if (e.getGui() instanceof ChatScreen) HudManager.mouseUp();
    }
}
