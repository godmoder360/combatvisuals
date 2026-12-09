package dev.godmoder.combatvisuals;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class CombatVisuals implements ClientModInitializer {
    public static final String ID = "combatvisuals";

    @Override
    public void onInitializeClient() {
        Config.load();
        ColorCommands.register();

        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(ID, "main"));
        KeyMapping hitboxKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.combatvisuals.hitboxes", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, category));
        KeyMapping saturationKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.combatvisuals.saturation", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (hitboxKey.consumeClick()) {
                Config.hitboxes = !Config.hitboxes;
                Config.save();
            }
            while (saturationKey.consumeClick()) {
                Config.saturation = !Config.saturation;
                Config.save();
            }
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(ID, "saturation"), SaturationHud::render);
    }

    /** True while Replay Mod is playing a replay: its camera replaces the normal player. */
    public static boolean inReplay() {
        Minecraft client = Minecraft.getInstance();
        return client.player != null && client.player.getClass().getName().startsWith("com.replaymod.");
    }
}
