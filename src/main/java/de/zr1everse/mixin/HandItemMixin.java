package de.zr1everse.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import de.zr1everse.Config;
import de.zr1everse.Status;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Totem- und Schildgroesse in der Ich-Perspektive. */
@Mixin(ItemInHandRenderer.class)
public class HandItemMixin {
    @Inject(method = "renderItem", at = @At("HEAD"), require = 0)
    private void zr1$push(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose,
                          @Local(argsOnly = true) ItemStack stack,
                          @Local(argsOnly = true) ItemDisplayContext context) {
        pose.pushPose();
        Status.hand = true;
        if (!Config.get.enabled || !context.firstPerson()) return;

        int percent = 100;
        if (stack.is(Items.TOTEM_OF_UNDYING)) percent = Config.get.totemSize;
        else if (stack.is(Items.SHIELD)) percent = Config.get.shieldSize;
        float size = percent / 100.0F;
        pose.scale(size, size, size);
    }

    @Inject(method = "renderItem", at = @At("RETURN"), require = 0)
    private void zr1$pop(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose) {
        pose.popPose();
    }
}
