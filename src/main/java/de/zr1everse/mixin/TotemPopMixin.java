package de.zr1everse.mixin;

import de.zr1everse.Config;
import de.zr1everse.Status;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Groesse der Totem-Pop-Animation. */
@Mixin(ScreenEffectRenderer.class)
public class TotemPopMixin {
    private static final String METHOD = "renderItemActivationAnimation";
    private static final String SCALE = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V";

    private static float zr1$apply(float value) {
        Status.totemPop = true;
        if (!Config.get.enabled) return value;
        return Config.get.totemPopOn ? value * Config.get.totemPopSize / 100.0F : 0.0F;
    }

    @ModifyArg(method = METHOD, at = @At(value = "INVOKE", target = SCALE), index = 0, require = 0)
    private float zr1$x(float value) {
        return zr1$apply(value);
    }

    @ModifyArg(method = METHOD, at = @At(value = "INVOKE", target = SCALE), index = 1, require = 0)
    private float zr1$y(float value) {
        return zr1$apply(value);
    }

    @ModifyArg(method = METHOD, at = @At(value = "INVOKE", target = SCALE), index = 2, require = 0)
    private float zr1$z(float value) {
        return zr1$apply(value);
    }
}
