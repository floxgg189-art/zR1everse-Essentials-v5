package de.zr1everse.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import de.zr1everse.DropGuard;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Schloss auf gesperrten Items in der Hotbar. */
@Mixin(Gui.class)
public class HotbarLockMixin {
    @Inject(method = "renderSlot", at = @At("TAIL"), require = 0)
    private void zr1$lock(CallbackInfo ci, @Local(argsOnly = true) GuiGraphics g,
                          @Local(argsOnly = true, ordinal = 0) int x,
                          @Local(argsOnly = true, ordinal = 1) int y,
                          @Local(argsOnly = true) ItemStack stack) {
        if (DropGuard.isLocked(stack, false)) DropGuard.drawLock(g, x, y);
    }
}
