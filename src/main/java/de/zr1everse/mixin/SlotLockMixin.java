package de.zr1everse.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import de.zr1everse.DropGuard;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Schloss auf gesperrten Items im Inventar. */
@Mixin(AbstractContainerScreen.class)
public class SlotLockMixin {
    @Inject(method = "renderSlot", at = @At("TAIL"), require = 0)
    private void zr1$lock(CallbackInfo ci, @Local(argsOnly = true) GuiGraphics g,
                          @Local(argsOnly = true) Slot slot) {
        if (DropGuard.isLocked(slot.getItem(), true)) DropGuard.drawLock(g, slot.x, slot.y);
    }
}
