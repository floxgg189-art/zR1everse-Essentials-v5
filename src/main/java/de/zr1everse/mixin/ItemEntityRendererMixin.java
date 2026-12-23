package de.zr1everse.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.zr1everse.Config;
import de.zr1everse.Status;
import de.zr1everse.DropGuard;
import de.zr1everse.LootState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Groesse und Darstellung von Items am Boden. */
@Mixin(ItemEntityRenderer.class)
public class ItemEntityRendererMixin {
    private static final String SUBMIT = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;"
            + "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;"
            + "Lnet/minecraft/client/renderer/state/CameraRenderState;)V";

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/item/ItemEntity;"
            + "Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;F)V", at = @At("TAIL"), require = 0)
    private void zr1$extract(CallbackInfo ci, @Local(argsOnly = true) ItemEntity entity,
                             @Local(argsOnly = true) ItemEntityRenderState state) {
        int percent = Config.get.itemSizes.getOrDefault(DropGuard.id(entity.getItem()), Config.get.itemSize);
        float spin = 0;
        float bobFix = 0;
        int style = Config.get.lootStyle;
        if (Config.get.enabled && Config.get.lootOn && style != 0) {
            float age = state.ageInTicks;
            float bob = state.bobOffset;
            // Vanilla-Drehung = ageInTicks / 20 + bobOffset, so wird sie zu 0
            state.ageInTicks = -bob * 20.0F;
            if (style == 3) spin = age / 20.0F + bob;
            // Schweben behalten, ausser bei "Standing" und "Flat"
            if (style == 1 || style == 3 || style == 4) {
                bobFix = 0.1F * (float) (Math.sin(age / 10.0F + bob) - Math.sin(-bob));
            }
        }
        ((LootState) (Object) state).zr1$set(percent, spin, bobFix);
        Status.groundRead = true;
    }

    @Inject(method = SUBMIT, at = @At("HEAD"), require = 0)
    private void zr1$push(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose,
                          @Local(argsOnly = true) ItemEntityRenderState state) {
        pose.pushPose();
        Status.ground = true;
        if (!Config.get.enabled) return;

        LootState extra = (LootState) (Object) state;
        float size = extra.zr1$percent() / 100.0F;
        pose.scale(size, size, size);

        int style = Config.get.lootOn ? Config.get.lootStyle : 0;
        var player = Minecraft.getInstance().player;
        pose.translate(0.0F, extra.zr1$bobFix(), 0.0F);
        if ((style == 1 || style == 4) && player != null) {
            pose.mulPose(Axis.YP.rotationDegrees(-player.getViewYRot(1.0F)));
        } else if (style == 3) {
            pose.mulPose(Axis.YP.rotation(extra.zr1$spin()));
        } else if (style == 6) {
            pose.translate(0.0F, 0.03F, -0.25F);
            pose.mulPose(Axis.XP.rotationDegrees(90.0F));
        }
        if (style >= 3 && style <= 5) pose.scale(1.0F, 1.0F, 0.02F);
    }

    @Inject(method = SUBMIT, at = @At("RETURN"), require = 0)
    private void zr1$pop(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose) {
        pose.popPose();
    }
}
