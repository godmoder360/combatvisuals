package dev.godmoder.combatvisuals.mixin;

import dev.godmoder.combatvisuals.HitboxRenderer;
import net.minecraft.client.renderer.debug.DebugRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugRenderer.class)
public class DebugRendererMixin {
    @Inject(method = "emitGizmos", at = @At("TAIL"))
    private void combatvisuals$hitboxes(CallbackInfo ci) {
        HitboxRenderer.emit();
    }
}
