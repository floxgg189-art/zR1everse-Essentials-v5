package de.zr1everse.mixin;

import de.zr1everse.DropGuard;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public class ContainerScreenMixin {
    @Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
    private void zr1$guard(Slot slot, int slotId, int button, ClickType type, CallbackInfo ci) {
        AbstractContainerScreen<?> self = (AbstractContainerScreen<?>) (Object) this;
        // Q im Inventar
        if (type == ClickType.THROW && slot != null) {
            if (DropGuard.blocks(slot.getItem(), true)) ci.cancel();
        // Item am Mauszeiger ausserhalb des Fensters ablegen
        } else if (slotId == -999 && type == ClickType.PICKUP) {
            if (DropGuard.blocks(self.getMenu().getCarried(), true)) ci.cancel();
        }
    }
}
