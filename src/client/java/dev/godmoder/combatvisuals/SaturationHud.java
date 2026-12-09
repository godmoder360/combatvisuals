package dev.godmoder.combatvisuals;

import java.util.Locale;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class SaturationHud {
    private SaturationHud() {
    }

    public static void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft client = Minecraft.getInstance();
        if (!Config.saturation || client.player == null || client.options.hideGui || CombatVisuals.inReplay()) {
            return;
        }
        if (client.player.isCreative() || client.player.isSpectator()) {
            return;
        }

        float value = client.player.getFoodData().getSaturationLevel();
        String text = String.format(Locale.ROOT, "Saturation: %.1f", value);
        int color = value > 5.0F ? 0xFF55FF55 : value > 0.0F ? 0xFFFFFF55 : 0xFFFF5555;

        // Right-aligned with the hunger bar, just above it.
        int x = graphics.guiWidth() / 2 + 91 - client.font.width(text);
        int y = graphics.guiHeight() - 59;
        graphics.drawString(client.font, text, x, y, color);
    }
}
